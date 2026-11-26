package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.PlayingCard
import com.example.engine.Suit

val GoldMetallicBrush: Brush
    get() = Brush.linearGradient(
        colors = listOf(GoldBright, GoldRich, GoldDeep, GoldBright)
    )

val CasinoBackdropBrush: Brush
    get() = Brush.verticalGradient(
        colors = listOf(CrimsonMid, CrimsonRich, CrimsonDeep)
    )

@Composable
fun CasinoBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CasinoBackdropBrush)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_casino_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            GoldRich.copy(alpha = 0.14f),
                            CrimsonRich.copy(alpha = 0.45f),
                            CrimsonDeep.copy(alpha = 0.90f)
                        ),
                        radius = 1200f
                    )
                )
        )
        content()
    }
}

@Composable
fun CasinoGlossButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
    topColor: Color = GoldBright,
    bottomColor: Color = GoldDeep,
    textColor: Color = CrimsonDeep,
    borderColor: Color = GoldCream,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "btn_scale"
    )

    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .testTag(testTag)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.55f
            }
            .height(height)
            .shadow(6.dp, shape, ambientColor = GoldRich, spotColor = GoldRich)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor)
                )
            )
            .border(1.5.dp, borderColor.copy(alpha = 0.85f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top highlight reflection
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(height * 0.45f)
                .padding(horizontal = 3.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)
                    )
                )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GoldShimmerBorderBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    backgroundColor: Color = CrimsonSurface.copy(alpha = 0.90f),
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "gold_shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_x"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier,
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(
                colors = listOf(GoldDeep, GoldBright, GoldRich, GoldCream, GoldDeep),
                start = Offset(shimmerOffset - 300f, 0f),
                end = Offset(shimmerOffset + 300f, 300f)
            )
        ),
        shadowElevation = 8.dp
    ) {
        content()
    }
}

@Composable
fun PlayingCardView(
    card: PlayingCard?,
    faceUp: Boolean,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 54.dp,
    cardHeight: Dp = 76.dp,
    isHighlighted: Boolean = false
) {
    val rotation by animateFloatAsState(
        targetValue = if (faceUp && card != null) 0f else 180f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "card_flip"
    )
    val shape = RoundedCornerShape(8.dp)
    val showFront = rotation <= 90f && card != null

    Box(
        modifier = modifier
            .size(width = cardWidth, height = cardHeight)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(if (isHighlighted) 10.dp else 4.dp, shape, spotColor = GoldBright)
            .clip(shape)
            .border(
                width = if (isHighlighted) 2.dp else 1.dp,
                color = if (isHighlighted) GoldBright else GoldRich.copy(alpha = 0.85f),
                shape = shape
            )
    ) {
        if (showFront && card != null) {
            val suitColor = if (card.suit == Suit.HEARTS || card.suit == Suit.DIAMONDS) {
                CardSuitRed
            } else {
                CardSuitBlack
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CardIvory)
                    .padding(4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = card.rank.symbol,
                        color = suitColor,
                        fontSize = (cardWidth.value * 0.24f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = (cardWidth.value * 0.24f).sp
                    )
                    Text(
                        text = card.suit.symbol,
                        color = suitColor,
                        fontSize = (cardWidth.value * 0.22f).sp,
                        lineHeight = (cardWidth.value * 0.22f).sp
                    )
                }
                Text(
                    text = card.suit.symbol,
                    color = suitColor,
                    fontSize = (cardWidth.value * 0.44f).sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_card_back),
                contentDescription = "Face-down playing card",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            )
        }
    }
}

@Composable
fun GoldCoinBadge(
    size: Dp = 20.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(GoldBright, GoldRich, GoldDeep)))
            .border(1.2.dp, GoldCream, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "★",
            color = CrimsonDeep,
            fontSize = (size.value * 0.56f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

fun formatCoins(amount: Long): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}
