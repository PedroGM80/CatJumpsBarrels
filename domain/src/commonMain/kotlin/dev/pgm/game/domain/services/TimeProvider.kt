package dev.pgm.game.domain.services

import kotlin.time.Clock

/**
 * Interface for providing time information.
 * Allows for testable time-dependent logic by abstracting time source.
 *
 * Following Dependency Inversion Principle (SOLID)
 */
interface TimeProvider {
    /**
     * Returns the current time in milliseconds since epoch
     */
    fun currentTimeMillis(): Long
}

/** Reloj real del sistema; kotlin.time.Clock funciona igual en JVM, JS y Wasm. */
class SystemTimeProvider : TimeProvider {
    override fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
}

fun systemTimeProvider(): TimeProvider = SystemTimeProvider()
