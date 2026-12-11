package dev.pgm.game.audio

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Música procedural del menú con Web Audio (misma melodía que la versión de escritorio).
 *
 * Planificador clásico de Web Audio: cada 25 ms se programan las notas que caen en
 * los próximos 100 ms, así el ritmo no depende de la precisión del temporizador.
 */
actual object MusicController {

    private const val SIXTEENTH = 0.15
    private const val EIGHTH = 0.3
    private const val QUARTER = 0.6
    private const val HALF = 1.2
    
    // Notas (Hz) - Escala pentatónica
    private const val SILENCE = 0.0
    private const val C3 = 130.81
    private const val D3 = 146.83
    private const val E3 = 164.81
    private const val G3 = 196.0
    private const val A3 = 220.0
    private const val C4 = 261.63
    private const val D4 = 293.66
    private const val E4 = 329.63
    private const val G4 = 392.0
    private const val A4 = 440.0
    private const val C5 = 523.25
    private const val D5 = 587.33
    private const val E5 = 659.25
    private const val G5 = 783.99
    private const val A5 = 880.0
    
    // Volumen base
    private const val MELODY_VOLUME = 0.12
    private const val BASS_VOLUME = 0.08
    private const val PAD_VOLUME = 0.04

    private const val LOOKAHEAD_SECONDS = 0.1
    private const val SCHEDULER_INTERVAL_MS = 25L

    private data class Note(val frequency: Double, val duration: Double)

    private val melodyNotes = listOf(
        // Frase 1: Intro ascendente
        Note(G4, EIGHTH), Note(A4, EIGHTH), Note(C5, QUARTER),
        Note(E5, EIGHTH), Note(D5, EIGHTH), Note(C5, QUARTER),
        // Frase 2: Juguetona
        Note(G5, EIGHTH), Note(E5, EIGHTH), Note(G5, EIGHTH), Note(A5, EIGHTH),
        Note(G5, QUARTER), Note(E5, QUARTER),
        // Frase 3: Respuesta melódica
        Note(D5, EIGHTH), Note(E5, EIGHTH), Note(G5, QUARTER),
        Note(E5, EIGHTH), Note(D5, EIGHTH), Note(C5, QUARTER),
        // Frase 4: Resolución
        Note(A4, EIGHTH), Note(C5, EIGHTH), Note(D5, EIGHTH), Note(E5, EIGHTH),
        Note(C5, HALF), Note(SILENCE, QUARTER),
        // Frase 5: Variación
        Note(E5, EIGHTH), Note(G5, EIGHTH), Note(A5, QUARTER),
        Note(G5, EIGHTH), Note(E5, EIGHTH), Note(D5, QUARTER),
        // Frase 6: Cierre del loop
        Note(C5, EIGHTH), Note(D5, EIGHTH), Note(E5, EIGHTH), Note(G5, EIGHTH),
        Note(E5, QUARTER), Note(C5, QUARTER),
        // Descanso
        Note(SILENCE, QUARTER), Note(SILENCE, QUARTER)
    )
    
    private val bassNotes = listOf(
        Note(C3, QUARTER), Note(C3, QUARTER), Note(G3, QUARTER), Note(G3, QUARTER),
        Note(C3, QUARTER), Note(E3, QUARTER), Note(G3, QUARTER), Note(C3, QUARTER),
        Note(G3, QUARTER), Note(G3, QUARTER), Note(E3, QUARTER), Note(C3, QUARTER),
        Note(A3, QUARTER), Note(G3, QUARTER), Note(C3, HALF), Note(SILENCE, QUARTER),
        Note(C3, QUARTER), Note(C3, QUARTER), Note(G3, QUARTER), Note(G3, QUARTER),
        Note(A3, QUARTER), Note(G3, QUARTER), Note(E3, QUARTER), Note(C3, QUARTER),
        Note(SILENCE, QUARTER), Note(SILENCE, QUARTER)
    )
    
    private val padNotes = listOf(
        Note(E4, HALF), Note(E4, HALF), Note(G4, HALF), Note(G4, HALF),
        Note(E4, HALF), Note(G4, HALF), Note(E4, HALF), Note(E4, HALF),
        Note(G4, HALF), Note(E4, HALF), Note(E4, HALF), Note(G4, HALF),
        Note(E4, HALF), Note(D4, HALF), Note(C4, HALF), Note(SILENCE, QUARTER),
        Note(E4, HALF), Note(E4, HALF), Note(G4, HALF), Note(G4, HALF),
        Note(E4, HALF), Note(D4, HALF), Note(E4, HALF), Note(C4, HALF),
        Note(SILENCE, QUARTER), Note(SILENCE, QUARTER)
    )

    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null
    private val playing = mutableListOf<OscillatorNode>()

    actual fun playMenuMusic() {
        if (job?.isActive == true) return
        val ctx = Synth.context() ?: return
        job = scope.launch {
            var index = 0
            var nextNoteTime = ctx.currentTime
            while (isActive) {
                while (nextNoteTime < ctx.currentTime + LOOKAHEAD_SECONDS) {
                    scheduleNotes(index, nextNoteTime)
                    nextNoteTime += melodyNotes[index].duration
                    index = (index + 1) % melodyNotes.size
                }
                delay(SCHEDULER_INTERVAL_MS)
            }
        }
    }

    actual fun stopMusic() {
        job?.cancel()
        job = null
        val now = Synth.now()
        playing.forEach { runCatching { it.stop(now) } }
        playing.clear()
    }

    private fun scheduleNotes(index: Int, time: Double) {
        val melody = melodyNotes[index]
        val bass = bassNotes[index * bassNotes.size / melodyNotes.size % bassNotes.size]
        val pad = padNotes[index * padNotes.size / melodyNotes.size % padNotes.size]
        // Las notas ya terminadas no hace falta guardarlas para pararlas.
        if (playing.size > 64) playing.subList(0, playing.size - 32).clear()
        play(melody, 0.9, MELODY_VOLUME, Wave.TRIANGLE, time)
        play(bass, 0.8, BASS_VOLUME, Wave.SINE, time)
        play(pad, 0.95, PAD_VOLUME, Wave.SINE, time)
    }

    private fun play(note: Note, length: Double, volume: Double, wave: Wave, time: Double) {
        if (note.frequency <= 0) return
        Synth.note(
            frequency = note.frequency,
            start = time,
            duration = note.duration * length,
            volume = volume,
            wave = wave,
            attack = 0.05,
            release = 0.1,
            sustain = 0.7,
        )?.let(playing::add)
    }
}
