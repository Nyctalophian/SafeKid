package com.example.safekid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.safekid.data.local.entity.ActivityEntity
import com.example.safekid.data.local.entity.BlockedDomainEntity
import com.example.safekid.data.local.entity.ChildDeviceEntity
import com.example.safekid.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDeviceDao {
    @Query("SELECT * FROM child_devices ORDER BY id ASC")
    fun observeAll(): Flow<List<ChildDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(devices: List<ChildDeviceEntity>)
}

/**
 * Catatan pencarian: parameter `:escapedQuery` harus sudah di-escape (%, _, \) oleh pemanggil
 * (lihat RoomSafeKidRepositoryImpl.escapeLike). LIKE di SQLite tidak membedakan huruf besar/kecil
 * untuk karakter ASCII.
 */
@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities ORDER BY createdAt DESC")
    suspend fun getAll(): List<ActivityEntity>

    @Query("SELECT * FROM activities WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ActivityEntity?

    @Query(
        """
        SELECT * FROM activities
        WHERE domainName LIKE '%' || :escapedQuery || '%' ESCAPE '\'
           OR category LIKE '%' || :escapedQuery || '%' ESCAPE '\'
        ORDER BY createdAt DESC
        """
    )
    suspend fun search(escapedQuery: String): List<ActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: ActivityEntity)

    /** Toggle atomik langsung di SQL (tidak mengubah urutan data). */
    @Query("UPDATE activities SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)
}

@Dao
interface BlockedDomainDao {
    @Query("SELECT * FROM blocked_domains ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BlockedDomainEntity>>

    @Query("SELECT * FROM blocked_domains ORDER BY createdAt DESC")
    suspend fun getAll(): List<BlockedDomainEntity>

    @Query(
        """
        SELECT * FROM blocked_domains
        WHERE domainName LIKE '%' || :escapedQuery || '%' ESCAPE '\'
           OR categoryReason LIKE '%' || :escapedQuery || '%' ESCAPE '\'
        ORDER BY createdAt DESC
        """
    )
    suspend fun search(escapedQuery: String): List<BlockedDomainEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BlockedDomainEntity)

    @Query("DELETE FROM blocked_domains WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllAsRead()
}
