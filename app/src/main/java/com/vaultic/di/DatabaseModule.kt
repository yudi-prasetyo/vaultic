package com.vaultic.di

import android.app.Application
import androidx.room.Room
import com.vaultic.data.datasource.local.AppDatabase
import com.vaultic.data.datasource.local.Converters
import com.vaultic.data.datasource.local.ExpenseDao
import com.vaultic.data.datasource.local.IncomeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(application: Application): AppDatabase {
        return Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "vaultic_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    @Singleton
    fun provideExpenseDao(database: AppDatabase): ExpenseDao {
        return database.expenseDao()
    }
    
    @Provides
    @Singleton
    fun provideIncomeDao(database: AppDatabase): IncomeDao {
        return database.incomeDao()
    }
    
    @Provides
    @Singleton
    fun provideConverters(): Converters {
        return Converters()
    }
}
