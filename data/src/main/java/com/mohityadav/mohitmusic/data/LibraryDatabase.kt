package com.mohityadav.mohitmusic.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_tracks")
data class SavedTrackEntity(@PrimaryKey val id: String, val title: String, val artist: String, val uri: String, val addedAt: Long = System.currentTimeMillis())

@Dao interface SavedTrackDao {
    @Query("SELECT * FROM saved_tracks ORDER BY addedAt DESC") fun observeAll(): Flow<List<SavedTrackEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(track: SavedTrackEntity)
    @Query("DELETE FROM saved_tracks WHERE id = :id") suspend fun remove(id: String)
    @Query("DELETE FROM saved_tracks") suspend fun clear()
}

@Database(entities = [SavedTrackEntity::class], version = 1, exportSchema = true)
abstract class LibraryDatabase : RoomDatabase() { abstract fun savedTrackDao(): SavedTrackDao }
