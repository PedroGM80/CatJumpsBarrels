package com.teckelsoft.catjump

import dev.pgm.game.GamePlatform

/** Plataforma Android: siempre táctil; el hueco entre partidas puede mostrar un anuncio. */
class AndroidPlatform(private val ads: AdManager) : GamePlatform {
    override fun isTouchDevice(): Boolean = true

    override val version: String get() = BuildConfig.VERSION_NAME

    override fun midgame() = ads.showInterstitialIfAllowed()

    override fun privacyOptionsRequired(): Boolean = ads.privacyOptionsRequired()

    override fun showPrivacyOptions() = ads.showPrivacyOptions()
}
