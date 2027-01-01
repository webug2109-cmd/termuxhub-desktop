package app.slab.data.local

import app.slab.platform.AppPaths
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.slf4j.LoggerFactory
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet

class SlabDatabase(
    private val dbPath: Path = AppPaths.databaseFile,
) {
    private val log = LoggerFactory.getLogger(SlabDatabase::class.java)
    private val lock = Any()
    private val revision = MutableStateFlow(0L)

    init {
        Class.forName("org.sqlite.JDBC")
        migrate()
    }

    fun observeTools(): Flow<List<ToolRecord>> = revision.map { getAllTools() }

    fun observeFavorites(): Flow<List<ToolRecord>> = revision.map { getFavorites() }

    fun observeHall(): Flow<List<HallRecord>> = revision.map { getHall() }

    fun getAllTools(): List<ToolRecord> = queryTools(
        "SELECT t.*, CASE WHEN f.tool_id IS NULL THEN 0 ELSE 1 END AS is_favorite " +
            "FROM tools t LEFT JOIN favorites f ON f.tool_id = t.id " +
            "ORDER BY t.name COLLATE NOCASE ASC",
    )

    fun getFavorites(): List<ToolRecord> = queryTools(
        "SELECT t.*, 1 AS is_favorite FROM tools t " +
            "INNER JOIN favorites f ON f.tool_id = t.id " +
            "ORDER BY t.name COLLATE NOCASE ASC",
    )

    fun getToolById(id: String): ToolRecord? = queryTools(
        "SELECT t.*, CASE WHEN f.tool_id IS NULL THEN 0 ELSE 1 END AS is_favorite " +
            "FROM tools t LEFT JOIN favorites f ON f.tool_id = t.id WHERE t.id = ?",
        id,
    ).firstOrNull()

    fun toolCount(): Int = synchronized(lock) {
        connection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery("SELECT COUNT(*) FROM tools").use { rs ->
                    if (rs.next()) rs.getInt(1) else 0
                }
            }
        }
    }

    fun favoriteIds(): Set<String> = synchronized(lock) {
        connection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery("SELECT tool_id FROM favorites").use { rs ->
                    buildSet {
                        while (rs.next()) add(rs.getString(1))
                    }
                }
            }
        }
    }

    fun replaceCatalog(tools: List<ToolRecord>) {
        synchronized(lock) {
            connection().use { conn ->
                conn.autoCommit = false
                try {
                    val favorites = mutableSetOf<String>()
                    conn.createStatement().use { st ->
                        st.executeQuery("SELECT tool_id FROM favorites").use { rs ->
                            while (rs.next()) favorites += rs.getString(1)
                        }
                    }
                    val existingReadmes = mutableMapOf<String, String?>()
                    conn.createStatement().use { st ->
                        st.executeQuery("SELECT id, readme FROM tools").use { rs ->
                            while (rs.next()) existingReadmes[rs.getString(1)] = rs.getString(2)
                        }
                    }
                    conn.createStatement().use { it.executeUpdate("DELETE FROM tools") }
                    conn.prepareStatement(
                        """
                        INSERT INTO tools(
                          id, name, description, category, forks, issues, pull_requests, license,
                          install_command, repo_url, thumbnail, updated_at, author, require_root,
                          published_at, stars, tags, readme
                        ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                        """.trimIndent(),
                    ).use { ps ->
                        tools.forEach { tool ->
                            ps.setString(1, tool.id)
                            ps.setString(2, tool.name)
                            ps.setString(3, tool.description)
                            ps.setString(4, tool.category)
                            ps.setInt(5, tool.forks)
                            ps.setInt(6, tool.issues)
                            ps.setInt(7, tool.pullRequests)
                            ps.setString(8, tool.license)
                            ps.setString(9, tool.installCommand)
                            ps.setString(10, tool.repoUrl)
                            ps.setString(11, tool.thumbnail)
                            ps.setLong(12, tool.updatedAt)
                            ps.setString(13, tool.author)
                            ps.setInt(14, if (tool.requireRoot) 1 else 0)
                            ps.setString(15, tool.publishedAt)
                            ps.setInt(16, tool.stars)
                            ps.setString(17, tool.tags?.joinToString("\u001f"))
                            ps.setString(18, tool.readme ?: existingReadmes[tool.id])
                            ps.addBatch()
                        }
                        ps.executeBatch()
                    }
                    conn.commit()
                } catch (e: Exception) {
                    conn.rollback()
                    throw e
                } finally {
                    conn.autoCommit = true
                }
            }
            bump()
        }
    }

    fun setFavorite(toolId: String, favorite: Boolean) {
        synchronized(lock) {
            connection().use { conn ->
                if (favorite) {
                    conn.prepareStatement(
                        "INSERT OR IGNORE INTO favorites(tool_id, saved_at) VALUES(?, ?)",
                    ).use { ps ->
                        ps.setString(1, toolId)
                        ps.setLong(2, System.currentTimeMillis())
                        ps.executeUpdate()
                    }
                } else {
                    conn.prepareStatement("DELETE FROM favorites WHERE tool_id = ?").use { ps ->
                        ps.setString(1, toolId)
                        ps.executeUpdate()
                    }
                }
            }
            bump()
        }
    }

    fun updateReadme(toolId: String, readme: String) {
        synchronized(lock) {
            connection().use { conn ->
                conn.prepareStatement("UPDATE tools SET readme = ? WHERE id = ?").use { ps ->
                    ps.setString(1, readme)
                    ps.setString(2, toolId)
                    ps.executeUpdate()
                }
            }
            bump()
        }
    }

    fun getHall(): List<HallRecord> = synchronized(lock) {
        connection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery("SELECT * FROM hall_of_fame ORDER BY id ASC").use { rs ->
                    buildList {
                        while (rs.next()) {
                            add(
                                HallRecord(
                                    id = rs.getString("id"),
                                    github = rs.getString("github"),
                                    speciality = rs.getString("speciality"),
                                    profileUrl = rs.getString("profile_url"),
                                    contribution = rs.getString("contribution") ?: "",
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    fun replaceHall(members: List<HallRecord>) {
        synchronized(lock) {
            connection().use { conn ->
                conn.autoCommit = false
                try {
                    conn.createStatement().use { it.executeUpdate("DELETE FROM hall_of_fame") }
                    conn.prepareStatement(
                        "INSERT INTO hall_of_fame(id, github, speciality, profile_url, contribution) VALUES(?,?,?,?,?)",
                    ).use { ps ->
                        members.forEach { member ->
                            ps.setString(1, member.id)
                            ps.setString(2, member.github)
                            ps.setString(3, member.speciality)
                            ps.setString(4, member.profileUrl)
                            ps.setString(5, member.contribution)
                            ps.addBatch()
                        }
                        ps.executeBatch()
                    }
                    conn.commit()
                } catch (e: Exception) {
                    conn.rollback()
                    throw e
                } finally {
                    conn.autoCommit = true
                }
            }
            bump()
        }
    }

    fun putMeta(key: String, value: String) {
        synchronized(lock) {
            connection().use { conn ->
                conn.prepareStatement(
                    "INSERT INTO meta(key, value) VALUES(?, ?) ON CONFLICT(key) DO UPDATE SET value = excluded.value",
                ).use { ps ->
                    ps.setString(1, key)
                    ps.setString(2, value)
                    ps.executeUpdate()
                }
            }
        }
    }

    fun getMeta(key: String): String? = synchronized(lock) {
        connection().use { conn ->
            conn.prepareStatement("SELECT value FROM meta WHERE key = ?").use { ps ->
                ps.setString(1, key)
                ps.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
            }
        }
    }

    fun schemaVersion(): Int = synchronized(lock) {
        connection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery("PRAGMA user_version").use { rs ->
                    if (rs.next()) rs.getInt(1) else 0
                }
            }
        }
    }

    private fun migrate() {
        synchronized(lock) {
            connection().use { conn ->
                val version = conn.createStatement().use { st ->
                    st.executeQuery("PRAGMA user_version").use { rs -> if (rs.next()) rs.getInt(1) else 0 }
                }
                if (version < 1) {
                    conn.createStatement().use { st ->
                        st.executeUpdate(
                            """
                            CREATE TABLE IF NOT EXISTS tools (
                              id TEXT PRIMARY KEY,
                              name TEXT NOT NULL,
                              description TEXT NOT NULL,
                              category TEXT NOT NULL,
                              forks INTEGER NOT NULL DEFAULT 0,
                              issues INTEGER NOT NULL DEFAULT 0,
                              pull_requests INTEGER NOT NULL DEFAULT 0,
                              license TEXT,
                              install_command TEXT,
                              repo_url TEXT,
                              thumbnail TEXT,
                              updated_at INTEGER NOT NULL DEFAULT 0,
                              author TEXT,
                              require_root INTEGER NOT NULL DEFAULT 0,
                              published_at TEXT,
                              stars INTEGER NOT NULL DEFAULT 0,
                              tags TEXT,
                              readme TEXT
                            )
                            """.trimIndent(),
                        )
                        st.executeUpdate(
                            """
                            CREATE TABLE IF NOT EXISTS favorites (
                              tool_id TEXT PRIMARY KEY,
                              saved_at INTEGER NOT NULL
                            )
                            """.trimIndent(),
                        )
                        st.executeUpdate(
                            """
                            CREATE TABLE IF NOT EXISTS hall_of_fame (
                              id TEXT PRIMARY KEY,
                              github TEXT NOT NULL,
                              speciality TEXT NOT NULL,
                              profile_url TEXT NOT NULL,
                              contribution TEXT
                            )
                            """.trimIndent(),
                        )
                        st.executeUpdate(
                            """
                            CREATE TABLE IF NOT EXISTS meta (
                              key TEXT PRIMARY KEY,
                              value TEXT NOT NULL
                            )
                            """.trimIndent(),
                        )
                        st.executeUpdate("PRAGMA user_version = 1")
                    }
                    log.info("Initialized SLAB database schema v1 at {}", dbPath)
                }
            }
        }
    }

    private fun queryTools(sql: String, vararg args: String): List<ToolRecord> = synchronized(lock) {
        connection().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                args.forEachIndexed { index, value -> ps.setString(index + 1, value) }
                ps.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) add(rs.toTool())
                    }
                }
            }
        }
    }

    private fun ResultSet.toTool(): ToolRecord {
        val tagsRaw = getString("tags")
        return ToolRecord(
            id = getString("id"),
            name = getString("name"),
            description = getString("description") ?: "",
            category = getString("category") ?: "Uncategorized",
            forks = getInt("forks"),
            issues = getInt("issues"),
            pullRequests = getInt("pull_requests"),
            license = getString("license"),
            installCommand = getString("install_command"),
            repoUrl = getString("repo_url"),
            thumbnail = getString("thumbnail"),
            updatedAt = getLong("updated_at"),
            isFavorite = getInt("is_favorite") == 1,
            author = getString("author"),
            requireRoot = getInt("require_root") == 1,
            publishedAt = getString("published_at"),
            stars = getInt("stars"),
            tags = tagsRaw?.split("\u001f")?.filter { it.isNotBlank() },
            readme = getString("readme"),
        )
    }

    private fun connection(): Connection {
        dbPath.parent?.toFile()?.mkdirs()
        return DriverManager.getConnection("jdbc:sqlite:${dbPath.toAbsolutePath()}").also { conn ->
            conn.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
        }
    }

    private fun bump() {
        revision.value = revision.value + 1
    }
}
