package app.slab.data.remote

import app.slab.data.remote.dto.HallOfFameIndexDto
import app.slab.data.remote.dto.MetadataDto
import app.slab.data.remote.dto.RepoStatsRootDto
import app.slab.data.remote.dto.StarsDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface CatalogApi {
    @GET("metadata/metadata.json")
    suspend fun getMetadata(): Response<MetadataDto>

    @GET("metadata/readme/{id}.md")
    suspend fun getToolReadme(@Path("id") toolId: String): Response<String>

    @GET("metadata/stars.json")
    suspend fun getStars(): Response<StarsDto>

    @GET("metadata/repo_stats.json")
    suspend fun getRepoStats(): Response<RepoStatsRootDto>

    @GET("metadata/halloffame/index.json")
    suspend fun getHallOfFameIndex(): Response<HallOfFameIndexDto>

    @GET("metadata/halloffame/{id}.md")
    suspend fun getHallOfFameMarkdown(@Path("id") id: String): Response<String>
}
