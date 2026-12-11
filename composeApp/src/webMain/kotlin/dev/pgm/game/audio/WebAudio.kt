package dev.pgm.game.audio

import kotlin.js.JsAny

// Declaraciones mínimas de la Web Audio API. Al vivir en webMain y extender JsAny
// sirven tanto para Kotlin/JS como para Kotlin/Wasm, sin `dynamic`.

internal external class AudioContext : JsAny {
    val currentTime: Double
    val state: String
    val destination: AudioNode
    fun resume(): JsAny?
    fun createOscillator(): OscillatorNode
    fun createGain(): GainNode
}

internal open external class AudioNode : JsAny {
    fun connect(destination: AudioNode): AudioNode
}

internal external class OscillatorNode : AudioNode {
    var type: String
    val frequency: AudioParam
    fun start(time: Double)
    fun stop(time: Double)
}

internal external class GainNode : AudioNode {
    val gain: AudioParam
}

internal external class AudioParam : JsAny {
    fun setValueAtTime(value: Double, time: Double): AudioParam
    fun linearRampToValueAtTime(value: Double, time: Double): AudioParam
    fun exponentialRampToValueAtTime(value: Double, time: Double): AudioParam
}

/** Forma de onda de un oscilador. */
internal enum class Wave(val jsName: String) { SQUARE("square"), SINE("sine"), TRIANGLE("triangle") }

/**
 * Sintetizador mínimo compartido por efectos y música: un oscilador con
 * envolvente de volumen para evitar chasquidos.
 *
 * El AudioContext se crea la primera vez que suena algo (tras un clic o una tecla),
 * como exigen los navegadores.
 */
internal object Synth {

    private var context: AudioContext? = null

    /** Devuelve el contexto listo para sonar, o null si el navegador no tiene audio. */
    fun context(): AudioContext? {
        val ctx = context ?: runCatching { AudioContext() }.getOrNull()?.also { context = it } ?: return null
        if (ctx.state == "suspended") runCatching { ctx.resume() }
        return ctx
    }

    fun now(): Double = context()?.currentTime ?: 0.0

    /**
     * Toca una nota.
     * @param endFrequency si no es null, la frecuencia baja o sube hasta ella (barrido).
     * @param sustain fracción del volumen que se mantiene tras el ataque (1 = plano).
     * @return el oscilador, para poder pararlo antes de tiempo.
     */
    fun note(
        frequency: Double,
        start: Double,
        duration: Double,
        volume: Double,
        wave: Wave,
        endFrequency: Double? = null,
        attack: Double = duration * 0.1,
        release: Double = duration * 0.1,
        sustain: Double = 1.0,
    ): OscillatorNode? = runCatching {
        val ctx = context() ?: return null
        val osc = ctx.createOscillator()
        val gain = ctx.createGain()
        osc.type = wave.jsName
        osc.frequency.setValueAtTime(frequency, start)
        if (endFrequency != null) osc.frequency.exponentialRampToValueAtTime(endFrequency, start + duration)

        val g = gain.gain
        g.setValueAtTime(0.0, start)
        g.linearRampToValueAtTime(volume, start + attack)
        g.linearRampToValueAtTime(volume * sustain, start + attack + release)
        g.setValueAtTime(volume * sustain, start + duration - release)
        g.linearRampToValueAtTime(0.0, start + duration)

        osc.connect(gain)
        gain.connect(ctx.destination)
        osc.start(start)
        osc.stop(start + duration + 0.01)
        osc
    }.getOrNull()
}
