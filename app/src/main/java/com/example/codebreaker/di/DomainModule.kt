package com.example.codebreaker.di

import com.example.codebreaker.domain.engine.DailyCodeGenerator
import com.example.codebreaker.domain.engine.TrainingCodeGenerator
import com.example.codebreaker.domain.usecase.ExpirePreviousDailyGameUseCase
import com.example.codebreaker.domain.usecase.GetActiveGameUseCase
import com.example.codebreaker.domain.usecase.GetGameStatsUseCase
import com.example.codebreaker.domain.usecase.StartDailyGameUseCase
import com.example.codebreaker.domain.usecase.StartTrainingGameUseCase
import com.example.codebreaker.domain.usecase.SubmitGuessUseCase
import org.koin.dsl.module

val domainModule = module {
    single { DailyCodeGenerator() }
    single { TrainingCodeGenerator() }
    single { SubmitGuessUseCase() }
    single { StartDailyGameUseCase(get(), get()) }
    single { StartTrainingGameUseCase(get(), get()) }
    single { GetActiveGameUseCase(get()) }
    single { ExpirePreviousDailyGameUseCase(get()) }
    single { GetGameStatsUseCase(get()) }
}
