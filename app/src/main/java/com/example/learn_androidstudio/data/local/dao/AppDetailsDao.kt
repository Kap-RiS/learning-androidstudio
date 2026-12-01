package com.example.learn_androidstudio.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.learn_androidstudio.data.local.entity.AppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDetailsDao {

    @Query("SELECT * FROM app_details WHERE id = :id")
    fun getAppDetails(id: String): Flow<AppEntity?>

    // Запрос для экрана избранного (реактивный Flow-список)
    @Query("SELECT * FROM app_details WHERE isInWishlist = 1")
    fun getWishlist(): Flow<List<AppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(app: AppEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(apps: List<AppEntity>)

    @Query("UPDATE app_details SET isInWishlist = :isInWishlist WHERE id = :id")
    suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean)
}