package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.focusable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var activationCode by remember { mutableStateOf("") }
    val isLoggingIn by viewModel.isLoggingIn.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val themeAccent by viewModel.themeAccent.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()

    // Highly professional interactive breathing glow
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.03f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    // Cyber gorgeous gradient
    val cyberGradient = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    val gridColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.025f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07080A))
            .drawBehind {
                val cellSize = 30.dp.toPx()
                val width = size.width
                val height = size.height
                var x = 0f
                while (x < width) {
                    drawLine(
                        color = gridColor,
                        start = androidx.compose.ui.geometry.Offset(x, 0f),
                        end = androidx.compose.ui.geometry.Offset(x, height),
                        strokeWidth = 1f
                    )
                    x += cellSize
                }
                var y = 0f
                while (y < height) {
                    drawLine(
                        color = gridColor,
                        start = androidx.compose.ui.geometry.Offset(0f, y),
                        end = androidx.compose.ui.geometry.Offset(width, y),
                        strokeWidth = 1f
                    )
                    y += cellSize
                }
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background glowing orb
        Box(
            modifier = Modifier
                .size(320.dp)
                .align(Alignment.Center)
                .graphicsLayer(scaleX = glowScale, scaleY = glowScale)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha),
                            Color.Transparent
                        )
                    )
                )
        )

        // Floating pill language selector
        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131519)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
                .wrapContentSize()
                .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(30.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    Triple("ar", "العربية", "🇸🇦"),
                    Triple("en", "English", "🇺🇸"),
                    Triple("fr", "Français", "🇫🇷")
                ).forEach { (code, name, flag) ->
                    val isSelected = appLanguage == code
                    var isLangFocused by remember { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .onFocusChanged { isLangFocused = it.isFocused }
                            .focusable()
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else if (isLangFocused) {
                                    Color.White.copy(alpha = 0.15f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .border(
                                width = if (isLangFocused) 1.5.dp else 1.dp,
                                color = if (isLangFocused) Color.White else if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.setAppLanguage(code) }
                            .onKeyEvent { keyEvent ->
                                if ((keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter || keyEvent.key == Key.DirectionCenter) &&
                                    keyEvent.type == KeyEventType.KeyDown) {
                                    viewModel.setAppLanguage(code)
                                    true
                                } else {
                                    false
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = flag, fontSize = 12.sp)
                            Text(
                                text = name,
                                color = if (isSelected) Color.Black else if (isLangFocused) Color.White else Color.Gray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        val scrollState = rememberScrollState()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(scrollState)
                .padding(top = 110.dp, bottom = 24.dp)
        ) {
            // Elegant Medallion with Logo image & Fallback representation
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(cyberGradient)
                    .padding(1.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF0F1115)),
                    contentAlignment = Alignment.Center
                ) {
                     Image(
                        painter = painterResource(id = R.drawable.loop_live_logo_1780514568591),
                        contentDescription = "Loop Pro Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Brand typography
            Text(
                text = "LOOP PRO",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 6.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = LocaleHelper.translate("welcome_to", appLanguage),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp)
            )

            Text(
                text = if (appLanguage == "ar") "بوابة البث والقنوات المباشرة الذكية" else if (appLanguage == "fr") "Portail Intelligent de Streaming Direct" else "Smart Live TV & Streaming Portal",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 3.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Glassmorphic Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131519)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.02f)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = LocaleHelper.translate("activation_code", appLanguage),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Text(
                        text = LocaleHelper.translate("enter_code", appLanguage),
                        color = Color.Gray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 3.dp, bottom = 18.dp)
                    )

                    // Error presentation with animated container
                    AnimatedVisibility(
                        visible = loginError != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .background(Color(0xFFFF1744).copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFFFF1744).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = loginError ?: "",
                                color = Color(0xFFFF5252),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Input target text box
                    val keyboardController = LocalSoftwareKeyboardController.current
                    var isTextFieldFocused by remember { mutableStateOf(false) }
                    OutlinedTextField(
                        value = activationCode,
                        onValueChange = { activationCode = it },
                        placeholder = {
                            Text(
                                text = LocaleHelper.translate("code_example", appLanguage),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = Color.Gray.copy(alpha = 0.4f),
                                fontSize = 15.sp
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Center,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "Key logo indicator",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                if (activationCode.isNotBlank() && !isLoggingIn) {
                                    viewModel.login(activationCode)
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                            focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .onFocusChanged { isTextFieldFocused = it.isFocused }
                            .onKeyEvent { keyEvent ->
                                if ((keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter || keyEvent.key == Key.DirectionCenter) &&
                                    keyEvent.type == KeyEventType.KeyDown) {
                                    keyboardController?.hide()
                                    if (activationCode.isNotBlank() && !isLoggingIn) {
                                        viewModel.login(activationCode)
                                        true
                                    } else {
                                        false
                                    }
                                } else {
                                    false
                                }
                            }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Premium login action button
                    var isButtonFocused by remember { mutableStateOf(false) }
                    Button(
                        onClick = { viewModel.login(activationCode) },
                        enabled = !isLoggingIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .onFocusChanged { isButtonFocused = it.isFocused }
                            .focusable()
                            .border(
                                width = if (isButtonFocused) 2.5.dp else 1.dp,
                                color = if (isButtonFocused) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .onKeyEvent { keyEvent ->
                                if ((keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter || keyEvent.key == Key.DirectionCenter) &&
                                    keyEvent.type == KeyEventType.KeyDown) {
                                    if (!isLoggingIn) {
                                        viewModel.login(activationCode)
                                        true
                                    } else {
                                        false
                                    }
                                } else {
                                    false
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (isLoggingIn) {
                                        Brush.linearGradient(listOf(Color.DarkGray, Color.Gray))
                                    } else if (isButtonFocused) {
                                        Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    } else {
                                        cyberGradient
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoggingIn) {
                                CircularProgressIndicator(
                                    color = Color.Black,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Text(
                                    text = LocaleHelper.translate("login", appLanguage),
                                    fontWeight = FontWeight.Black,
                                    color = if (isButtonFocused) Color.White else if (themeAccent == "Magenta") Color.White else Color.Black,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Intellectual rights reserved Footer
            Text(
                text = LocaleHelper.translate("rights_reserved", appLanguage),
                color = Color.White.copy(alpha = 0.15f),
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
