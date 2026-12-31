package dev.pgm.game.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/** Cliente HTTP con el motor de cada plataforma, explícito para que R8 no lo pierda en Android. */
internal expect fun createHttpClient(block: HttpClientConfig<*>.() -> Unit): HttpClient
