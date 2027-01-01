package app.slab.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.slab.domain.model.Tool
import app.slab.install.CardCommandSet
import app.slab.ui.catalog.Categories
import app.slab.ui.theme.OutfitFamily
import app.slab.ui.theme.PlexMonoFamily
import app.slab.ui.theme.SlabTokens
import kotlinx.coroutines.delay

enum class CardFx { RANDOM, FLIP, SUCK, BURN, SHATTER, DROP }

@Composable
fun SlabToolCard(
    tool: Tool,
    selected: Boolean,
    commands: CardCommandSet,
    slabTool: app.slab.data.SlabTool?,
    fx: CardFx,
    catalogBaseUrl: String,
    cardWidth: Dp = SlabTokens.CardWidth,
    cardHeight: Dp = SlabTokens.CardHeight,
    startOnBack: Boolean = false,
    onToggleSaved: () -> Unit,
    onCopy: (String) -> Unit,
    onRunInTerminal: (String) -> Unit,
    onOpened: () -> Unit,
) {
    val category = Categories.byCatalogName(tool.category)
    var face by remember(tool.id, startOnBack) { mutableStateOf(!startOnBack) }
    var playing by remember(tool.id) { mutableStateOf<CardFx?>(null) }
    val turn = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }
    val drop = remember { Animatable(0f) }

    LaunchedEffect(playing) {
        val effect = playing ?: return@LaunchedEffect
        val chosen = if (effect == CardFx.RANDOM) {
            listOf(CardFx.FLIP, CardFx.SUCK, CardFx.BURN, CardFx.SHATTER, CardFx.DROP).random()
        } else effect
        when (chosen) {
            CardFx.FLIP, CardFx.RANDOM -> {
                turn.animateTo(90f, tween(280))
                face = false
                turn.snapTo(-90f)
                turn.animateTo(0f, tween(340))
            }
            CardFx.SUCK -> {
                scale.animateTo(0.02f, tween(680))
                alpha.animateTo(0f, tween(200))
                face = false
                scale.snapTo(1f)
                alpha.snapTo(1f)
            }
            CardFx.BURN -> {
                alpha.animateTo(0.15f, tween(700))
                face = false
                alpha.animateTo(1f, tween(260))
            }
            CardFx.SHATTER -> {
                delay(280)
                alpha.animateTo(0f, tween(640))
                face = false
                alpha.snapTo(1f)
            }
            CardFx.DROP -> {
                drop.animateTo(128f, tween(680))
                alpha.animateTo(0f, tween(200))
                face = false
                drop.snapTo(0f)
                alpha.snapTo(1f)
            }
        }
        playing = null
        onOpened()
    }

    val rim = if (selected) category.color.copy(alpha = 0.85f).compositeOverWhite() else SlabTokens.Line
    val shape = RoundedCornerShape(SlabTokens.CardRadius)
    Box(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
            .graphicsLayer {
                rotationY = turn.value
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
                translationY = drop.value
                cameraDistance = 1100f
            }
            .shadow(if (selected) 18.dp else 8.dp, shape, ambientColor = category.color.copy(alpha = 0.35f), spotColor = category.color.copy(alpha = 0.35f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(SlabTokens.CardTop, SlabTokens.CardMid, SlabTokens.CardBot)))
            .border(1.5.dp, rim, shape)
            .clickable(enabled = selected && face && playing == null) {
                playing = fx
            }
            .padding(SlabTokens.CardPadding),
    ) {
        if (face) {
            FrontFace(tool, category.color, catalogBaseUrl, onToggleSaved)
        } else {
            BackFace(tool, commands, slabTool, onCopy, onRunInTerminal) {
                face = true
            }
        }
        if (playing == CardFx.SHATTER || playing == CardFx.BURN) {
            ShatterOrBurnOverlay(playing == CardFx.BURN)
        }
    }
}

@Composable
private fun FrontFace(tool: Tool, accent: Color, catalogBaseUrl: String, onToggleSaved: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = tool.category.uppercase(),
                color = accent,
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (tool.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = "Saved",
                tint = if (tool.isFavorite) accent else SlabTokens.Muted,
                modifier = Modifier.size(20.dp).clickable(onClick = onToggleSaved),
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            ToolThumbnail(tool.id, catalogBaseUrl, Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = tool.name,
            color = SlabTokens.Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = OutfitFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = tool.description.ifBlank { "No description available" },
            color = SlabTokens.Muted,
            fontSize = 13.sp,
            fontFamily = OutfitFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text("Open", color = SlabTokens.Ink, modifier = Modifier.align(Alignment.CenterHorizontally), fontFamily = OutfitFamily)
    }
}

@Composable
private fun BackFace(
    tool: Tool,
    commands: CardCommandSet,
    slabTool: app.slab.data.SlabTool?,
    onCopy: (String) -> Unit,
    onRunInTerminal: (String) -> Unit,
    onFront: () -> Unit,
) {
    var copied by remember { mutableStateOf("") }
    var osTab by remember { mutableStateOf(if (app.slab.platform.detectOs() == app.slab.platform.OsFamily.WINDOWS) "Windows" else "Kali") }
    LaunchedEffect(copied) {
        if (copied.isNotBlank()) {
            delay(1200)
            copied = ""
        }
    }
    val platform = when (osTab) {
        "Windows" -> slabTool?.windows
        "Termux" -> slabTool?.termux
        else -> slabTool?.kali
    }
    val install = platform?.install?.ifBlank { platform.wslInstall ?: platform.note ?: "Unverified" } ?: commands.install
    val config = slabTool?.config?.ifBlank { "No verified config command." } ?: commands.config
    val usage = slabTool?.usage?.ifBlank { commands.usage } ?: commands.usage
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(
            text = tool.description.ifBlank { "No description available" },
            color = SlabTokens.Ink,
            fontSize = 13.sp,
            fontFamily = OutfitFamily,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Kali", "Windows", "Termux").forEach { tab ->
                Text(
                    tab,
                    color = if (osTab == tab) SlabTokens.Bg else SlabTokens.Ink,
                    modifier = Modifier
                        .background(if (osTab == tab) SlabTokens.White else Color.Transparent, RoundedCornerShape(999.dp))
                        .clickable { osTab = tab }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                )
            }
        }
        if (platform != null && !platform.verified) {
            Text(platform.note ?: "Unverified", color = SlabTokens.Faint, fontSize = 11.sp)
        }
        CommandBlock("Install", install, copied, onCopy) { copied = it }
        CommandBlock("Config", config, copied, onCopy) { copied = it }
        CommandBlock("Usage", usage, copied, onCopy) { copied = it }
        if (install.isNotBlank() && install != "Unverified") {
            TextButton(onClick = { onRunInTerminal(install) }) {
                Text("Run in terminal", color = SlabTokens.Ink)
            }
        }
        TextButton(onClick = onFront, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Front", color = SlabTokens.Ink)
        }
    }
}

@Composable
private fun CommandBlock(label: String, command: String, copied: String, onCopy: (String) -> Unit, mark: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = SlabTokens.Muted, fontFamily = OutfitFamily, fontSize = 11.sp)
            TextButton(onClick = {
                onCopy(command)
                mark(command)
            }) { Text(if (copied == command) "Copied" else "Copy", color = SlabTokens.Ink, fontSize = 12.sp) }
        }
        Text(
            command.ifBlank { "—" },
            color = SlabTokens.Ink,
            fontFamily = PlexMonoFamily,
            fontSize = 11.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ShatterOrBurnOverlay(burn: Boolean) {
    Box(
        Modifier
            .fillMaxSize()
            .background(if (burn) SlabTokens.Ember.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f)),
    )
}

private fun Color.compositeOverWhite(): Color = Color(
    red = red * 0.85f + 0.15f,
    green = green * 0.85f + 0.15f,
    blue = blue * 0.85f + 0.15f,
    alpha = 1f,
)
