package app.slab.platform

import org.slf4j.LoggerFactory
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI

object DesktopActions {
    private val log = LoggerFactory.getLogger(DesktopActions::class.java)

    fun copyToClipboard(text: String) {
        val clipboard = Toolkit.getDefaultToolkit().systemClipboard
        clipboard.setContents(StringSelection(text), null)
    }

    fun openHttpUrl(raw: String): Boolean {
        val uri = runCatching { URI(raw.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            log.warn("Blocked non-http(s) URL")
            return false
        }
        return try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri)
                true
            } else {
                openWithOsFallback(uri.toString())
            }
        } catch (e: Exception) {
            log.warn("Desktop browse failed, trying OS fallback", e)
            openWithOsFallback(uri.toString())
        }
    }

    private fun openWithOsFallback(url: String): Boolean {
        val command = when (detectOs()) {
            OsFamily.WINDOWS -> listOf("rundll32", "url.dll,FileProtocolHandler", url)
            OsFamily.LINUX, OsFamily.OTHER -> listOf("xdg-open", url)
        }
        return try {
            ProcessBuilder(command).start()
            true
        } catch (e: Exception) {
            log.error("Failed to open URL", e)
            false
        }
    }
}
