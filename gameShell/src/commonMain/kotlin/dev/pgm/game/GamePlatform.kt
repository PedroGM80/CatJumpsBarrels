package dev.pgm.game

/**
 * Lo que la aplicación necesita de cada plataforma: portal web, anuncios y tipo de pantalla.
 * Todas las llamadas deben ser inofensivas si la plataforma no las usa.
 */
interface GamePlatform {
    /** true si se entra directo a la partida, sin menú (CrazyGames). */
    val startInGame: Boolean get() = false

    fun isTouchDevice(): Boolean

    /** Versión que se muestra en el menú. */
    val version: String get() = "1.4.0"

    /** El juego ya se ve: termina la medición de carga. */
    fun loadingStop() {}

    fun gameplayStart() {}

    fun gameplayStop() {}

    /** Hueco para un anuncio entre partidas. La plataforma decide si toca. */
    fun midgame() {}

    /** true si hay que ofrecer al jugador cambiar su consentimiento de anuncios (RGPD). */
    fun privacyOptionsRequired(): Boolean = false

    fun showPrivacyOptions() {}
}
