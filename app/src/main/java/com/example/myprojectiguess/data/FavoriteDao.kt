package com.example.myprojectiguess.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites WHERE userEmail = :userEmail")
    fun getFavoritesForUser(userEmail: String): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)
    
    @Query("DELETE FROM favorites WHERE userEmail = :userEmail AND trackName = :trackName AND artistName = :artistName")
    suspend fun removeFavorite(userEmail: String, trackName: String, artistName: String)
}
