package dev.pgm.game.common

import kotlin.time.Clock

/** Milisegundos desde epoch. kotlin.time.Clock es común a JVM, JS y Wasm. */
fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
