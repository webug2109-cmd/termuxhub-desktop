package app.slab.data.remote.dto

data class MetadataDto(
    val lastUpdated: String? = null,
    val tools_count: Int? = 0,
    val tools: List<ToolDto> = emptyList(),
)

data class ToolDto(
    val id: String = "",
    val name: String = "",
    val description: String? = "",
    val category: String? = "",
    val install: String? = "",
    val repo: String? = "",
    val author: String? = "",
    val requireRoot: Boolean? = false,
    val thumbnail: String? = null,
    val updatedAt: Long? = 0L,
    val tags: List<String>? = emptyList(),
    val publishedAt: String? = null,
)

data class StarsDto(
    val lastUpdated: String? = null,
    val stars: Map<String, Int> = emptyMap(),
)

data class RepoStatsDto(
    val stars: Int = 0,
    val forks: Int = 0,
    val issues: Int = 0,
    val pullRequests: Int = 0,
    val license: String? = null,
    val lastUpdated: Long = 0L,
)

data class RepoStatsRootDto(
    val lastUpdated: String? = null,
    val stats: Map<String, RepoStatsDto> = emptyMap(),
)

data class HallOfFameIndexDto(
    val members: List<HallOfFameMemberDto> = emptyList(),
)

data class HallOfFameMemberDto(
    val id: String = "",
    val github: String = "",
    val speciality: String = "",
    val profile: String = "",
)

data class CommandMappingsDto(
    val reviewedAt: String? = null,
    val notes: String? = null,
    val wslSetupUrl: String? = null,
    val tools: Map<String, ToolMappingDto> = emptyMap(),
    val androidCategories: List<String> = emptyList(),
)

data class ToolMappingDto(
    val androidSpecific: Boolean = false,
    val reason: String? = null,
    val debian: DistroMappingDto? = null,
    val kali: DistroMappingDto? = null,
)

data class DistroMappingDto(
    val packageName: String? = null,
    @com.squareup.moshi.Json(name = "package")
    val pkg: String? = null,
    val commands: List<String> = emptyList(),
) {
    fun resolvedPackage(): String? = pkg ?: packageName
}
