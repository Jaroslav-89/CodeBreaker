package com.jaroapps.codebreaker.di

import com.jaroapps.codebreaker.domain.engine.DailyCodeGenerator
import com.jaroapps.codebreaker.domain.engine.SubmitGuessCalculator
import com.jaroapps.codebreaker.domain.engine.TrainingCodeGenerator
import com.jaroapps.codebreaker.domain.usecase.ExpirePreviousDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetActiveGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetActiveTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameHistoryUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameStatsUseCase
import com.jaroapps.codebreaker.domain.usecase.GetTodayDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.SubmitGuessUseCase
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
