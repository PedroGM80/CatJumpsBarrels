package dev.pgm.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.pgm.game.input.GameInput
import kotlin.js.JsAny

private external interface BrowserNavigator : JsAny {
    val maxTouchPoints: Int
}

@JsName("navigator")
private external val browserNavigator: BrowserNavigator

/** true si el navegador tiene pantalla táctil (móvil, tablet, portátil táctil). */
fun isTouchDevice(): Boolean = runCatching { browserNavigator.maxTouchPoints > 0 }.getOrDefault(false)

/**
 * Cruceta y botón de salto en pantalla para jugar en el móvil.
 * Cada botón se mantiene pulsado mientras el dedo está encima, igual que una tecla.
 */
@Composable
fun BoxScope.TouchControls(onInputChange: ((GameInput) -> GameInput) -> Unit) {
    Row(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Cruceta
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            HoldButton("▲", onPress = { onInputChange { it.copy(up = true) } },
                onRelease = { onInputChange { it.copy(up = false) } })
            Row {
                HoldButton("◀", onPress = { onInputChange { it.copy(left = true) } },
                    onRelease = { onInputChange { it.copy(left = false) } })
                Spacer(Modifier.width(DPAD_BUTTON))
                HoldButton("▶", onPress = { onInputChange { it.copy(right = true) } },
                    onRelease = { onInputChange { it.copy(right = false) } })
            }
            HoldButton("▼", onPress = { onInputChange { it.copy(down = true) } },
                onRelease = { onInputChange { it.copy(down = false) } })
        }
        // Salto
        HoldButton(
            "JUMP",
            size = 92.dp,
            shape = CircleShape,
            color = Color(0xFFFFD700),
            onPress = { onInputChange { it.copy(jump = true) } },
            onRelease = { onInputChange { it.copy(jump = false) } }
        )
    }
}

private val DPAD_BUTTON = 60.dp

@Composable
private fun HoldButton(
    label: String,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    size: Dp = DPAD_BUTTON,
    shape: Shape = RoundedCornerShape(12.dp),
    color: Color = Color.White
) {
    var pressed by remember { mutableStateOf(false) }
    val press by rememberUpdatedState(onPress)
    val release by rememberUpdatedState(onRelease)
    Box(
        modifier = Modifier
            .size(size)
            .background(color.copy(alpha = if (pressed) 0.45f else 0.18f), shape)
            .border(2.dp, color.copy(alpha = 0.7f), shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false).consume()
                    pressed = true
                    press()
                    waitForUpOrCancellation()
                    pressed = false
                    release()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontSize = if (label.length > 1) 16.sp else 22.sp, fontWeight = FontWeight.Bold)
    }
}
