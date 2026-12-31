package app.slab.data.repository

import app.slab.data.local.SlabDatabase
import app.slab.data.mapper.toDetailDomain
import app.slab.data.mapper.toDomain
import app.slab.data.mapper.toRecord
import app.slab.data.remote.CatalogApi
import app.slab.data.remote.dto.MetadataDto
import app.slab.data.remote.dto.RepoStatsDto
import app.slab.data.snapshot.SnapshotStore
import app.slab.domain.model.CatalogSource
import app.slab.domain.model.CatalogStatus
import app.slab.domain.model.Tool
import app.slab.domain.model.ToolDetails
import app.slab.platform.LaunchArgs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

class CatalogRepository(
    private val db: SlabDatabase,
    private val api: CatalogApi,
    private val snapshot: SnapshotStore,
) {
    private val log = LoggerFactory.getLogger(CatalogRepository::class.java)
    private val _status = MutableStateFlow(
        CatalogStatus(CatalogSource.SNAPSHOT, 0, null, offline = true),
    )
    val status = _status.asStateFlow()

    fun observeTools(): Flow<List<Tool>> = db.observeTools().map { rows -> rows.map { it.toDomain() } }

    fun observeFavorites(): Flow<List<Tool>> = db.observeFavorites().map { rows -> rows.map { it.toDomain() } }

    suspend fun bootstrap() = withContext(Dispatchers.IO) {
        if (db.toolCount() == 0) {
            loadSnapshot()
        } else {
            _status.value = CatalogStatus(
                source = CatalogSource.CACHE,
                toolCount = db.toolCount(),
                lastRefreshEpochMs = db.getMeta("last_refresh")?.toLongOrNull(),
                offline = false,
            )
        }
        refreshFromRemote()
    }

    suspend fun refreshFromRemote(): Boolean = withContext(Dispatchers.IO) {
        try {
            coroutineScope {
                val metadataDeferred = async { api.getMetadata() }
                val starsDeferred = async { runCatching { api.getStars() }.getOrNull() }
                val statsDeferred = async { runCatching { api.getRepoStats() }.getOrNull() }
                val metadataResponse = metadataDeferred.await()
                val stars = starsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.stars.orEmpty()
                val stats = statsDeferred.await()?.takeIf { it.isSuccessful }?.body()?.stats.orEmpty()
                val body = metadataResponse.body()
                if (metadataResponse.isSuccessful && body != null && body.tools.isNotEmpty()) {
                    applyMetadata(body, stats, stars)
                    val now = System.currentTimeMillis()
                    db.putMeta("last_refresh", now.toString())
                    db.putMeta("catalog_source", CatalogSource.REMOTE.name)
                    _status.value = CatalogStatus(CatalogSource.REMOTE, db.toolCount(), now, offline = false)
                    true
                } else {
                    fallbackAfterFailure("Remote catalog returned HTTP ${metadataResponse.code()}")
                }
            }
        } catch (e: Exception) {
            log.warn("Remote catalog refresh failed", e)
            fallbackAfterFailure(e.message ?: "Network error")
        }
    }

    suspend fun setFavorite(toolId: String, favorite: Boolean) = withContext(Dispatchers.IO) {
        db.setFavorite(toolId, favorite)
    }

    suspend fun toggleFavorite(toolId: String): Boolean = withContext(Dispatchers.IO) {
        val current = db.getToolById(toolId) ?: return@withContext false
        val next = !current.isFavorite
        db.setFavorite(toolId, next)
        next
    }

    suspend fun getToolDetails(id: String): ToolDetails? = withContext(Dispatchers.IO) {
        val safeId = LaunchArgs.sanitizeToolId(id) ?: return@withContext null
        val tool = db.getToolById(safeId) ?: return@withContext null
        var readme = tool.readme
        if (readme.isNullOrBlank()) {
            readme = runCatching { api.getToolReadme(safeId).body() }.getOrNull()
            if (readme.isNullOrBlank()) {
                readme = snapshot.readme(safeId)
            }
            if (!readme.isNullOrBlank()) {
                db.updateReadme(safeId, readme)
            }
        }
        tool.toDetailDomain(readme.orEmpty())
    }

    fun thumbnailUrl(baseUrl: String, toolId: String): String =
        baseUrl.trimEnd('/') + "/metadata/thumbnail/$toolId.webp"

    private fun applyMetadata(
        metadata: MetadataDto,
        stats: Map<String, RepoStatsDto>,
        stars: Map<String, Int>,
    ) {
        val existing = db.getAllTools().associateBy { it.id }
        val records = metadata.tools.mapNotNull { dto ->
            dto.toRecord(existing[dto.id], stats, stars)
        }
        if (records.isNotEmpty()) {
            db.replaceCatalog(records)
        }
    }

    private fun fallbackAfterFailure(reason: String): Boolean {
        return if (db.toolCount() > 0) {
            _status.value = CatalogStatus(
                source = CatalogSource.CACHE,
                toolCount = db.toolCount(),
                lastRefreshEpochMs = db.getMeta("last_refresh")?.toLongOrNull(),
                offline = true,
                message = reason,
            )
            true
        } else {
            loadSnapshot(reason)
        }
    }

    private fun loadSnapshot(reason: String? = null): Boolean {
        val metadata = snapshot.metadata() ?: return false
        val stats = snapshot.repoStats()?.stats.orEmpty()
        val stars = snapshot.stars()?.stars.orEmpty()
        applyMetadata(metadata, stats, stars)
        _status.value = CatalogStatus(
            source = CatalogSource.SNAPSHOT,
            toolCount = db.toolCount(),
            lastRefreshEpochMs = null,
            offline = true,
            message = reason,
        )
        return db.toolCount() > 0
    }
}
