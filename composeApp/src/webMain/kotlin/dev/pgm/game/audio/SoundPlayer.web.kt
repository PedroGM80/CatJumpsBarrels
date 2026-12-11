package dev.pgm.game.audio

/**
 * Efectos de sonido retro 8-bit generados con Web Audio (iguales a la versión de escritorio).
 */
actual object SoundPlayer {

    private const val VOLUME = 0.15
    private var soundEnabled = true

    actual fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
    }

    /** Salto: barrido ascendente 200 → 600 Hz. */
    actual fun playJump() = sweep(200.0, 600.0, 0.1)

    /** Puntos: dos tonos alegres. */
    actual fun playScore() = tones(880.0 to 0.05, 1100.0 to 0.08)

    /** Muerte: barrido descendente largo 800 → 100 Hz. */
    actual fun playDeath() = sweep(800.0, 100.0, 0.4)

    /** Victoria: C5-E5-G5-C6. */
    actual fun playWin() = tones(523.0 to 0.1, 659.0 to 0.1, 784.0 to 0.1, 1047.0 to 0.2)

    actual fun playPause() = tones(440.0 to 0.05)

    actual fun playMenuSelect() = tones(660.0 to 0.03)

    actual fun playMenuConfirm() = tones(440.0 to 0.05, 880.0 to 0.1)

    /** Barril lanzado: barrido corto 300 → 150 Hz. */
    actual fun playBarrelThrow() = sweep(300.0, 150.0, 0.08)

    /** Toca tonos seguidos, uno detrás de otro. */
    private fun tones(vararg notes: Pair<Double, Double>) {
        if (!soundEnabled) return
        var t = Synth.now()
        for ((frequency, duration) in notes) {
            Synth.note(frequency, t, duration, VOLUME, Wave.SQUARE)
            t += duration
        }
    }

    private fun sweep(from: Double, to: Double, duration: Double) {
        if (!soundEnabled) return
        Synth.note(from, Synth.now(), duration, VOLUME, Wave.SQUARE, endFrequency = to)
    }
}
