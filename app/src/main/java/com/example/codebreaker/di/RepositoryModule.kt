package com.example.codebreaker.di

import com.example.codebreaker.data.repository.GameRepositoryImpl
import com.example.codebreaker.domain.repository.GameRepository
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
