package com.example.codebreaker.di

import androidx.room.Room
import com.example.codebreaker.data.local.database.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single<AppDatabase> {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()
    }
    single { get<AppDatabase>().gameSessionDao() }
    single { get<AppDatabase>().guessDao() }
}
