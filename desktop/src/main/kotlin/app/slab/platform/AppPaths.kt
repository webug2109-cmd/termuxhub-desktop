package app.slab.platform

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories

object AppPaths {
    val os: OsFamily = detectOs()

    val dataDir: Path by lazy {
        val dir = when (os) {
            OsFamily.WINDOWS -> {
                val local = System.getenv("LOCALAPPDATA")
                if (!local.isNullOrBlank()) Path.of(local, "Slab")
                else Path.of(System.getProperty("user.home"), "AppData", "Local", "Slab")
            }
            OsFamily.LINUX, OsFamily.OTHER -> {
                val xdg = System.getenv("XDG_DATA_HOME")
                if (!xdg.isNullOrBlank()) Path.of(xdg, "slab")
                else Path.of(System.getProperty("user.home"), ".local", "share", "slab")
            }
        }
        dir.createDirectories()
        dir
    }

    val configDir: Path by lazy {
        val dir = when (os) {
            OsFamily.WINDOWS -> dataDir
            OsFamily.LINUX, OsFamily.OTHER -> {
                val xdg = System.getenv("XDG_CONFIG_HOME")
                if (!xdg.isNullOrBlank()) Path.of(xdg, "slab")
                else Path.of(System.getProperty("user.home"), ".config", "slab")
            }
        }
        dir.createDirectories()
        dir
    }

    val databaseFile: Path get() = dataDir.resolve("slab.db")
    val settingsFile: Path get() = configDir.resolve("settings.json")
    val logDir: Path by lazy { dataDir.resolve("logs").also { it.createDirectories() } }
    val cacheDir: Path by lazy { dataDir.resolve("cache").also { it.createDirectories() } }

    fun ensureReady() {
        Files.createDirectories(dataDir)
        Files.createDirectories(configDir)
        Files.createDirectories(logDir)
        System.setProperty("slab.log.dir", logDir.toAbsolutePath().toString())
    }
}

enum class OsFamily { WINDOWS, LINUX, OTHER }

fun detectOs(): OsFamily {
    val name = System.getProperty("os.name").orEmpty().lowercase()
    return when {
        name.contains("win") -> OsFamily.WINDOWS
        name.contains("linux") -> OsFamily.LINUX
        else -> OsFamily.OTHER
    }
}

fun isLinuxLike(): Boolean = detectOs() != OsFamily.WINDOWS
