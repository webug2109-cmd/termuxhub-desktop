package app.slab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.slab.platform.DesktopActions
import app.slab.platform.OsFamily
import app.slab.platform.detectOs
import app.slab.ui.theme.PlexMonoFamily
import app.slab.ui.theme.SlabTokens
import com.pty4j.PtyProcessBuilder
import com.pty4j.WinSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Composable
fun EmbeddedTerminal(
    pendingPaste: String?,
    useWsl: Boolean,
    onToggleWsl: () -> Unit,
    onPasteConsumed: () -> Unit,
) {
    var scrollback by remember { mutableStateOf("Starting shell…\n") }
    var input by remember { mutableStateOf("") }
    val session = remember(useWsl) { PtySession(useWsl) }

    DisposableEffect(session) {
        session.start()
        onDispose { session.close() }
    }

    LaunchedEffect(session) {
        withContext(Dispatchers.IO) {
            val buf = ByteArray(1024)
            while (isActive) {
                val n = session.read(buf)
                if (n <= 0) break
                val chunk = stripAnsi(String(buf, 0, n, Charsets.UTF_8))
                withContext(Dispatchers.Main) {
                    scrollback = (scrollback + chunk).takeLast(20000)
                }
            }
        }
    }

    LaunchedEffect(pendingPaste) {
        if (!pendingPaste.isNullOrBlank()) {
            input = pendingPaste
            onPasteConsumed()
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .background(Color(0xFF0C0C10), RoundedCornerShape(12.dp))
            .border(1.dp, SlabTokens.Line, RoundedCornerShape(12.dp))
            .padding(10.dp),
    ) {
        Row {
            Text("Terminal", color = SlabTokens.Ink, fontFamily = PlexMonoFamily)
            if (detectOs() == OsFamily.WINDOWS) {
                Text(
                    if (useWsl) "  WSL" else "  PowerShell",
                    color = SlabTokens.Muted,
                    modifier = Modifier.clickable(onClick = onToggleWsl).padding(start = 8.dp),
                )
            }
            Text(
                "  Copy",
                color = SlabTokens.Muted,
                modifier = Modifier.clickable { DesktopActions.copyToClipboard(scrollback) }.padding(start = 8.dp),
            )
        }
        Text(
            text = scrollback,
            color = Color(0xFFB7F5C8),
            fontFamily = PlexMonoFamily,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth().height(180.dp).verticalScroll(rememberScrollState()),
        )
        BasicTextField(
            value = input,
            onValueChange = { input = it },
            textStyle = androidx.compose.ui.text.TextStyle(color = SlabTokens.Ink, fontFamily = PlexMonoFamily, fontSize = 13.sp),
            cursorBrush = SolidColor(SlabTokens.White),
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        session.write(input + "\n")
                        input = ""
                        true
                    } else {
                        false
                    }
                },
        )
        Text("Pasted commands run only after Enter.", color = SlabTokens.Faint, fontSize = 11.sp)
    }
}

class PtySession(private val useWsl: Boolean) {
    private var process: com.pty4j.PtyProcess? = null

    fun start() {
        val command = when (detectOs()) {
            OsFamily.WINDOWS -> if (useWsl) arrayOf("wsl.exe") else arrayOf("powershell.exe", "-NoLogo")
            else -> arrayOf(System.getenv("SHELL")?.ifBlank { null } ?: "/bin/bash", "-l")
        }
        process = PtyProcessBuilder(command)
            .setRedirectErrorStream(true)
            .setInitialColumns(100)
            .setInitialRows(24)
            .setConsole(false)
            .start()
    }

    fun read(buf: ByteArray): Int = process?.inputStream?.read(buf) ?: -1

    fun write(text: String) {
        process?.outputStream?.write(text.toByteArray())
        process?.outputStream?.flush()
    }

    fun resize(cols: Int, rows: Int) {
        process?.winSize = WinSize(cols, rows)
    }

    fun close() {
        process?.destroy()
    }
}

private fun stripAnsi(text: String): String =
    text.replace(Regex("\\u001B\\[[0-9;?]*[A-Za-z]"), "")
