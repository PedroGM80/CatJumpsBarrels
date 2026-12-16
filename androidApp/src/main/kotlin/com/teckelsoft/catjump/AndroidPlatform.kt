package com.teckelsoft.catjump

import dev.pgm.game.GamePlatform

/** Plataforma Android: siempre táctil; el hueco entre partidas puede mostrar un anuncio. */
class AndroidPlatform(private val ads: AdManager) : GamePlatform {
    override fun isTouchDevice(): Boolean = true

    override fun midgame() = ads.showInterstitialIfAllowed()
}
