package com.example.babytracker.di

import android.content.Context
import androidx.room.Room
import com.example.babytracker.data.local.BabyDatabase
import com.example.babytracker.data.local.DiaperDao
import com.example.babytracker.data.local.FeedDao
import com.example.babytracker.data.local.SleepDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BabyDatabase =
        Room.databaseBuilder(context, BabyDatabase::class.java, BabyDatabase.DATABASE_NAME)
            .addMigrations(BabyDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideFeedDao(database: BabyDatabase): FeedDao = database.feedDao()

    @Provides
    fun provideDiaperDao(database: BabyDatabase): DiaperDao = database.diaperDao()

    @Provides
    fun provideSleepDao(database: BabyDatabase): SleepDao = database.sleepDao()
}
