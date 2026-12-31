package app.slab.data.snapshot

import app.slab.data.remote.dto.CommandMappingsDto
import app.slab.data.remote.dto.HallOfFameIndexDto
import app.slab.data.remote.dto.MetadataDto
import app.slab.data.remote.dto.RepoStatsRootDto
import app.slab.data.remote.dto.StarsDto
import com.squareup.moshi.Moshi
import org.slf4j.LoggerFactory

class SnapshotStore(private val moshi: Moshi) {
    private val log = LoggerFactory.getLogger(SnapshotStore::class.java)

    fun metadata(): MetadataDto? = readJson("metadata/metadata.json", MetadataDto::class.java)

    fun stars(): StarsDto? = readJson("metadata/stars.json", StarsDto::class.java)

    fun repoStats(): RepoStatsRootDto? = readJson("metadata/repo_stats.json", RepoStatsRootDto::class.java)

    fun hallIndex(): HallOfFameIndexDto? = readJson("metadata/halloffame/index.json", HallOfFameIndexDto::class.java)

    fun readme(id: String): String? = readText("metadata/readme/$id.md")

    fun hallMarkdown(id: String): String? = readText("metadata/halloffame/$id.md")

    fun mappings(): CommandMappingsDto? = readJson("mappings/desktop-commands.json", CommandMappingsDto::class.java)

    fun thumbnailBytes(id: String): ByteArray? = readBytes("metadata/thumbnail/$id.webp")

    fun whatsNew(): String = readText("whatsnew.md").orEmpty()

    private fun <T> readJson(path: String, type: Class<T>): T? {
        val text = readText(path) ?: return null
        return runCatching { moshi.adapter(type).fromJson(text) }
            .onFailure { log.warn("Failed to parse snapshot {}", path, it) }
            .getOrNull()
    }

    private fun readText(path: String): String? =
        javaClass.classLoader.getResourceAsStream(path)?.bufferedReader()?.use { it.readText() }

    private fun readBytes(path: String): ByteArray? =
        javaClass.classLoader.getResourceAsStream(path)?.use { it.readBytes() }
}
