package com.example.calendartodo.di

import android.content.Context
import androidx.room.Room
import com.example.calendartodo.data.local.dao.CalendarEventDao
import com.example.calendartodo.data.local.database.CalendarDatabase
import com.example.calendartodo.data.repository.CalendarRepositoryImpl
import com.example.calendartodo.domain.repository.CalendarRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * ========================================
 * 依赖注入模块 - AppModule
 * ========================================
 * 提供应用级别的依赖注入
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    /**
     * 提供 Room 数据库实例
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): CalendarDatabase {
        return Room.databaseBuilder(
            context,
            CalendarDatabase::class.java,
            CalendarDatabase.DATABASE_NAME
        ).build()
    }
    
    /**
     * 提供 CalendarEventDao
     */
    @Provides
    @Singleton
    fun provideCalendarEventDao(
        database: CalendarDatabase
    ): CalendarEventDao {
        return database.calendarEventDao()
    }
}

/**
 * ========================================
 * 依赖绑定模块 - RepositoryModule
 * ========================================
 * 绑定 Repository 接口到实现
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindCalendarRepository(
        impl: CalendarRepositoryImpl
    ): CalendarRepository
}
