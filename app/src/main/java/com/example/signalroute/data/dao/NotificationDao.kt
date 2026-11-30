package com.example.signalroute.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.signalroute.data.entity.Notification
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererNotification(notification: Notification)

    @Query("SELECT * FROM notifications ORDER BY dateCreation DESC")
    fun obtenirToutesLesNotifications(): Flow<List<Notification>>

    @Query("UPDATE notifications SET estLue = 1 WHERE id = :notificationId")
    suspend fun marquerCommeLue(notificationId: Long)
}