package app.slab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.Text
import app.slab.platform.AppPaths
import app.slab.ui.theme.OutfitFamily
import app.slab.ui.theme.SlabTokens
import coil3.compose.AsyncImage
import java.nio.file.Files

@Composable
fun ToolThumbnail(
    toolId: String,
    catalogBaseUrl: String,
    modifier: Modifier = Modifier,
) {
    val bundled = remember(toolId) { bundledCardFile(toolId) }
    val model: Any? = bundled?.toFile()

    Box(modifier.background(Color(0xFF07070A)), contentAlignment = Alignment.Center) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "Tool thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { },
            )
        } else {
            ThumbnailFallback()
        }
    }
}

@Composable
private fun ThumbnailFallback() {
    Box(
        Modifier.fillMaxSize().background(Color(0xFF101014)),
        contentAlignment = Alignment.Center,
    ) {
        Text("No image", color = SlabTokens.Faint, fontFamily = OutfitFamily)
    }
}

private fun bundledCardFile(toolId: String): java.nio.file.Path? {
    val bytes = Thread.currentThread().contextClassLoader
        .getResourceAsStream("cards/$toolId.png")
        ?.use { it.readBytes() }
        ?: return null
    val dir = AppPaths.cacheDir.resolve("cards")
    Files.createDirectories(dir)
    val file = dir.resolve("$toolId.png")
    if (!Files.exists(file) || Files.size(file) != bytes.size.toLong()) {
        Files.write(file, bytes)
    }
    return file
}

fun thumbnailMatchCounts(): Pair<Int, Int> {
    val json = Thread.currentThread().contextClassLoader
        .getResourceAsStream("metadata/metadata.json")
        ?.bufferedReader()
        ?.use { it.readText() }
        ?: return 0 to 0
    val ids = Regex("\"id\"\\s*:\\s*\"([^\"]+)\"").findAll(json).map { it.groupValues[1] }.toList()
    var matched = 0
    var unmatched = 0
    ids.forEach { id ->
        val present = Thread.currentThread().contextClassLoader.getResource("metadata/thumbnail/$id.webp") != null
        if (present) matched++ else unmatched++
    }
    return matched to unmatched
}
