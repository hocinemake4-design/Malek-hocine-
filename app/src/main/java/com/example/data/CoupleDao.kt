package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CoupleProfileDao {
    @Query("SELECT * FROM couple_profile WHERE id = 1")
    fun observeProfile(): Flow<CoupleProfile?>

    @Query("SELECT COUNT(*) FROM couple_profile")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: CoupleProfile)
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY dateMillis DESC, createdAt DESC")
    fun observeMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE id = :id")
    fun observeMemoryById(id: Long): Flow<MemoryEntity?>

    @Query("SELECT * FROM memories WHERE id = :id")
    suspend fun getMemoryById(id: Long): MemoryEntity?

    @Query("SELECT COUNT(*) FROM memories")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memory: MemoryEntity): Long

    @Update
    suspend fun update(memory: MemoryEntity)

    @Query("UPDATE memories SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MemoryNoteDao {
    @Query("SELECT * FROM memory_notes WHERE memoryId = :memoryId ORDER BY createdAt ASC")
    fun observeNotesForMemory(memoryId: Long): Flow<List<MemoryNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: MemoryNoteEntity): Long

    @Query("DELETE FROM memory_notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface LoveNoteDao {
    @Query("SELECT * FROM love_notes ORDER BY pinned DESC, createdAt DESC")
    fun observeLoveNotes(): Flow<List<LoveNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: LoveNoteEntity): Long

    @Update
    suspend fun update(note: LoveNoteEntity)

    @Query("UPDATE love_notes SET pinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Query("UPDATE love_notes SET likesCount = likesCount + 1 WHERE id = :id")
    suspend fun incrementLikes(id: Long)

    @Query("DELETE FROM love_notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones ORDER BY dateMillis ASC")
    fun observeMilestones(): Flow<List<MilestoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(milestone: MilestoneEntity): Long

    @Update
    suspend fun update(milestone: MilestoneEntity)

    @Query("DELETE FROM milestones WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WishDao {
    @Query("SELECT * FROM wishes ORDER BY completed ASC, createdAt DESC")
    fun observeWishes(): Flow<List<WishEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wish: WishEntity): Long

    @Query("UPDATE wishes SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM wishes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
