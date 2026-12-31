package com.example.babytracker.di

import com.example.babytracker.data.BabyRepository
import com.example.babytracker.data.DefaultBabyRepository
import com.example.babytracker.data.prefs.AppPreferences
import com.example.babytracker.data.prefs.SharedPrefsAppPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBabyRepository(impl: DefaultBabyRepository): BabyRepository

    @Binds
    @Singleton
    abstract fun bindAppPreferences(impl: SharedPrefsAppPreferences): AppPreferences
}
