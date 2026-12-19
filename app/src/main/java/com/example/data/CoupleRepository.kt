package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.Flow

class CoupleRepository(
    private val context: Context,
    private val database: CoupleDatabase
) {
    val profile: Flow<CoupleProfile?> = database.coupleProfileDao().observeProfile()
    val memories: Flow<List<MemoryEntity>> = database.memoryDao().observeMemories()
    val loveNotes: Flow<List<LoveNoteEntity>> = database.loveNoteDao().observeLoveNotes()
    val milestones: Flow<List<MilestoneEntity>> = database.milestoneDao().observeMilestones()
    val wishes: Flow<List<WishEntity>> = database.wishDao().observeWishes()

    suspend fun ensureSeeded() {
        database.ensureSeeded()
    }

    fun observeMemory(memoryId: Long): Flow<MemoryEntity?> =
        database.memoryDao().observeMemoryById(memoryId)

    fun observeNotesForMemory(memoryId: Long): Flow<List<MemoryNoteEntity>> =
        database.memoryNoteDao().observeNotesForMemory(memoryId)

    suspend fun saveProfile(profile: CoupleProfile) {
        database.coupleProfileDao().upsertProfile(profile)
    }

    suspend fun persistPickedPhoto(uri: Uri): Result<String> =
        PhotoStorage.copyPickedPhotoToInternalStorage(context, uri)

    suspend fun saveMemory(memory: MemoryEntity): Long {
        return if (memory.id == 0L) {
            database.memoryDao().insert(memory)
        } else {
            val existing = database.memoryDao().getMemoryById(memory.id)
            if (existing != null && existing.photoRef != memory.photoRef) {
                PhotoStorage.deletePhotoFileIfLocal(existing.photoRef)
            }
            database.memoryDao().update(memory)
            memory.id
        }
    }

    suspend fun toggleMemoryFavorite(id: Long, favorite: Boolean) {
        database.memoryDao().setFavorite(id, favorite)
    }

    suspend fun deleteMemory(id: Long) {
        val existing = database.memoryDao().getMemoryById(id)
        database.memoryDao().deleteById(id)
        PhotoStorage.deletePhotoFileIfLocal(existing?.photoRef)
    }

    suspend fun addMemoryNote(memoryId: Long, authorSlot: Int, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        database.memoryNoteDao().insert(
            MemoryNoteEntity(memoryId = memoryId, authorSlot = authorSlot, text = clean)
        )
    }

    suspend fun deleteMemoryNote(noteId: Long) {
        database.memoryNoteDao().deleteById(noteId)
    }

    suspend fun saveLoveNote(note: LoveNoteEntity) {
        if (note.id == 0L) {
            database.loveNoteDao().insert(note)
        } else {
            database.loveNoteDao().update(note)
        }
    }

    suspend fun toggleLoveNotePinned(id: Long, pinned: Boolean) {
        database.loveNoteDao().setPinned(id, pinned)
    }

    suspend fun likeLoveNote(id: Long) {
        database.loveNoteDao().incrementLikes(id)
    }

    suspend fun deleteLoveNote(id: Long) {
        database.loveNoteDao().deleteById(id)
    }

    suspend fun saveMilestone(milestone: MilestoneEntity) {
        if (milestone.id == 0L) {
            database.milestoneDao().insert(milestone)
        } else {
            database.milestoneDao().update(milestone)
        }
    }

    suspend fun deleteMilestone(id: Long) {
        database.milestoneDao().deleteById(id)
    }

    suspend fun addWish(title: String, category: WishCategory, authorSlot: Int) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        database.wishDao().insert(
            WishEntity(title = clean, category = category.name, addedBySlot = authorSlot)
        )
    }

    suspend fun toggleWishCompleted(id: Long, completed: Boolean) {
        database.wishDao().setCompleted(id, completed)
    }

    suspend fun deleteWish(id: Long) {
        database.wishDao().deleteById(id)
    }
}
