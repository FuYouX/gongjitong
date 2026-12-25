package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.SafetyAmberBright
import kotlinx.coroutines.delay

@Composable
fun LiquidGlassSplashOverlay(
    isDark: Boolean,
    onFinished: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        appeared = true
        delay(1150L)
        onFinished()
    }

    val bgScale by animateFloatAsState(
        targetValue = if (appeared) 1.0f else 1.08f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "splash_bg_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "splash_content_alpha"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.88f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "splash_emblem_scale"
    )

    val scrimColors = if (isDark) {
        listOf(
            Color(0xFF082F49).copy(alpha = 0.62f),
            Color(0xFF075985).copy(alpha = 0.44f),
            Color(0xFF0B1220).copy(alpha = 0.78f)
        )
    } else {
        listOf(
            CobaltDark.copy(alpha = 0.34f),
            CobaltPrimary.copy(alpha = 0.20f),
            CobaltDark.copy(alpha = 0.56f)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("liquid_glass_splash_screen")
    ) {
        // Bespoke 9:16 sculptural Liquid Glass background artwork
        Image(
            painter = painterResource(id = R.drawable.img_splash_liquid_glass_1795214758895),
            contentDescription = "工计通液态玻璃开屏背景",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale)
        )

        // Atmospheric optical depth gradient overlay for crisp text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(scrimColors))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 36.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            // Centered Frosted Liquid Glass Emblem + Brand Lockup
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(emblemScale)
            ) {
                val emblemShape = RoundedCornerShape(30.dp)
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = emblemShape,
                            ambientColor = Color.Black.copy(alpha = 0.45f),
                            spotColor = Color.Black.copy(alpha = 0.45f)
                        )
                        .clip(emblemShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.32f),
                                    Color(0xFF06B6D4).copy(alpha = 0.38f),
                                    Color(0xFF8B5CF6).copy(alpha = 0.45f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.90f),
                                    Color(0xFF7DD3FC).copy(alpha = 0.45f),
                                    Color.White.copy(alpha = 0.16f)
                                )
                            ),
                            shape = emblemShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon_factory_1795046758700),
                        contentDescription = "工计通图标",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 36.sp,
                        letterSpacing = 4.sp
                    ),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                // Frosted glass tagline capsule
                val pillShape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.18f)
                                )
                            ),
                            shape = pillShape
                        )
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "个人计件 · 工时核算 · 透明工资条",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.95f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Bottom subtle badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(SafetyAmberBright.copy(alpha = 0.9f))
                )
                Text(
                    text = "纯本地离线记工本 · 数据安全私密",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
        }
    }
}
