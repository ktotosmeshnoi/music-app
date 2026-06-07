package com.example.myprojectiguess.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtistDao {
    @Query("""
        SELECT * FROM artists 
        WHERE userEmail = :userEmail 
        ORDER BY 
            CASE 
                WHEN name = 'Odetari' THEN 0 
                WHEN name = 'Gone.Fludd' THEN 1 
                ELSE 2 
            END, 
            id ASC
    """)
    fun getArtistsForUser(userEmail: String): Flow<List<ArtistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtist(artist: ArtistEntity)

    @Delete
    suspend fun deleteArtist(artist: ArtistEntity)

    @Update
    suspend fun updateArtist(artist: ArtistEntity)

    @Query("""
        SELECT * FROM artists 
        WHERE userEmail = :userEmail 
        AND (name LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%')
        ORDER BY 
            CASE 
                WHEN name = 'Odetari' THEN 0 
                WHEN name = 'Gone.Fludd' THEN 1 
                ELSE 2 
            END, 
            id ASC
    """)
    fun searchArtists(userEmail: String, query: String): Flow<List<ArtistEntity>>

    @Query("SELECT * FROM artists WHERE userEmail = :userEmail ORDER BY RANDOM() LIMIT 3")
    fun getRandomArtists(userEmail: String): Flow<List<ArtistEntity>>

    @Query("SELECT COUNT(*) FROM artists WHERE userEmail = :userEmail")
    suspend fun getArtistCount(userEmail: String): Int
}
