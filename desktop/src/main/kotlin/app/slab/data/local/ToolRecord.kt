package app.slab.data.local

data class ToolRecord(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val forks: Int = 0,
    val issues: Int = 0,
    val pullRequests: Int = 0,
    val license: String? = null,
    val installCommand: String?,
    val repoUrl: String?,
    val thumbnail: String?,
    val updatedAt: Long = 0L,
    val isFavorite: Boolean = false,
    val author: String? = "",
    val requireRoot: Boolean = false,
    val publishedAt: String? = null,
    val stars: Int = 0,
    val tags: List<String>? = null,
    val readme: String? = null,
)

data class HallRecord(
    val id: String,
    val github: String,
    val speciality: String,
    val profileUrl: String,
    val contribution: String,
)
