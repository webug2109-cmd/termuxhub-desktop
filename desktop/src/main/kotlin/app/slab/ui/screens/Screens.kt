package app.slab.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.slab.Brand
import app.slab.di.AppContainer
import app.slab.domain.model.Tool
import app.slab.install.InstallPresentation
import app.slab.platform.DesktopActions
import app.slab.platform.LaunchArgs
import app.slab.ui.SortType
import app.slab.ui.UiState
import app.slab.ui.components.GlassCard
import app.slab.ui.components.ToolGlassCard
import app.slab.ui.theme.SlabTokens
import app.slab.ui.vm.DetailViewModel
import app.slab.ui.vm.HallViewModel
import app.slab.ui.vm.HomeViewModel
import app.slab.ui.vm.SavedViewModel
import coil3.compose.AsyncImage
import com.mikepenz.markdown.coil3.Coil3ImageTransformerImpl
import com.mikepenz.markdown.m3.Markdown
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    container: AppContainer,
    onOpen: (String) -> Unit,
    onShare: (Tool) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    when (val ui = state) {
        UiState.Loading -> CenterMessage("Loading catalog…")
        is UiState.Error -> CenterMessage(ui.message)
        is UiState.Success -> {
            val data = ui.data
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = data.searchQuery,
                        onValueChange = viewModel::onSearchQueryChanged,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search tools") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh catalog", tint = SlabTokens.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(data.categories.size) { index ->
                        val (name, count) = data.categories[index]
                        FilterChip(
                            selected = data.selectedCategoryIndex == index,
                            onClick = { viewModel.onCategorySelected(index) },
                            label = { Text("$name ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SlabTokens.White,
                                selectedLabelColor = SlabTokens.Black,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SortType.entries.size) { index ->
                        val sort = SortType.entries[index]
                        FilterChip(
                            selected = data.currentSort == sort,
                            onClick = { viewModel.onSortTypeSelected(sort) },
                            label = { Text(sort.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SlabTokens.White,
                                selectedLabelColor = SlabTokens.Black,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (data.tools.isEmpty()) {
                    CenterMessage("No tools match this filter")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(280.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(data.tools, key = { it.id }) { tool ->
                            ToolGlassCard(
                                tool = tool,
                                thumbnailUrl = container.catalog.thumbnailUrl(container.catalogBaseUrl(), tool.id),
                                onOpen = onOpen,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onShare = onShare,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedScreen(
    viewModel: SavedViewModel,
    container: AppContainer,
    onOpen: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    when (val ui = state) {
        UiState.Loading -> CenterMessage("Loading saved tools…")
        is UiState.Error -> CenterMessage(ui.message)
        is UiState.Success -> {
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("Saved", style = MaterialTheme.typography.headlineSmall, color = SlabTokens.White)
                Spacer(Modifier.height(8.dp))
                Text("Bookmarks stay on this computer.", color = SlabTokens.TextSecondary)
                Spacer(Modifier.height(16.dp))
                if (ui.data.isEmpty()) {
                    CenterMessage("No saved tools yet")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ui.data, key = { it.id }) { tool ->
                            GlassCard(Modifier.fillMaxWidth().clickable { onOpen(tool.id) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = container.catalog.thumbnailUrl(container.catalogBaseUrl(), tool.id),
                                        contentDescription = null,
                                        modifier = Modifier.size(56.dp),
                                        contentScale = ContentScale.Crop,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(tool.name, color = SlabTokens.White, fontWeight = FontWeight.SemiBold)
                                        Text(tool.description, color = SlabTokens.TextSecondary, maxLines = 2)
                                    }
                                    TextButton(onClick = { viewModel.unsave(tool.id, container.catalog) }) {
                                        Text("Remove", color = SlabTokens.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    toolId: String,
    viewModel: DetailViewModel,
    container: AppContainer,
    onBack: () -> Unit,
    onCopied: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    when (val ui = state) {
        UiState.Loading -> CenterMessage("Loading tool…")
        is UiState.Error -> CenterMessage(ui.message)
        is UiState.Success -> {
            val tool = ui.data
            val presentation = container.commands.present(
                toolId = tool.id,
                category = tool.category,
                install = tool.installCommands,
                wslSetupUrl = Brand.WSL_SETUP,
            )
            SelectionContainer {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SlabTokens.White)
                    }
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column {
                            AsyncImage(
                                model = container.catalog.thumbnailUrl(container.catalogBaseUrl(), tool.id),
                                contentDescription = "${tool.title} thumbnail",
                                modifier = Modifier.fillMaxWidth().height(220.dp),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(tool.title, style = MaterialTheme.typography.headlineSmall, color = SlabTokens.White)
                            Spacer(Modifier.height(6.dp))
                            Text(tool.description, color = SlabTokens.TextSecondary)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "★ ${tool.stars}   forks ${tool.forks}   issues ${tool.issues}   PRs ${tool.pullRequests}" +
                                    (tool.license?.let { "   $it" } ?: "") +
                                    "   ${relativeTime(tool.lastUpdated)}",
                                color = SlabTokens.TextMuted,
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { viewModel.toggleFavorite(tool.id) }) {
                                Text(if (tool.isFavorite) "Saved" else "Save", color = SlabTokens.White)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    if (tool.readme.isNotBlank()) {
                        GlassCard(Modifier.fillMaxWidth()) {
                            Markdown(content = tool.readme, imageTransformer = Coil3ImageTransformerImpl)
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                    InstallSection(presentation, onCopied)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { tool.repoUrl?.let(DesktopActions::openHttpUrl) }) {
                            Text("Source Code")
                        }
                        OutlinedButton(onClick = { tool.repoUrl?.let { DesktopActions.openHttpUrl("$it/issues") } }) {
                            Text("Report Issue")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstallSection(presentation: InstallPresentation, onCopied: (String) -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column {
            Text("Original Termux commands", color = SlabTokens.White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            presentation.originalLines.forEach { line ->
                CommandRow(line, onCopied)
                Spacer(Modifier.height(8.dp))
            }
            if (presentation.originalBlock.isNotBlank()) {
                TextButton(onClick = {
                    DesktopActions.copyToClipboard(presentation.originalBlock)
                    onCopied("Copied original command block")
                }) { Text("Copy all original commands", color = SlabTokens.White) }
            }
            Spacer(Modifier.height(12.dp))
            Text(presentation.note, color = SlabTokens.TextSecondary)
            presentation.debian?.let { SuggestionBlock(it.label, it.commands, onCopied) }
            presentation.kali?.let { SuggestionBlock(it.label, it.commands, onCopied) }
            presentation.windowsWsl?.let {
                SuggestionBlock(it.label, it.commands, onCopied)
                TextButton(onClick = { DesktopActions.openHttpUrl(presentation.wslSetupUrl) }) {
                    Text("Microsoft WSL setup instructions", color = SlabTokens.White)
                }
            }
            if (presentation.unverified || presentation.androidSpecific) {
                Text("Desktop compatibility is unverified.", color = SlabTokens.TextMuted)
            }
        }
    }
}

@Composable
private fun SuggestionBlock(label: String, commands: List<String>, onCopied: (String) -> Unit) {
    Spacer(Modifier.height(12.dp))
    Text(label, color = SlabTokens.White, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    commands.forEach { line ->
        CommandRow(line, onCopied)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CommandRow(command: String, onCopied: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(command, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace, color = SlabTokens.TextPrimary)
        IconButton(onClick = {
            DesktopActions.copyToClipboard(command)
            onCopied("Copied command")
        }) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy command", tint = SlabTokens.White)
        }
    }
}

@Composable
fun HallScreen(viewModel: HallViewModel) {
    val members by viewModel.members.collectAsState()
    Column(Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("Hall of Fame", style = MaterialTheme.typography.headlineSmall, color = SlabTokens.White)
        Spacer(Modifier.height(8.dp))
        Text("Contributors from the upstream Termux Hub catalog.", color = SlabTokens.TextSecondary)
        Spacer(Modifier.height(16.dp))
        if (members.isEmpty()) {
            Text("No members found.", color = SlabTokens.TextMuted)
        } else {
            members.forEach { member ->
                GlassCard(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https://avatars.githubusercontent.com/${member.github}",
                                contentDescription = "${member.github} avatar",
                                modifier = Modifier.size(56.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(member.github, color = SlabTokens.White, fontWeight = FontWeight.SemiBold)
                                Text(member.speciality, color = SlabTokens.TextSecondary)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (member.contribution.isNotBlank()) {
                            Markdown(content = member.contribution)
                        }
                        TextButton(onClick = { DesktopActions.openHttpUrl(member.profileUrl) }) {
                            Text("GitHub", color = SlabTokens.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WhatsNewScreen(container: AppContainer) {
    Column(Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("What's New", style = MaterialTheme.typography.headlineSmall, color = SlabTokens.White)
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Markdown(content = container.snapshot.whatsNew())
        }
    }
}

@Composable
fun AboutScreen() {
    Column(
        Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource("icons/slab.png"),
            contentDescription = "SLAB icon",
            modifier = Modifier.size(96.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(Brand.APP_NAME, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = SlabTokens.White)
        Text("Desktop port credit: ${Brand.ABOUT_CREDIT}", color = SlabTokens.TextSecondary)
        Spacer(Modifier.height(16.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                Text(Brand.UNOFFICIAL_NOTICE, color = SlabTokens.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text(Brand.MODIFICATION_NOTICE, color = SlabTokens.TextSecondary)
                Spacer(Modifier.height(8.dp))
                Text("Version ${Brand.VERSION}", color = SlabTokens.TextSecondary)
                Text("Original author: ${Brand.UPSTREAM_AUTHOR}", color = SlabTokens.TextSecondary)
                Text("License: ${Brand.LICENSE_NAME}", color = SlabTokens.TextSecondary)
                Text("Upstream commit: ${Brand.UPSTREAM_COMMIT}", color = SlabTokens.TextMuted)
            }
        }
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                LinkRow("Original Termux Hub repository") { DesktopActions.openHttpUrl(Brand.UPSTREAM_REPO) }
                LinkRow("Original author GitHub") { DesktopActions.openHttpUrl(Brand.UPSTREAM_AUTHOR_GITHUB) }
                LinkRow("SLAB source repository") { DesktopActions.openHttpUrl(Brand.FORK_REPO_PLACEHOLDER) }
                LinkRow("Donate via PayPal (supports the original author, maazm7d)") { DesktopActions.openHttpUrl(Brand.PAYPAL) }
                LinkRow("Buy Me a Coffee (supports the original author, maazm7d)") { DesktopActions.openHttpUrl(Brand.BUY_ME_A_COFFEE) }
            }
        }
        Spacer(Modifier.height(12.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Column {
                Text("GPL-3.0 notice", color = SlabTokens.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3. This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY.",
                    color = SlabTokens.TextSecondary,
                )
                Spacer(Modifier.height(8.dp))
                Text(Brand.DISCLAIMER, color = SlabTokens.TextMuted)
            }
        }
    }
}

@Composable
private fun LinkRow(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = SlabTokens.White, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(SlabTokens.Black), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource("icons/slab.png"), contentDescription = null, modifier = Modifier.size(88.dp))
            Spacer(Modifier.height(16.dp))
            Text(Brand.APP_NAME, color = SlabTokens.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(color = SlabTokens.White)
        }
    }
}

@Composable
fun CenterMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = SlabTokens.TextSecondary)
    }
}

private fun relativeTime(epochMs: Long): String {
    if (epochMs <= 0L) return "unknown date"
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault())
    return formatter.format(Instant.ofEpochMilli(epochMs))
}

fun shareTool(tool: Tool, onCopied: (String) -> Unit) {
    DesktopActions.copyToClipboard(LaunchArgs.shareText(tool.name, tool.description, tool.id))
    onCopied("Copied share text")
}
