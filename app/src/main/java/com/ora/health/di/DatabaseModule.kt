package com.ora.health.di

import android.content.Context
import androidx.room.Room
import com.ora.health.data.db.CycleDao
import com.ora.health.data.db.LogDao
import com.ora.health.data.db.MedicationDao
import com.ora.health.data.db.OraDatabase
import com.ora.health.data.security.DatabaseKeyManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        keyManager: DatabaseKeyManager
    ): OraDatabase {
        SQLiteDatabase.loadLibs(context)
        val passphrase = keyManager.getOrCreatePassphrase()
        val factory = SupportFactory(passphrase)
        return Room.databaseBuilder(context, OraDatabase::class.java, "ora.db")
            .openHelperFactory(factory)
            // Pre-release: schema additions recreate the local DB rather than ship a
            // migration. Replace with proper Migration objects before public launch.
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideCycleDao(db: OraDatabase): CycleDao = db.cycleDao()

    @Provides
    fun provideLogDao(db: OraDatabase): LogDao = db.logDao()

    @Provides
    fun provideMedicationDao(db: OraDatabase): MedicationDao = db.medicationDao()
}
