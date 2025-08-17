package com.cleanerx.app.common.trash.models

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import androidx.work.WorkManager
import com.cleanerx.app.common.trash.TrashManagerImpl
import com.cleanerx.app.common.trash.db.TrashDatabase

@Module
@InstallIn(SingletonComponent::class)
object TrashModule {
    @Provides
    @Singleton
    fun provideTrashDatabase(appContext: Context): TrashDatabase {
        return Room.databaseBuilder(appContext, TrashDatabase::class.java, "trash-db").build()
    }

    @Provides
    @Singleton
    fun provideTrashManager(appContext: Context, db: TrashDatabase, wm: WorkManager): TrashManager {
        return TrashManagerImpl(appContext, db, workManager = wm)
    }
}