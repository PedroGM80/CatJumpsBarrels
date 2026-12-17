package dev.pgm.game.audio

/**
 * Implementación Android del controlador de música usando MusicPlayer.
 */
actual object MusicController {
    
    actual fun playMenuMusic() {
        MusicPlayer.playMenuMusic()
    }
    
    actual fun stopMusic() {
        MusicPlayer.stopMusic()
    }
}
