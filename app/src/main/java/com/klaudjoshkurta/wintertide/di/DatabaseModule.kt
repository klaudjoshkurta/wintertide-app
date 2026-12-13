package com.klaudjoshkurta.wintertide.di

import android.content.Context
import androidx.room.Room
import com.klaudjoshkurta.wintertide.data.local.dao.ChecklistProgressDao
import com.klaudjoshkurta.wintertide.data.local.dao.DoorProgressDao
import com.klaudjoshkurta.wintertide.data.local.database.WintertideDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): WintertideDatabase =
        Room.databaseBuilder(context, WintertideDatabase::class.java, WintertideDatabase.NAME).build()

    @Provides
    fun provideDoorProgressDao(database: WintertideDatabase): DoorProgressDao = database.doorProgressDao()

    @Provides
    fun provideChecklistProgressDao(database: WintertideDatabase): ChecklistProgressDao =
        database.checklistProgressDao()
}
