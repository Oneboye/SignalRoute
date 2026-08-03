package com.example.signalroute.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.signalroute.data.dao.CategorieDao
import com.example.signalroute.data.dao.IncidentDao
import com.example.signalroute.data.dao.NotificationDao
import com.example.signalroute.data.dao.UtilisateurDao
import com.example.signalroute.data.dao.VoteDao
import com.example.signalroute.data.entity.Categorie
import com.example.signalroute.data.entity.Incident
import com.example.signalroute.data.entity.Notification
import com.example.signalroute.data.entity.Utilisateur
import com.example.signalroute.data.entity.Vote

@Suppress("SpellCheckingInspection")
@Database(
    entities = [Utilisateur::class, Categorie::class, Incident::class, Notification::class, Vote::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun utilisateurDao(): UtilisateurDao
    abstract fun categorieDao(): CategorieDao
    abstract fun incidentDao(): IncidentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun voteDao(): VoteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "signal_route_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
