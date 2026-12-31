package app.slab.platform

import java.io.BufferedReader
import java.io.InputStreamReader

object ShellSession {
    fun defaultCommand(useWsl: Boolean): List<String> {
        return when (detectOs()) {
            OsFamily.WINDOWS -> if (useWsl) listOf("wsl.exe") else listOf("powershell.exe", "-NoLogo")
            OsFamily.LINUX, OsFamily.OTHER -> listOf(System.getenv("SHELL")?.ifBlank { null } ?: "/bin/bash")
        }
    }

    fun runConfirmed(command: String, useWsl: Boolean): String {
        val shell = defaultCommand(useWsl)
        val full = when {
            detectOs() == OsFamily.WINDOWS && useWsl -> shell + listOf("-e", "bash", "-lc", command)
            detectOs() == OsFamily.WINDOWS -> shell + listOf("-Command", command)
            else -> shell + listOf("-lc", command)
        }
        val process = ProcessBuilder(full).redirectErrorStream(true).start()
        val output = BufferedReader(InputStreamReader(process.inputStream)).readText()
        process.waitFor()
        return output.ifBlank { "(no output, exit ${process.exitValue()})" }
    }
}
