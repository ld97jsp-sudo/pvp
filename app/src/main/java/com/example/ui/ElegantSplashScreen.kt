package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun ElegantSplashScreen(
    appLanguage: String,
    onTimeout: () -> Unit
) {
    var animateStart by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf(if (appLanguage == "ar") "جاري تهيئة النظام المتكامل الجديد..." else "Initializing systems...") }

    // Sequential beautiful loading feedback text strings
    LaunchedEffect(Unit) {
        animateStart = true
        delay(600)
        statusText = if (appLanguage == "ar") "جاري فحص حالة الاتصال بالخادم..." else "Verifying server connection..."
        delay(700)
        statusText = if (appLanguage == "ar") "تحميل مكتبة الأفلام والمسلسلات الحديثة..." else "Loading movies & series library..."
        delay(700)
        statusText = if (appLanguage == "ar") "مرحبًا بك في Loop pro! 🚀" else "Welcome to Loop pro! 🚀"
        delay(600)
        onTimeout()
    }

    // Dynamic brand animations
    val introScale by animateFloatAsState(
        targetValue = if (animateStart) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "intro_scale"
    )

    val introAlpha by animateFloatAsState(
        targetValue = if (animateStart) 1f else 0f,
        animationSpec = tween(1200, easing = EaseOutQuart),
        label = "intro_alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_effects")
    
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_breathing"
    )

    val shiftingDegree by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradient_shift"
    )

    // Cosmic background gradients
    val deepDarkPalette = listOf(
        Color(0xFF030305),
        Color(0xFF0A0B10),
        Color(0xFF11121A)
    )

    val dynamicAuraColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        Color(0xFFFF007F)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(deepDarkPalette))
            .drawBehind {
                // Radial beautiful color glow matching Loop's look behind the logo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            dynamicAuraColors[0].copy(alpha = 0.15f * glowAlpha),
                            dynamicAuraColors[1].copy(alpha = 0.05f * glowAlpha),
                            Color.Transparent
                        ),
                        radius = size.width * 0.7f
                    ),
                    center = center
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .graphicsLayer(
                    scaleX = introScale,
                    scaleY = introScale,
                    alpha = introAlpha
                )
        ) {
            // Elegant glowing logo capsule
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .graphicsLayer(
                        scaleX = breathingScale,
                        scaleY = breathingScale
                    )
                    .drawBehind {
                        // Ambient outer breathing glow
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = dynamicAuraColors,
                            ),
                            radius = (size.width / 2f) + 12.dp.toPx(),
                            alpha = 0.12f * glowAlpha
                        )
                    }
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                                Color(0xFFFF007F)
                            )
                        ),
                        shape = RoundedCornerShape(36.dp)
                    )
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color(0xFF08090C)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.loop_live_logo_1780514568591),
                        contentDescription = "Loop Pro Premium Launcher",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Premium brand title "LOOP PRO"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = "LOOP ",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "PRO",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 4.sp,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                                Color(0xFFFF00F0)
                            )
                        )
                    )
                )
            }

            // High-end subtitle for elegant aesthetics
            Text(
                text = if (appLanguage == "ar") "بوابة الترفيه اللامتناهية" else "THE ART OF STREAMING",
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Animated subtle slider loading bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                val infiniteProgressTransition = rememberInfiniteTransition(label = "slider_progress")
                val shiftProgress by infiniteProgressTransition.animateFloat(
                    initialValue = -0.5f,
                    targetValue = 1.5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "slide_shift"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.3f)
                        .fillMaxHeight()
                        .align(Alignment.CenterStart)
                        .graphicsLayer(
                            translationX = shiftProgress * 200.dp.value
                        )
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Animated loading text
            AnimatedContent(
                targetState = statusText,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(250)) + slideInVertically(animationSpec = tween(250)) { it / 3 }) togetherWith
                    (fadeOut(animationSpec = tween(250)) + slideOutVertically(animationSpec = tween(250)) { -it / 3 })
                },
                label = "status_anim"
            ) { target ->
                Text(
                    text = target,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
