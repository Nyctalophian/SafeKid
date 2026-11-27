package com.example.safekid.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.safekid.data.local.dao.ActivityDao
import com.example.safekid.data.local.dao.BlockedDomainDao
import com.example.safekid.data.local.dao.ChildDeviceDao
import com.example.safekid.data.local.dao.NotificationDao
import com.example.safekid.data.local.entity.ActivityEntity
import com.example.safekid.data.local.entity.BlockedDomainEntity
import com.example.safekid.data.local.entity.ChildDeviceEntity
import com.example.safekid.data.local.entity.NotificationEntity
import com.example.safekid.data.source.FakeDataSource

@Database(
    entities = [
        ChildDeviceEntity::class,
        ActivityEntity::class,
        BlockedDomainEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SafeKidDatabase : RoomDatabase() {

    abstract fun childDeviceDao(): ChildDeviceDao
    abstract fun activityDao(): ActivityDao
    abstract fun blockedDomainDao(): BlockedDomainDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        const val DATABASE_NAME = "safekid.db"

        @Volatile
        private var INSTANCE: SafeKidDatabase? = null

        fun getInstance(context: Context): SafeKidDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SafeKidDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(SeedCallback)
                    // Sengaja TIDAK memakai fallbackToDestructiveMigration():
                    // saat versi skema naik, tulis Migration agar data orang tua tidak hilang.
                    .build()
                    .also { INSTANCE = it }
            }
        }

        /** Database di memori untuk pengujian (hilang saat ditutup). */
        fun inMemory(context: Context): SafeKidDatabase =
            Room.inMemoryDatabaseBuilder(context.applicationContext, SafeKidDatabase::class.java)
                .addCallback(SeedCallback)
                .build()
    }


    private object SeedCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            FakeDataSource.childDevices.forEach { device ->
                val values = ContentValues().apply {
                    put("id", device.id)
                    put("childName", device.childName)
                    put("deviceName", device.deviceName)
                    put("isActive", if (device.isActive) 1 else 0)
                    put("lastSyncMinutesAgo", device.lastSyncMinutesAgo)
                    put("age", device.age)
                }
                db.insert("child_devices", SQLiteDatabase.CONFLICT_REPLACE, values)
            }
        }
    }
}
