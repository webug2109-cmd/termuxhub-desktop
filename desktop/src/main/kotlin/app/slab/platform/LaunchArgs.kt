package app.slab.platform

import app.slab.Brand
import java.net.URI

data class LaunchRequest(
    val toolId: String? = null,
    val screenshotDir: String? = null,
    val overlay: String? = null,
)

object LaunchArgs {
    private val toolIdPattern = Regex("^[A-Za-z0-9._-]{1,64}$")

    fun parse(args: Array<String>): LaunchRequest {
        var toolId: String? = null
        var screenshotDir: String? = null
        var overlay: String? = null
        var i = 0
        while (i < args.size) {
            when (val arg = args[i]) {
                "--tool" -> {
                    toolId = args.getOrNull(i + 1)?.let(::sanitizeToolId)
                    i += 2
                    continue
                }
                "--screenshot-dir" -> {
                    screenshotDir = args.getOrNull(i + 1)
                    i += 2
                    continue
                }
                "--overlay" -> {
                    overlay = args.getOrNull(i + 1)
                    i += 2
                    continue
                }
                "--card-back" -> {
                    overlay = "card-back"
                }
                else -> {
                    if (toolId == null) {
                        toolId = parseToolUrl(arg)
                    }
                }
            }
            i += 1
        }
        return LaunchRequest(toolId = toolId, screenshotDir = screenshotDir, overlay = overlay)
    }

    fun parseToolUrl(raw: String): String? {
        val uri = runCatching { URI(raw.trim()) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase() != "https") return null
        if (uri.host != "maazm7d.github.io") return null
        val path = uri.path ?: return null
        if (!path.startsWith("/termuxhub/tool/")) return null
        return sanitizeToolId(path.removePrefix("/termuxhub/tool/").trim('/'))
    }

    fun sanitizeToolId(raw: String?): String? {
        val id = raw?.trim().orEmpty()
        return if (toolIdPattern.matches(id)) id else null
    }

    fun shareText(name: String, description: String, id: String): String = buildString {
        appendLine(name)
        appendLine()
        appendLine(description)
        appendLine()
        appendLine("Open in Termux Hub")
        appendLine(Brand.SHARE_BASE + id)
    }
}
