package com.example.signalroute.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.signalroute.data.dao.UtilisateurDao
import com.example.signalroute.data.entity.Utilisateur

@Database(
    entities = [
        Utilisateur::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MonAppStockDatabase : RoomDatabase() {

    abstract fun utilisateurDao(): UtilisateurDao

    companion object {
        @Volatile
        private var INSTANCE: MonAppStockDatabase? = null

        fun getDatabase(context: Context): MonAppStockDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MonAppStockDatabase::class.java,
                    "mon_app_stock_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}