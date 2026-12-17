package dev.pgm.game

import androidx.compose.runtime.Composable

/** Botón Atrás del sistema. En web no hace nada (allí se usa Escape). */
@Composable
expect fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit)
