package app.slab.data

import app.slab.data.local.ToolRecord
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class PlatformCommand(
    val packageName: String = "",
    @com.squareup.moshi.Json(name = "package")
    val pkg: String = "",
    val install: String = "",
    val verified: Boolean = false,
    val source: String = "",
    val note: String? = null,
    val wslInstall: String? = null,
) {
    fun resolvedPackage(): String = pkg.ifBlank { packageName }
}

data class SlabTool(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val homepage: String = "",
    val image: String = "",
    val usage: String = "",
    val config: String = "",
    val debian: PlatformCommand = PlatformCommand(),
    val kali: PlatformCommand = PlatformCommand(),
    val termux: PlatformCommand = PlatformCommand(),
    val windows: PlatformCommand = PlatformCommand(),
)

data class SlabCatalogFile(
    val version: Int = 1,
    val toolCount: Int = 0,
    val verifiedInstallFields: Int = 0,
    val unverifiedInstallFields: Int = 0,
    val tools: List<SlabTool> = emptyList(),
)

class SlabCatalog(moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()) {
    val file: SlabCatalogFile = run {
        val text = javaClass.classLoader.getResourceAsStream("catalog/slab-tools.json")
            ?.bufferedReader()?.use { it.readText() }
            ?: error("Missing catalog/slab-tools.json")
        moshi.adapter(SlabCatalogFile::class.java).fromJson(text) ?: error("Invalid SLAB catalog")
    }

    val byId: Map<String, SlabTool> = file.tools.associateBy { it.id }

    fun records(): List<ToolRecord> = file.tools.map { tool ->
        ToolRecord(
            id = tool.id,
            name = tool.name,
            description = tool.description,
            category = tool.category,
            installCommand = tool.kali.install.ifBlank { tool.debian.install },
            repoUrl = tool.homepage,
            thumbnail = tool.image,
            author = "",
            requireRoot = false,
            publishedAt = null,
            stars = 0,
            tags = listOf(tool.category),
        )
    }
}
