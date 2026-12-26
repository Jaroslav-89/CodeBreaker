package com.jaroapps.codebreaker.di

import com.jaroapps.codebreaker.data.repository.GameRepositoryImpl
import com.jaroapps.codebreaker.domain.repository.GameRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<GameRepository> {
        GameRepositoryImpl(
            database = get(),
            gameSessionDao = get(),
            guessDao = get(),
            submitGuessCalculator = get(),
        )
    }
}
