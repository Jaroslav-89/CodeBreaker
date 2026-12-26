package com.example.codebreaker.di

import com.example.codebreaker.domain.engine.DailyCodeGenerator
import com.example.codebreaker.domain.engine.SubmitGuessCalculator
import com.example.codebreaker.domain.engine.TrainingCodeGenerator
import com.example.codebreaker.domain.usecase.ExpirePreviousDailyGameUseCase
import com.example.codebreaker.domain.usecase.GetActiveGameUseCase
import com.example.codebreaker.domain.usecase.GetActiveTrainingGameUseCase
import com.example.codebreaker.domain.usecase.GetGameHistoryUseCase
import com.example.codebreaker.domain.usecase.GetGameStatsUseCase
import com.example.codebreaker.domain.usecase.GetTodayDailyGameUseCase
import com.example.codebreaker.domain.usecase.StartDailyGameUseCase
import com.example.codebreaker.domain.usecase.StartTrainingGameUseCase
import com.example.codebreaker.domain.usecase.SubmitGuessUseCase
import java.time.Clock
import org.koin.dsl.module

val domainModule = module {
    single<Clock> { Clock.systemUTC() }
    single { DailyCodeGenerator() }
    single { TrainingCodeGenerator() }
    single { SubmitGuessCalculator() }

    factory { SubmitGuessUseCase(get(), get()) }
    factory { StartDailyGameUseCase(get(), get(), get()) }
    factory { StartTrainingGameUseCase(get(), get(), get()) }
    factory { GetActiveGameUseCase(get()) }
    factory { GetActiveTrainingGameUseCase(get()) }
    factory { GetGameHistoryUseCase(get()) }
    factory { GetTodayDailyGameUseCase(get(), get()) }
    factory { ExpirePreviousDailyGameUseCase(get(), get()) }
    factory { GetGameStatsUseCase(get()) }
}
