package dev.pgm.game

import kotlin.js.JsAny

/**
 * Puente con el portal web (CrazyGames SDK v3), definido en index.html como `window.cjbPortal`.
 * Fuera de CrazyGames todas las llamadas son inofensivas: el shim no hace nada.
 */
private external interface PortalBridge : JsAny {
    val onPortal: Boolean
    fun gameplayStart()
    fun gameplayStop()
    fun midgame()
    fun loadingStop()
}

@JsName("cjbPortal")
private external val portalBridge: PortalBridge

object Portal {
    /** true dentro de CrazyGames: allí el jugador entra directo a la partida, sin menú. */
    val isActive: Boolean get() = runCatching { portalBridge.onPortal }.getOrDefault(false)

    /** El juego ya se ve (menú pintado): termina la medición de carga del portal. */
    fun loadingStop() = call { portalBridge.loadingStop() }
    fun gameplayStart() = call { portalBridge.gameplayStart() }
    fun gameplayStop() = call { portalBridge.gameplayStop() }

    /** Anuncio entre partidas. El portal decide si toca y silencia el audio mientras dura. */
    fun midgame() = call { portalBridge.midgame() }

    private inline fun call(block: () -> Unit) {
        runCatching(block)
    }
}
