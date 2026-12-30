package dev.pgm.game.data.di

import dev.pgm.game.data.remote.FirebaseGlobalScoreRepository
import dev.pgm.game.data.repository.HighScoreRepositoryImpl
import dev.pgm.game.domain.repository.GlobalScoreRepository
import dev.pgm.game.domain.repository.HighScoreRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Módulo Koin para la capa de datos.
 * Registra los repositorios de la aplicación.
 */
val dataModule = module {
    singleOf(::HighScoreRepositoryImpl) bind HighScoreRepository::class
    single<GlobalScoreRepository> { FirebaseGlobalScoreRepository(get()) }
}
