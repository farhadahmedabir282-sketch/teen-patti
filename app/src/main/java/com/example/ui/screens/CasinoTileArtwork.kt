package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameModeItem
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonRich
import com.example.ui.theme.CyanBottom
import com.example.ui.theme.CyanTop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldRich
import com.example.ui.theme.MagentaBottom
import com.example.ui.theme.MagentaTop
import com.example.ui.theme.OrangeBottom
import com.example.ui.theme.OrangeTop
import com.example.ui.theme.PurpleBottom
import com.example.ui.theme.PurpleTop
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.RubyBottom
import com.example.ui.theme.RubyTop
import com.example.ui.theme.TextWarmWhite

@Composable
fun ScreenshotStyleGameTile(
    game: GameModeItem,
    tileWidth: Dp,
    tileHeight: Dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 450f),
        label = "tile_press"
    )

    val (bgColors, bannerColors) = remember(game.id) { tileThemeColors(game.id) }
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .testTag("game_tile_${game.id}")
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .width(tileWidth)
            .height(tileHeight)
    ) {
        // Main card body with crisp cream/gold bevel border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp)
                .shadow(8.dp, shape, ambientColor = GoldRich, spotColor = CrimsonDeep)
                .clip(shape)
                .background(Brush.verticalGradient(bgColors))
                .border(2.2.dp, GoldCream, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
        ) {
            // Glossy top sheen
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(tileHeight * 0.40f)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
            )

            // Illustrated game-specific artwork in upper 72%
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                TileCenterArtwork(gameId = game.id)
            }

            // Bottom stylized casino title ribbon matching screenshot
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(Brush.horizontalGradient(bannerColors))
                    .border(1.dp, GoldBright.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (game.id == "3_patti_poker" || game.id == "all_in_poker" || game.id == "sd_deluxe_poker") GoldBright else TextWarmWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.3.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Corner NEW (green) or HOT (orange-red) tag sticking on top-right
        if (game.badge.isNotBlank()) {
            val isNew = game.badge == "NEW"
            Surface(
                color = if (isNew) EmeraldBright else OrangeBottom,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, GoldCream),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 2.dp)
            ) {
                Text(
                    text = game.badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextWarmWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp
                    ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun TileCenterArtwork(gameId: String) {
    when (gameId) {
        "plus_slots" -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GoldBright, modifier = Modifier.size(34.dp))
                Icon(Icons.Default.Diamond, contentDescription = null, tint = CyanTop, modifier = Modifier.size(28.dp))
            }
        }
        "t10" -> {
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    MiniPlayingCard("A", "♠", CardSuitBlack, -10f)
                    MiniPlayingCard("K", "♥", CardSuitRed, 10f)
                }
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MiniPokerChip(RubyTop)
                    MiniPokerChip(RoyalBlueTop)
                    MiniPokerChip(EmeraldBright)
                }
            }
        }
        "poker" -> {
            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp), verticalAlignment = Alignment.CenterVertically) {
                MiniPlayingCard("A", "♠", CardSuitBlack, -8f)
                MiniPlayingCard("K", "♣", CardSuitBlack, 8f)
            }
        }
        "wild_gems" -> {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(66.dp)) {
                    val colors = listOf(GoldBright, EmeraldBright, MagentaTop, CyanTop, OrangeTop, PurpleTop)
                    val sweep = 360f / colors.size
                    colors.forEachIndexed { i, c ->
                        drawArc(c, i * sweep, sweep, true)
                    }
                    drawCircle(CrimsonDeep, radius = size.minDimension * 0.30f)
                    drawCircle(GoldBright, radius = size.minDimension * 0.49f, style = Stroke(3f))
                }
                Text("WILD", color = GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
        "fortune" -> {
            Canvas(modifier = Modifier.size(68.dp)) {
                val colors = listOf(GoldBright, MagentaTop, OrangeTop, PurpleTop, CyanTop, GoldRich)
                val sweep = 180f / colors.size
                colors.forEachIndexed { i, c ->
                    drawArc(c, 180f + i * sweep, sweep, true, topLeft = Offset(0f, 12f), size = Size(size.width, size.height))
                }
                drawArc(GoldCream, 180f, 180f, false, style = Stroke(4f), topLeft = Offset(0f, 12f), size = Size(size.width, size.height))
            }
        }
        "color_prediction" -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = EmeraldBright,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, GoldCream),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("7", color = TextWarmWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Surface(color = RubyTop, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        "Color",
                        color = TextWarmWhite,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
        "video_poker" -> {
            Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                MiniPlayingCard("10", "♠", CardSuitBlack, -12f, width = 26.dp, height = 38.dp)
                MiniPlayingCard("J", "♠", CardSuitBlack, -4f, width = 26.dp, height = 38.dp)
                MiniPlayingCard("Q", "♠", CardSuitBlack, 4f, width = 26.dp, height = 38.dp)
                MiniPlayingCard("A", "♠", CardSuitBlack, 12f, width = 26.dp, height = 38.dp)
            }
        }
        "all_in_poker" -> {
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    MiniPlayingCard("A", "♠", CardSuitBlack, -8f)
                    MiniPlayingCard("A", "♥", CardSuitRed, 8f)
                }
                Surface(
                    color = GoldRich,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, GoldCream),
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 14.dp)
                ) {
                    Text(
                        "ALL IN",
                        color = CrimsonDeep,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                }
            }
        }
        "sd_deluxe_poker" -> {
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    MiniPlayingCard("A", "♠", CardSuitBlack, -8f)
                    MiniPlayingCard("J", "♣", CardSuitBlack, 8f)
                }
                Surface(
                    color = CrimsonRich,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 14.dp)
                ) {
                    Text(
                        "DELUXE",
                        color = GoldBright,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
        "hunt_ace" -> {
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                    MiniPlayingCard("5", "♣", CardSuitBlack, -10f, width = 28.dp, height = 40.dp)
                    MiniPlayingCard("8", "♠", CardSuitBlack, 0f, width = 28.dp, height = 40.dp)
                    MiniPlayingCard("A", "♥", CardSuitRed, 10f, width = 28.dp, height = 40.dp)
                }
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(32.dp).offset(x = 12.dp, y = 8.dp)
                )
            }
        }
        "3_patti_poker" -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                MiniPlayingCard("A", "♥", CardSuitRed, -10f, width = 28.dp, height = 40.dp)
                MiniPlayingCard("A", "♠", CardSuitBlack, 0f, width = 28.dp, height = 40.dp)
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(GoldBright, GoldRich, GoldDeep)))
                        .border(2.dp, GoldCream, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("♠", color = CrimsonDeep, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        "4_vs_1_poker" -> {
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    MiniPlayingCard("A", "♠", CardSuitBlack, -8f)
                    MiniPlayingCard("K", "♣", CardSuitBlack, 8f)
                }
                Surface(
                    color = RubyTop,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 14.dp)
                ) {
                    Text(
                        "4 VS 1",
                        color = GoldBright,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                }
            }
        }
        "golden_land" -> {
            Canvas(modifier = Modifier.size(64.dp)) {
                val colors = listOf(GoldBright, RoyalBlueTop, GoldRich, PurpleTop, CyanTop, OrangeTop, EmeraldBright, RubyTop)
                val sweep = 360f / colors.size
                colors.forEachIndexed { i, c -> drawArc(c, i * sweep, sweep, true) }
                drawCircle(CrimsonDeep, radius = size.minDimension * 0.25f)
                drawCircle(GoldBright, radius = size.minDimension * 0.48f, style = Stroke(3.5f))
            }
        }
        else -> { // super_ace
            Box(contentAlignment = Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    MiniPlayingCard("A", "♠", CardSuitBlack, -10f)
                    MiniPlayingCard("K", "♥", CardSuitRed, 10f)
                }
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(28.dp).offset(y = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniPlayingCard(
    rank: String,
    suit: String,
    suitColor: Color,
    angle: Float,
    width: Dp = 32.dp,
    height: Dp = 44.dp
) {
    Surface(
        color = CardIvory,
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(1.dp, GoldRich),
        shadowElevation = 3.dp,
        modifier = Modifier
            .size(width, height)
            .graphicsLayer { rotationZ = angle }
    ) {
        Column(
            modifier = Modifier.padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(rank, color = suitColor, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 10.sp)
            Text(suit, color = suitColor, fontSize = 14.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun MiniPokerChip(color: Color) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, GoldCream, CircleShape)
    )
}

private fun tileThemeColors(id: String): Pair<List<Color>, List<Color>> {
    return when (id) {
        "plus_slots" -> listOf(RoyalBlueTop, PurpleBottom) to listOf(PurpleTop, PurpleBottom)
        "t10" -> listOf(OrangeTop, RubyBottom) to listOf(RubyTop, CrimsonDeep)
        "poker" -> listOf(CyanTop, RoyalBlueBottom) to listOf(RoyalBlueTop, RoyalBlueBottom)
        "wild_gems" -> listOf(MagentaTop, PurpleBottom) to listOf(PurpleTop, MagentaBottom)
        "fortune" -> listOf(PurpleTop, MagentaBottom) to listOf(MagentaTop, PurpleBottom)
        "color_prediction" -> listOf(CyanTop, RoyalBlueBottom) to listOf(RoyalBlueBottom, CrimsonDeep)
        "video_poker" -> listOf(MagentaTop, PurpleBottom) to listOf(RubyTop, MagentaBottom)
        "all_in_poker" -> listOf(GoldBright, OrangeBottom) to listOf(OrangeBottom, CrimsonDeep)
        "sd_deluxe_poker" -> listOf(EmeraldBright, EmeraldDeep) to listOf(EmeraldMid, EmeraldDeep)
        "hunt_ace" -> listOf(EmeraldMid, EmeraldDeep) to listOf(EmeraldDeep, CrimsonDeep)
        "3_patti_poker" -> listOf(GoldRich, PurpleBottom) to listOf(PurpleBottom, CrimsonDeep)
        "4_vs_1_poker" -> listOf(OrangeTop, RubyBottom) to listOf(RubyTop, CrimsonDeep)
        "golden_land" -> listOf(RoyalBlueTop, PurpleBottom) to listOf(PurpleBottom, RoyalBlueBottom)
        else -> listOf(PurpleTop, MagentaBottom) to listOf(PurpleBottom, CrimsonDeep)
    }
}
