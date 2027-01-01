package app.slab.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.slab.di.AppContainer
import app.slab.domain.model.Tool
import app.slab.install.CardCommands
import app.slab.platform.DesktopActions
import app.slab.platform.ShellSession
import app.slab.ui.UiState
import app.slab.ui.catalog.Categories
import app.slab.ui.components.AerialDeck
import app.slab.ui.components.CardFx
import app.slab.ui.components.CategoryCarousel
import app.slab.ui.components.MatrixRain
import app.slab.ui.components.SlabToolCard
import app.slab.ui.theme.OutfitFamily
import app.slab.ui.theme.PlexMonoFamily
import app.slab.ui.theme.SlabTokens
import app.slab.ui.vm.HomeViewModel

private val RIX_LINES = listOf(
    "Deck is live. Pick a card.",
    "Copy the command. Run it.",
    "Swipe the ring to move.",
    "Star the ones you keep.",
    "Open a card for the full cut.",
)

@Composable
fun HubScreen(
    viewModel: HomeViewModel,
    container: AppContainer,
    onAbout: () -> Unit,
    onHall: () -> Unit,
    onCopied: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    var categoryId by remember { mutableStateOf("all") }
    var onlySaved by remember { mutableStateOf(false) }
    var fx by remember { mutableStateOf(cardFxFrom(container.settings.selectedFx)) }
    var index by remember { mutableIntStateOf(0) }
    var line by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var showTerminal by remember { mutableStateOf(false) }
    var pendingCommand by remember { mutableStateOf<String?>(null) }
    var terminalOut by remember { mutableStateOf("Confirm a command to run it in the local shell.") }
    var useWsl by remember { mutableStateOf(container.settings.useWsl) }

    Box(Modifier.fillMaxSize().background(SlabTokens.Bg)) {
        MatrixRain(Modifier.fillMaxSize(), reducedMotion = false)
        Column(
            Modifier
                .fillMaxSize()
                .padding(start = 28.dp, end = 28.dp, top = 10.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource("brand/slab-logo.png"),
                contentDescription = "SLAB",
                modifier = Modifier.fillMaxWidth(0.72f).height(150.dp),
                contentScale = ContentScale.Fit,
            )
            when (val ui = state) {
                UiState.Loading -> Text("Loading catalog…", color = SlabTokens.Muted)
                is UiState.Error -> Text(ui.message, color = SlabTokens.Danger)
                is UiState.Success -> {
                    val category = Categories.byId(categoryId)
                    val tools = ui.data.tools.filter { tool ->
                        val matchesQuery = query.isBlank() ||
                            tool.name.contains(query, true) ||
                            tool.description.contains(query, true)
                        val matchesCat = categoryId == "all" || tool.category.equals(category.name, true)
                        val matchesSaved = !onlySaved || tool.isFavorite
                        matchesQuery && matchesCat && matchesSaved
                    }
                    LaunchedEffect(query, categoryId, onlySaved, tools.size) { index = 0 }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Terminal", color = SlabTokens.Muted, modifier = Modifier.clickable { showTerminal = !showTerminal })
                            Text("Hall of Fame", color = SlabTokens.Muted, modifier = Modifier.clickable(onClick = onHall))
                            Text("About", color = SlabTokens.Muted, modifier = Modifier.clickable(onClick = onAbout))
                        }
                        Text("${tools.size} tools", color = SlabTokens.Faint, fontSize = 12.sp)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource("brand/rix.png"),
                            contentDescription = "RIX",
                            modifier = Modifier.size(72.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = if (categoryId == "all") RIX_LINES[line % RIX_LINES.size] else category.shout,
                                color = SlabTokens.Ink,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                                    .border(1.dp, SlabTokens.Line, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                fontFamily = OutfitFamily,
                            )
                            Text(
                                "Next line",
                                color = SlabTokens.Muted,
                                modifier = Modifier.clickable { line += 1 }.padding(top = 6.dp),
                                fontSize = 12.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search a tool") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    CategoryCarousel(selectedId = categoryId, onSelect = { categoryId = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                        CardFx.entries.forEach { item ->
                            FxChip(item.name.lowercase().replaceFirstChar { it.titlecase() }, fx == item) {
                                fx = item
                                container.updateSettings { it.copy(selectedFx = item.name.lowercase()) }
                            }
                        }
                        FxChip("Saved", onlySaved, star = true) { onlySaved = !onlySaved }
                    }
                    if (tools.isEmpty()) {
                        Text("No tools match this filter", color = SlabTokens.Muted, modifier = Modifier.padding(40.dp))
                    } else {
                        val safe = index.coerceIn(0, tools.lastIndex)
                        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                            val cardHeight = ((maxHeight - 8.dp) / 1.08f).coerceAtMost(SlabTokens.CardHeight).coerceAtLeast(240.dp)
                            val cardWidth = (cardHeight * (SlabTokens.CardWidth / SlabTokens.CardHeight)).coerceAtMost(maxWidth * 0.42f)
                            AerialDeck(
                                tools = tools,
                                index = safe,
                                onIndexChange = { index = it },
                                cardHeight = cardHeight,
                                modifier = Modifier.fillMaxSize(),
                            ) { tool, selected ->
                                val presentation = container.commands.present(tool.id, tool.category, tool.installCommand.orEmpty(), app.slab.Brand.WSL_SETUP)
                                SlabToolCard(
                                    tool = tool,
                                    selected = selected,
                                    commands = CardCommands.fromCatalog(tool.installCommand.orEmpty(), presentation),
                                    fx = fx,
                                    catalogBaseUrl = container.catalogBaseUrl(),
                                    cardWidth = cardWidth,
                                    cardHeight = cardHeight,
                                    startOnBack = selected && container.launch.overlay == "card-back",
                                    onToggleSaved = { viewModel.toggleFavorite(tool.id) },
                                    onCopy = {
                                        DesktopActions.copyToClipboard(it)
                                        onCopied("Copied")
                                    },
                                    onOpened = { line = 1 },
                                )
                            }
                        }
                    }
                    if (showTerminal) {
                        TerminalPanel(
                            output = terminalOut,
                            useWsl = useWsl,
                            onToggleWsl = {
                                useWsl = !useWsl
                                container.updateSettings { it.copy(useWsl = useWsl) }
                            },
                            onRequestRun = { pendingCommand = it },
                        )
                    }
                }
            }
        }
    }

    pendingCommand?.let { command ->
        AlertDialog(
            onDismissRequest = { pendingCommand = null },
            title = { Text("Run this command?") },
            text = { Text(command, fontFamily = PlexMonoFamily) },
            confirmButton = {
                TextButton(onClick = {
                    terminalOut = runCatching { ShellSession.runConfirmed(command, useWsl) }.getOrElse { it.message ?: "Failed" }
                    pendingCommand = null
                }) { Text("Run") }
            },
            dismissButton = { TextButton(onClick = { pendingCommand = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FxChip(label: String, selected: Boolean, star: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .border(1.dp, if (selected) SlabTokens.White else SlabTokens.Line, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (star) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = SlabTokens.Ink, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(label, color = SlabTokens.Ink, fontSize = 13.sp)
    }
}

@Composable
private fun TerminalPanel(
    output: String,
    useWsl: Boolean,
    onToggleWsl: () -> Unit,
    onRequestRun: (String) -> Unit,
) {
    var input by remember { mutableStateOf("") }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .background(Color(0xFF0C0C10), RoundedCornerShape(16.dp))
            .border(1.dp, SlabTokens.Line, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Text("Embedded terminal", color = SlabTokens.Ink, fontWeight = FontWeight.SemiBold)
        Text("Commands run only after you confirm.", color = SlabTokens.Muted, fontSize = 12.sp)
        if (app.slab.platform.detectOs() == app.slab.platform.OsFamily.WINDOWS) {
            Text(if (useWsl) "Using WSL" else "Using PowerShell", color = SlabTokens.Muted, modifier = Modifier.clickable(onClick = onToggleWsl))
        }
        OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Command") })
        TextButton(onClick = { if (input.isNotBlank()) onRequestRun(input) }) { Text("Review and run", color = SlabTokens.Ink) }
        Text(output, color = SlabTokens.Muted, fontFamily = PlexMonoFamily, fontSize = 12.sp)
    }
}

private fun cardFxFrom(raw: String): CardFx =
    CardFx.entries.firstOrNull { it.name.equals(raw, true) } ?: CardFx.RANDOM
