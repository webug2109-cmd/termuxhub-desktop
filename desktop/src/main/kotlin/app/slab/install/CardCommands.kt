package app.slab.install

data class CardCommandSet(
    val install: String,
    val config: String,
    val usage: String,
    val debian: String? = null,
    val kali: String? = null,
)

object CardCommands {
    fun fromCatalog(install: String, presentation: InstallPresentation): CardCommandSet {
        val lines = install.lines().map { it.trim() }.filter { it.isNotBlank() }
        val installLines = lines.filter { line ->
            line.startsWith("pkg ") || line.startsWith("apt") || line.startsWith("git clone") ||
                line.startsWith("pip") || line.startsWith("curl ") || line.startsWith("wget ") ||
                line.startsWith("chmod ") || line.contains("install")
        }.ifEmpty { lines.take(1) }
        val usageLines = lines.filter { line ->
            line.startsWith("python") || line.startsWith("bash ") || line.startsWith("sh ") ||
                line.startsWith("./") || line.startsWith("php ") || line.startsWith("node ")
        }
        val config = when {
            presentation.debian != null -> presentation.debian.commands.joinToString("\n")
            presentation.kali != null -> presentation.kali.commands.joinToString("\n")
            presentation.androidSpecific -> "Android-specific. No reviewed desktop config."
            else -> "No reviewed desktop mapping. Use the original Termux commands."
        }
        return CardCommandSet(
            install = installLines.joinToString("\n").ifBlank { install.trim() },
            config = config,
            usage = usageLines.joinToString("\n").ifBlank { lines.lastOrNull().orEmpty() },
            debian = presentation.debian?.commands?.joinToString("\n"),
            kali = presentation.kali?.commands?.joinToString("\n"),
        )
    }
}
