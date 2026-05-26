package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ProjectEntity::class, PresetEntity::class], version = 1, exportSchema = false)
abstract class EditorDatabase : RoomDatabase() {
    abstract fun editorDao(): EditorDao

    companion object {
        @Volatile
        private var INSTANCE: EditorDatabase? = null

        fun getDatabase(context: Context): EditorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EditorDatabase::class.java,
                    "lumina_editor_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
