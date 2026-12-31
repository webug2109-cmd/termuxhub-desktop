package app.slab.install

import app.slab.data.remote.dto.CommandMappingsDto
import app.slab.platform.OsFamily
import app.slab.platform.detectOs

data class DistroSuggestion(
    val label: String,
    val commands: List<String>,
)

data class InstallPresentation(
    val originalLines: List<String>,
    val originalBlock: String,
    val debian: DistroSuggestion?,
    val kali: DistroSuggestion?,
    val windowsWsl: DistroSuggestion?,
    val androidSpecific: Boolean,
    val unverified: Boolean,
    val note: String,
    val wslSetupUrl: String,
)

class CommandSuggestions(private val mappings: CommandMappingsDto) {
    fun present(toolId: String, category: String, install: String, wslSetupUrl: String): InstallPresentation {
        val originalLines = install.lines().map { it.trimEnd() }.filter { it.isNotBlank() }
        val mapping = mappings.tools[toolId]
        val androidCategory = mappings.androidCategories.any { it.equals(category, ignoreCase = true) }
        val androidSpecific = mapping?.androidSpecific == true || androidCategory
        val debian = mapping?.debian?.commands?.takeIf { it.isNotEmpty() }?.let {
            DistroSuggestion("Suggested for Debian", it)
        }
        val kali = mapping?.kali?.commands?.takeIf { it.isNotEmpty() }?.let {
            DistroSuggestion("Suggested for Kali", it)
        }
        val windows = when {
            debian != null -> DistroSuggestion(
                "Suggested for Windows via WSL (Debian shell, not PowerShell)",
                debian.commands,
            )
            kali != null -> DistroSuggestion(
                "Suggested for Windows via WSL (Kali/Debian shell, not PowerShell)",
                kali.commands,
            )
            else -> null
        }
        val unverified = debian == null && kali == null && !androidSpecific
        val note = when {
            androidSpecific -> mapping?.reason
                ?: "This catalog entry is Android-specific. Desktop compatibility is unverified."
            unverified -> "No reviewed desktop mapping. Desktop compatibility is unverified. Use the original Termux commands as a reference and read the upstream README."
            else -> "Reviewed desktop suggestions are copy-only. SLAB never runs install commands."
        }
        return InstallPresentation(
            originalLines = originalLines,
            originalBlock = originalLines.joinToString("\n"),
            debian = debian,
            kali = kali,
            windowsWsl = if (detectOs() == OsFamily.WINDOWS || windows != null) windows else windows,
            androidSpecific = androidSpecific,
            unverified = unverified,
            note = note,
            wslSetupUrl = mappings.wslSetupUrl ?: wslSetupUrl,
        )
    }
}
