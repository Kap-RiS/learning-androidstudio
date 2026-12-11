package com.example.learn_androidstudio.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.learn_androidstudio.data.local.dao.AppDetailsDao
import com.example.learn_androidstudio.data.local.entity.AppEntity

@Database(entities = [AppEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}