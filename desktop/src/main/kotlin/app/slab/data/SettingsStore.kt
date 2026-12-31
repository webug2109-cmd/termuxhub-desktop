package app.slab.data

import app.slab.Brand
import app.slab.platform.AppPaths
import com.squareup.moshi.Moshi
import java.nio.file.Files

data class AppSettings(
    val catalogBaseUrl: String = Brand.DEFAULT_CATALOG_BASE,
    val theme: String = "dark",
    val selectedFx: String = "random",
    val useWsl: Boolean = false,
)

class SettingsStore(private val moshi: Moshi) {
    private val adapter = moshi.adapter(AppSettings::class.java)

    fun load(): AppSettings {
        val path = AppPaths.settingsFile
        if (!Files.exists(path)) return AppSettings()
        return runCatching { adapter.fromJson(Files.readString(path)) }.getOrNull() ?: AppSettings()
    }

    fun save(settings: AppSettings) {
        Files.createDirectories(AppPaths.configDir)
        Files.writeString(AppPaths.settingsFile, adapter.toJson(settings))
    }
}
