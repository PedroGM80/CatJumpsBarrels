package dev.pgm.game.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import dev.pgm.game.di.initKoin
import dev.pgm.game.presentation.demo.DemoBot
import dev.pgm.game.presentation.loop.runFixedStepGameLoop
import dev.pgm.game.presentation.renderer.GameRenderer
import dev.pgm.game.presentation.viewmodel.GameViewModelComplete
import dev.pgm.game.resources.AnimationProvider
import org.koin.compose.koinInject
import kotlin.random.Random

/**
 * Modo demostración para grabar vídeos promocionales: el bot juega solo, sin menús ni diálogos.
 * Tamaño de ventana con CJB_DEMO_W / CJB_DEMO_H (por defecto 1080x1350) y semilla con CJB_DEMO_SEED.
 * Uso: ./gradlew :composeApp:desktopRun -PmainClass=dev.pgm.game.presentation.ui.DemoRecorderKt
 */
fun main() {
    initKoin()
    val width = System.getenv("CJB_DEMO_W")?.toIntOrNull() ?: 1080
    val height = System.getenv("CJB_DEMO_H")?.toIntOrNull() ?: 1350
    val seed = System.getenv("CJB_DEMO_SEED")?.toIntOrNull() ?: 7

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Cat Jump Barrels demo",
            undecorated = true,
            resizable = false,
            state = WindowState(position = WindowPosition(0.dp, 0.dp), size = DpSize(width.dp, height.dp))
        ) {
            var loaded by remember { mutableStateOf(AnimationProvider.isLoaded()) }
            LaunchedEffect(Unit) {
                if (!loaded) {
                    AnimationProvider.loadAllAnimations()
                    loaded = true
                }
            }
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                if (loaded) DemoGame(Random(seed))
            }
        }
    }
}

@Composable
private fun DemoGame(random: Random) {
    val viewModel: GameViewModelComplete = koinInject()
    val gameState by viewModel.gameState.collectAsState()
    val bot = remember { DemoBot(random) }

    LaunchedEffect(Unit) {
        viewModel.resetForNewGame()
        runFixedStepGameLoop { dt ->
            val state = viewModel.gameState.value
            if (state.isGameOver) viewModel.restart() else viewModel.tick(dt, bot.input(state))
        }
    }
    GameRenderer(state = gameState, modifier = Modifier.fillMaxSize())
}
