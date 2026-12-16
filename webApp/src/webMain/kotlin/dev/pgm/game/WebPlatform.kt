package dev.pgm.game

import kotlin.js.JsAny

private external interface BrowserNavigator : JsAny {
    val maxTouchPoints: Int
}

@JsName("navigator")
private external val browserNavigator: BrowserNavigator

/** Plataforma web: portal CrazyGames (si está) y detección de pantalla táctil. */
object WebPlatform : GamePlatform {
    override val startInGame: Boolean get() = Portal.isActive

    override fun isTouchDevice(): Boolean =
        runCatching { browserNavigator.maxTouchPoints > 0 }.getOrDefault(false)

    override fun loadingStop() = Portal.loadingStop()
    override fun gameplayStart() = Portal.gameplayStart()
    override fun gameplayStop() = Portal.gameplayStop()
    override fun midgame() = Portal.midgame()
}
