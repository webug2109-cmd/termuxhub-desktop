package app.slab.data.mapper

import app.slab.data.local.HallRecord
import app.slab.data.local.ToolRecord
import app.slab.data.remote.dto.HallOfFameMemberDto
import app.slab.data.remote.dto.RepoStatsDto
import app.slab.data.remote.dto.ToolDto
import app.slab.domain.model.HallOfFameMember
import app.slab.domain.model.Tool
import app.slab.domain.model.ToolDetails

fun ToolDto.toRecord(
    existing: ToolRecord? = null,
    repoStats: Map<String, RepoStatsDto> = emptyMap(),
    starsMap: Map<String, Int> = emptyMap(),
): ToolRecord? {
    if (id.isBlank() || name.isBlank()) return null
    val stats = repoStats[id]
    return ToolRecord(
        id = id,
        name = name,
        description = description ?: "",
        category = category ?: "Uncategorized",
        installCommand = install,
        repoUrl = repo,
        author = author ?: "",
        requireRoot = requireRoot ?: false,
        thumbnail = thumbnail,
        forks = stats?.forks ?: existing?.forks ?: 0,
        issues = stats?.issues ?: existing?.issues ?: 0,
        pullRequests = stats?.pullRequests ?: existing?.pullRequests ?: 0,
        license = stats?.license ?: existing?.license,
        stars = starsMap[id] ?: stats?.stars ?: existing?.stars ?: 0,
        updatedAt = stats?.lastUpdated ?: existing?.updatedAt ?: System.currentTimeMillis(),
        isFavorite = existing?.isFavorite ?: false,
        publishedAt = publishedAt,
        tags = tags,
        readme = existing?.readme,
    )
}

fun ToolRecord.toDomain() = Tool(
    id = id,
    name = name,
    description = description,
    category = category,
    installCommand = installCommand,
    repoUrl = repoUrl,
    author = author ?: "",
    requireRoot = requireRoot,
    thumbnail = thumbnail,
    updatedAt = updatedAt,
    isFavorite = isFavorite,
    publishedAt = publishedAt,
    tags = tags ?: emptyList(),
    stars = stars,
    forks = forks,
    issues = issues,
    pullRequests = pullRequests,
    license = license,
)

fun ToolRecord.toDetailDomain(readme: String) = ToolDetails(
    id = id,
    title = name,
    description = description,
    readme = readme,
    installCommands = installCommand ?: "",
    repoUrl = repoUrl,
    category = category,
    stars = stars,
    forks = forks,
    issues = issues,
    pullRequests = pullRequests,
    license = license,
    lastUpdated = updatedAt,
    isFavorite = isFavorite,
)

fun HallOfFameMemberDto.toDomain(contribution: String) = HallOfFameMember(
    id = id,
    github = github,
    speciality = speciality,
    profileUrl = profile,
    contribution = contribution,
)

fun HallOfFameMember.toRecord() = HallRecord(
    id = id,
    github = github,
    speciality = speciality,
    profileUrl = profileUrl,
    contribution = contribution,
)

fun HallRecord.toDomain() = HallOfFameMember(
    id = id,
    github = github,
    speciality = speciality,
    profileUrl = profileUrl,
    contribution = contribution,
)
