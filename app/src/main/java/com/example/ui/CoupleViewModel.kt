package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoupleProfile
import com.example.data.CoupleRepository
import com.example.data.LoveNoteEntity
import com.example.data.MemoryCategory
import com.example.data.MemoryEntity
import com.example.data.MemoryNoteEntity
import com.example.data.MilestoneEntity
import com.example.data.WishCategory
import com.example.data.WishEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    MOMENTS, GALLERY, NOTEBOOK, COUPLE
}

enum class MemoryFilter {
    ALL, FAVORITES, TRIP, DAILY, OUTING, CELEBRATION
}

enum class NotebookTab {
    NOTES, MILESTONES, WISHES
}

data class CoupleUiState(
    val isReady: Boolean = false,
    val profile: CoupleProfile = CoupleProfile(),
    val memories: List<MemoryEntity> = emptyList(),
    val loveNotes: List<LoveNoteEntity> = emptyList(),
    val milestones: List<MilestoneEntity> = emptyList(),
    val wishes: List<WishEntity> = emptyList(),
    val selectedFilter: MemoryFilter = MemoryFilter.ALL,
    val galleryFavoritesOnly: Boolean = false,
    val selectedNotebookTab: NotebookTab = NotebookTab.NOTES,
    val activePartnerSlot: Int = 1
) {
    val filteredMemories: List<MemoryEntity>
        get() = when (selectedFilter) {
            MemoryFilter.ALL -> memories
            MemoryFilter.FAVORITES -> memories.filter { it.favorite }
            MemoryFilter.TRIP -> memories.filter { it.category == MemoryCategory.TRIP.name }
            MemoryFilter.DAILY -> memories.filter { it.category == MemoryCategory.DAILY.name }
            MemoryFilter.OUTING -> memories.filter { it.category == MemoryCategory.OUTING.name }
            MemoryFilter.CELEBRATION -> memories.filter { it.category == MemoryCategory.CELEBRATION.name }
        }

    val photoMemories: List<MemoryEntity>
        get() = memories.filter { !it.photoRef.isNullOrBlank() }

    val filteredGalleryMemories: List<MemoryEntity>
        get() = if (galleryFavoritesOnly) photoMemories.filter { it.favorite } else photoMemories

    val completedWishesCount: Int
        get() = wishes.count { it.completed }

    fun partnerName(slot: Int): String =
        if (slot == 2) profile.partnerTwoName else profile.partnerOneName
}

private data class LocalUiPrefs(
    val filter: MemoryFilter = MemoryFilter.ALL,
    val galleryFavoritesOnly: Boolean = false,
    val notebookTab: NotebookTab = NotebookTab.NOTES,
    val activePartnerSlot: Int = 1
)

class CoupleViewModel(
    private val repository: CoupleRepository
) : ViewModel() {

    private val localPrefs = MutableStateFlow(LocalUiPrefs())
    private val isSeeded = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    val uiState: StateFlow<CoupleUiState> = combine(
        combine(
            repository.profile,
            repository.memories,
            repository.loveNotes,
            repository.milestones,
            repository.wishes
        ) { profile, memories, loveNotes, milestones, wishes ->
            CoupleDataBundle(
                profile = profile ?: CoupleProfile(),
                memories = memories,
                loveNotes = loveNotes,
                milestones = milestones,
                wishes = wishes
            )
        },
        localPrefs,
        isSeeded
    ) { bundle, prefs, ready ->
        CoupleUiState(
            isReady = ready,
            profile = bundle.profile,
            memories = bundle.memories,
            loveNotes = bundle.loveNotes,
            milestones = bundle.milestones,
            wishes = bundle.wishes,
            selectedFilter = prefs.filter,
            galleryFavoritesOnly = prefs.galleryFavoritesOnly,
            selectedNotebookTab = prefs.notebookTab,
            activePartnerSlot = prefs.activePartnerSlot
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CoupleUiState()
    )

    fun observeMemory(memoryId: Long): Flow<MemoryEntity?> =
        repository.observeMemory(memoryId)

    fun observeMemoryNotes(memoryId: Long): Flow<List<MemoryNoteEntity>> =
        repository.observeNotesForMemory(memoryId)

    fun selectMemoryFilter(filter: MemoryFilter) {
        localPrefs.value = localPrefs.value.copy(filter = filter)
    }

    fun setGalleryFavoritesOnly(favoritesOnly: Boolean) {
        localPrefs.value = localPrefs.value.copy(galleryFavoritesOnly = favoritesOnly)
    }

    fun selectNotebookTab(tab: NotebookTab) {
        localPrefs.value = localPrefs.value.copy(notebookTab = tab)
    }

    fun setActivePartnerSlot(slot: Int) {
        localPrefs.value = localPrefs.value.copy(activePartnerSlot = if (slot == 2) 2 else 1)
    }

    suspend fun persistPickedPhoto(uri: Uri): Result<String> =
        repository.persistPickedPhoto(uri)

    fun saveMemory(memory: MemoryEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.saveMemory(memory)
            _events.tryEmit("Enregistré avec soin")
            onSaved(savedId)
        }
    }

    fun toggleMemoryFavorite(id: Long, currentFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleMemoryFavorite(id, !currentFavorite)
        }
    }

    fun deleteMemory(id: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteMemory(id)
            _events.tryEmit("Supprimé")
            onDeleted()
        }
    }

    fun addMemoryNote(memoryId: Long, authorSlot: Int, text: String) {
        viewModelScope.launch {
            repository.addMemoryNote(memoryId, authorSlot, text)
        }
    }

    fun deleteMemoryNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteMemoryNote(noteId)
        }
    }

    fun saveLoveNote(note: LoveNoteEntity) {
        viewModelScope.launch {
            repository.saveLoveNote(note)
            _events.tryEmit("Enregistré avec soin")
        }
    }

    fun toggleLoveNotePinned(id: Long, currentPinned: Boolean) {
        viewModelScope.launch {
            repository.toggleLoveNotePinned(id, !currentPinned)
        }
    }

    fun likeLoveNote(id: Long) {
        viewModelScope.launch {
            repository.likeLoveNote(id)
        }
    }

    fun deleteLoveNote(id: Long) {
        viewModelScope.launch {
            repository.deleteLoveNote(id)
            _events.tryEmit("Supprimé")
        }
    }

    fun saveMilestone(milestone: MilestoneEntity) {
        viewModelScope.launch {
            repository.saveMilestone(milestone)
            _events.tryEmit("Enregistré avec soin")
        }
    }

    fun deleteMilestone(id: Long) {
        viewModelScope.launch {
            repository.deleteMilestone(id)
            _events.tryEmit("Supprimé")
        }
    }

    fun addWish(title: String, category: WishCategory, authorSlot: Int) {
        viewModelScope.launch {
            repository.addWish(title, category, authorSlot)
            _events.tryEmit("Enregistré avec soin")
        }
    }

    fun toggleWishCompleted(id: Long, currentCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleWishCompleted(id, !currentCompleted)
        }
    }

    fun deleteWish(id: Long) {
        viewModelScope.launch {
            repository.deleteWish(id)
            _events.tryEmit("Supprimé")
        }
    }

    fun saveCoupleProfile(profile: CoupleProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            _events.tryEmit("Enregistré avec soin")
        }
    }

    private data class CoupleDataBundle(
        val profile: CoupleProfile,
        val memories: List<MemoryEntity>,
        val loveNotes: List<LoveNoteEntity>,
        val milestones: List<MilestoneEntity>,
        val wishes: List<WishEntity>
    )
}
