package com.example.tbankclone

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PinLockScreen(
    userName: String,
    correctPin: String = "1234",
    onUnlock: () -> Unit
) {
    val colors = TBankTheme.colors
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun triggerError() {
        scope.launch {
            isError = true
            listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f).forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 45))
            }
            delay(250)
            enteredPin = ""
            isError = false
        }
    }

    fun onDigitClick(digit: String) {
        if (isError || enteredPin.length >= 4) return
        val nextPin = enteredPin + digit
        enteredPin = nextPin
        if (nextPin.length == 4) {
            if (nextPin == correctPin) {
                onUnlock()
            } else {
                triggerError()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.yellow),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "T",
                    color = Color(0xFF1C1C1E),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Здравствуйте, $userName",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isError) "Неверный код доступа" else "Введите код доступа (1234)",
                fontSize = 14.sp,
                color = if (isError) colors.red else colors.textSecondary
            )
            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                repeat(4) { index ->
                    val isFilled = index < enteredPin.length
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            isError -> colors.red
                            isFilled -> colors.blue
                            else -> colors.divider
                        },
                        label = "pinDot"
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            rows.forEach { rowDigits ->
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    rowDigits.forEach { digit ->
                        PinKeypadDigitButton(
                            digit = digit,
                            onClick = { onDigitClick(digit) }
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PinKeypadActionButton(onClick = onUnlock) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = colors.blue,
                        modifier = Modifier.size(30.dp)
                    )
                }
                PinKeypadDigitButton(
                    digit = "0",
                    onClick = { onDigitClick("0") }
                )
                PinKeypadActionButton(
                    onClick = {
                        if (enteredPin.isNotEmpty() && !isError) {
                            enteredPin = enteredPin.dropLast(1)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PinKeypadDigitButton(digit: String, onClick: () -> Unit) {
    val colors = TBankTheme.colors
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(colors.surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}

@Composable
fun PinKeypadActionButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
