package app.slab.data.repository

import app.slab.data.local.SlabDatabase
import app.slab.data.mapper.toDomain
import app.slab.data.mapper.toRecord
import app.slab.data.remote.CatalogApi
import app.slab.data.snapshot.SnapshotStore
import app.slab.domain.model.HallOfFameMember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory

class HallRepository(
    private val db: SlabDatabase,
    private val api: CatalogApi,
    private val snapshot: SnapshotStore,
) {
    private val log = LoggerFactory.getLogger(HallRepository::class.java)

    fun observeMembers(): Flow<List<HallOfFameMember>> =
        db.observeHall().map { rows -> rows.map { it.toDomain() } }

    suspend fun bootstrap() = withContext(Dispatchers.IO) {
        if (db.getHall().isEmpty()) {
            loadSnapshot()
        }
        refresh()
    }

    suspend fun refresh(): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = api.getHallOfFameIndex()
            val members = response.body()?.members
            if (!response.isSuccessful || members.isNullOrEmpty()) {
                return@withContext loadSnapshot()
            }
            val resolved = coroutineScope {
                members.map { dto ->
                    async {
                        val markdown = runCatching { api.getHallOfFameMarkdown(dto.id).body() }.getOrNull()
                            ?: snapshot.hallMarkdown(dto.id)
                            ?: ""
                        dto.toDomain(markdown)
                    }
                }.awaitAll()
            }
            db.replaceHall(resolved.map { it.toRecord() })
            true
        } catch (e: Exception) {
            log.warn("Hall of Fame refresh failed", e)
            loadSnapshot()
        }
    }

    private fun loadSnapshot(): Boolean {
        val index = snapshot.hallIndex() ?: return db.getHall().isNotEmpty()
        val records = index.members.map { dto ->
            dto.toDomain(snapshot.hallMarkdown(dto.id).orEmpty()).toRecord()
        }
        if (records.isNotEmpty()) db.replaceHall(records)
        return records.isNotEmpty()
    }
}
