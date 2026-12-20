package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CommentUi
import com.example.data.CuratedAnthology
import com.example.data.FirestoreUserProfile
import com.example.data.FirestoreWritingPiece
import com.example.data.Genre
import com.example.data.LanguageFilter
import com.example.data.PaperMode
import com.example.data.PromptItem
import com.example.data.WriteLanguage
import com.example.data.WriterArenaCloudRepository
import com.example.data.WriterProfileUi
import com.example.data.WritingPieceUi
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ArenaTab(val label: String) {
    ARENA("Arena"),
    PROMPTS("Prompts"),
    LIBRARY("Library"),
    PROFILE("Profile")
}

sealed class OverlayDestination {
    data class Reader(val pieceId: String) : OverlayDestination()
    data class Composer(
        val editingPieceId: String? = null,
        val initialPromptId: String? = null,
        val initialLanguage: WriteLanguage? = null,
        val initialGenre: Genre? = null
    ) : OverlayDestination()
}

data class ArenaFilterState(
    val languageFilter: LanguageFilter = LanguageFilter.ALL,
    val selectedGenre: Genre? = null,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false
)

data class WriterStats(
    val publishedCount: Int = 0,
    val totalApplause: Int = 0,
    val totalWords: Int = 0,
    val draftsCount: Int = 0,
    val savedCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class WriterArenaViewModel(
    private val repository: WriterArenaCloudRepository,
    val currentUserId: String,
    private val userDisplayNameHint: String
) : ViewModel() {

    private val _currentTab = MutableStateFlow(ArenaTab.ARENA)
    val currentTab: StateFlow<ArenaTab> = _currentTab.asStateFlow()

    private val _overlayStack = MutableStateFlow<List<OverlayDestination>>(emptyList())
    val overlayStack: StateFlow<List<OverlayDestination>> = _overlayStack.asStateFlow()

    private val _filterState = MutableStateFlow(ArenaFilterState())
    val filterState: StateFlow<ArenaFilterState> = _filterState.asStateFlow()

    private val _promptsLanguageFilter = MutableStateFlow(LanguageFilter.ALL)
    val promptsLanguageFilter: StateFlow<LanguageFilter> = _promptsLanguageFilter.asStateFlow()

    private val _libraryTabIndex = MutableStateFlow(0)
    val libraryTabIndex: StateFlow<Int> = _libraryTabIndex.asStateFlow()

    private val _readerPaperMode = MutableStateFlow(PaperMode.PARCHMENT)
    val readerPaperMode: StateFlow<PaperMode> = _readerPaperMode.asStateFlow()

    private val _readerFontScale = MutableStateFlow(1.0f)
    val readerFontScale: StateFlow<Float> = _readerFontScale.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _activeReaderPieceId = MutableStateFlow<String?>(null)

    val prompts: StateFlow<List<PromptItem>> = MutableStateFlow(CuratedAnthology.prompts).asStateFlow()

    val filteredPrompts: StateFlow<List<PromptItem>> = combine(
        prompts,
        _promptsLanguageFilter
    ) { list, filter ->
        when (filter) {
            LanguageFilter.ALL -> list
            LanguageFilter.ENGLISH -> list.filter { it.language == WriteLanguage.ENGLISH }
            LanguageFilter.URDU -> list.filter { it.language == WriteLanguage.URDU }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CuratedAnthology.prompts)

    private val bookmarkIds: StateFlow<Set<String>> = repository.observeBookmarkIds(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error, "bookmarks")
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    private val applauseIds: StateFlow<Set<String>> = repository.observeApplauseIds(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error, "applauses")
            emit(emptySet())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    private val cloudPublicWritings: StateFlow<List<FirestoreWritingPiece>> = repository.observePublicWritings()
        .catch { error ->
            unwrapFirestoreOrRethrow(error, "public writings")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val cloudMyWritings: StateFlow<List<FirestoreWritingPiece>> = repository.observeMyWritings(currentUserId)
        .catch { error ->
            unwrapFirestoreOrRethrow(error, "my writings")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val profile: StateFlow<WriterProfileUi> = repository.observeProfile(currentUserId)
        .map { remote: FirestoreUserProfile? ->
            if (remote != null) {
                WriterProfileUi(
                    userId = remote.userId.ifBlank { currentUserId },
                    displayName = remote.displayName.ifBlank { userDisplayNameHint.ifBlank { "Writer" } },
                    penName = remote.penName,
                    bio = remote.bio,
                    preferredLanguage = remote.preferredLanguage.ifBlank { "BOTH" },
                    specialty = remote.specialty.ifBlank { "Poet & Storyteller" }
                )
            } else {
                WriterProfileUi(
                    userId = currentUserId,
                    displayName = userDisplayNameHint.ifBlank { "Writer" }
                )
            }
        }
        .catch { error ->
            unwrapFirestoreOrRethrow(error, "profile")
            emit(WriterProfileUi(userId = currentUserId, displayName = userDisplayNameHint.ifBlank { "Writer" }))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            WriterProfileUi(userId = currentUserId, displayName = userDisplayNameHint.ifBlank { "Writer" })
        )

    val allPublishedPieces: StateFlow<List<WritingPieceUi>> = combine(
        cloudPublicWritings,
        bookmarkIds,
        applauseIds
    ) { remote, saved, applauded ->
        val cloudUi = remote.map { it.toUi(currentUserId, saved, applauded) }
        val classicsUi = CuratedAnthology.classicPieces.map { classic ->
            val didApplaud = classic.id in applauded
            classic.copy(
                isBookmarked = classic.id in saved,
                isApplauded = didApplaud,
                applauseCount = classic.applauseCount + if (didApplaud) 1 else 0
            )
        }
        cloudUi + classicsUi
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CuratedAnthology.classicPieces)

    val userPublishedPieces: StateFlow<List<WritingPieceUi>> = combine(
        cloudMyWritings,
        bookmarkIds,
        applauseIds
    ) { mine, saved, applauded ->
        mine.filter { !it.draftMode }.map { it.toUi(currentUserId, saved, applauded) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val drafts: StateFlow<List<WritingPieceUi>> = combine(
        cloudMyWritings,
        bookmarkIds,
        applauseIds
    ) { mine, saved, applauded ->
        mine.filter { it.draftMode }.map { it.toUi(currentUserId, saved, applauded) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarkedPieces: StateFlow<List<WritingPieceUi>> = combine(
        allPublishedPieces,
        drafts,
        bookmarkIds
    ) { pub, dr, saved ->
        (pub + dr).distinctBy { it.id }.filter { it.id in saved }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val filteredFeedPieces: StateFlow<List<WritingPieceUi>> = combine(
        allPublishedPieces,
        _filterState
    ) { pieces, filter ->
        val query = filter.searchQuery.trim().lowercase()
        pieces.filter { piece ->
            val matchesLang = when (filter.languageFilter) {
                LanguageFilter.ALL -> true
                LanguageFilter.ENGLISH -> piece.language == WriteLanguage.ENGLISH
                LanguageFilter.URDU -> piece.language == WriteLanguage.URDU
            }
            val matchesGenre = filter.selectedGenre == null || piece.genre == filter.selectedGenre
            val matchesQuery = query.isEmpty() ||
                piece.title.lowercase().contains(query) ||
                piece.body.lowercase().contains(query) ||
                piece.authorName.lowercase().contains(query) ||
                piece.authorPenName.lowercase().contains(query) ||
                piece.moodTag.lowercase().contains(query) ||
                piece.genre.labelEn.lowercase().contains(query) ||
                piece.genre.labelUr.contains(query)
            matchesLang && matchesGenre && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CuratedAnthology.classicPieces)

    val writerStats: StateFlow<WriterStats> = combine(
        userPublishedPieces,
        drafts,
        bookmarkedPieces
    ) { works, userDrafts, saved ->
        WriterStats(
            publishedCount = works.size,
            totalApplause = works.sumOf { it.applauseCount },
            totalWords = works.sumOf {
                it.body.trim().split(Regex("\\s+")).count { token -> token.isNotBlank() }
            },
            draftsCount = userDrafts.size,
            savedCount = saved.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), WriterStats())

    val activeReaderPiece: StateFlow<WritingPieceUi?> = combine(
        _activeReaderPieceId,
        allPublishedPieces,
        drafts
    ) { id, pub, dr ->
        if (id == null) null else (pub + dr).firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeReaderComments: StateFlow<List<CommentUi>> = _activeReaderPieceId
        .flatMapLatest { id ->
            when {
                id == null -> flowOf(emptyList())
                id.startsWith("classic_") -> flowOf(CuratedAnthology.classicComments(id))
                else -> repository.observeComments(id)
                    .map { list ->
                        list.map { c ->
                            CommentUi(
                                id = c.id,
                                authorId = c.authorId,
                                authorName = c.authorName,
                                authorPenName = c.authorPenName,
                                content = c.content,
                                scriptUrdu = c.scriptUrdu,
                                createdAtMillis = c.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            )
                        }
                    }
                    .catch { error ->
                        unwrapFirestoreOrRethrow(error, "comments")
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists(currentUserId, userDisplayNameHint)
                .onFailure { _syncError.value = it.localizedMessage }
        }
    }

    private fun unwrapFirestoreOrRethrow(error: Throwable, label: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: error
        Log.w(TAG, "Cloud sync error ($label)", root)
        _syncError.value = root.localizedMessage
    }

    fun selectTab(tab: ArenaTab) { _currentTab.value = tab }

    fun setLanguageFilter(filter: LanguageFilter) {
        _filterState.value = _filterState.value.copy(languageFilter = filter)
    }

    fun setGenreFilter(genre: Genre?) {
        _filterState.value = _filterState.value.copy(selectedGenre = genre)
    }

    fun toggleSearchActive(active: Boolean) {
        _filterState.value = _filterState.value.copy(
            isSearchActive = active,
            searchQuery = if (active) _filterState.value.searchQuery else ""
        )
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun openPoetryGroupInArena() {
        _filterState.value = ArenaFilterState(selectedGenre = Genre.GHAZAL)
        _currentTab.value = ArenaTab.ARENA
    }

    fun openProseGroupInArena() {
        _filterState.value = ArenaFilterState(selectedGenre = Genre.SHORT_STORY)
        _currentTab.value = ArenaTab.ARENA
    }

    fun setPromptsLanguageFilter(filter: LanguageFilter) {
        _promptsLanguageFilter.value = filter
    }

    fun setLibraryTab(index: Int) {
        _libraryTabIndex.value = index
    }

    fun openReader(pieceId: String) {
        _activeReaderPieceId.value = pieceId
        _overlayStack.value = _overlayStack.value + OverlayDestination.Reader(pieceId)
    }

    fun openComposer(
        editingPieceId: String? = null,
        initialPromptId: String? = null,
        initialLanguage: WriteLanguage? = null,
        initialGenre: Genre? = null
    ) {
        _overlayStack.value = _overlayStack.value + OverlayDestination.Composer(
            editingPieceId = editingPieceId,
            initialPromptId = initialPromptId,
            initialLanguage = initialLanguage,
            initialGenre = initialGenre
        )
    }

    fun popOverlay() {
        val current = _overlayStack.value
        if (current.isNotEmpty()) {
            val updated = current.dropLast(1)
            _overlayStack.value = updated
            val nextReader = updated.lastOrNull { it is OverlayDestination.Reader } as? OverlayDestination.Reader
            _activeReaderPieceId.value = nextReader?.pieceId
        }
    }

    fun cyclePaperMode(mode: PaperMode) { _readerPaperMode.value = mode }

    fun adjustFontScale(delta: Float) {
        _readerFontScale.value = (_readerFontScale.value + delta).coerceIn(0.85f, 1.45f)
    }

    fun toggleBookmark(piece: WritingPieceUi) {
        viewModelScope.launch {
            repository.toggleBookmark(piece.id, piece.isBookmarked)
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Bookmark sync failed") }
        }
    }

    fun toggleApplause(piece: WritingPieceUi) {
        viewModelScope.launch {
            repository.toggleApplause(piece)
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Applause sync failed") }
        }
    }

    fun addComment(piece: WritingPieceUi, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.addComment(piece, content, profile.value)
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Could not post comment") }
        }
    }

    fun savePiece(
        editingId: String?,
        title: String,
        body: String,
        language: WriteLanguage,
        genre: Genre,
        moodTag: String,
        promptId: String?,
        coverImageData: String,
        isDraft: Boolean
    ) {
        viewModelScope.launch {
            repository.saveWriting(
                editingId = editingId,
                title = title,
                body = body,
                language = language,
                genre = genre,
                moodTag = moodTag,
                promptId = promptId,
                coverImageData = coverImageData,
                isDraft = isDraft,
                profile = profile.value
            ).onSuccess { savedId ->
                popOverlay()
                if (isDraft) {
                    _libraryTabIndex.value = 2
                    _currentTab.value = ArenaTab.LIBRARY
                    _snackbarMessage.tryEmit("Draft synced privately to your cloud library")
                } else {
                    _snackbarMessage.tryEmit("Published live to Writer Arena")
                    if (editingId == null) {
                        openReader(savedId)
                    }
                }
            }.onFailure { err ->
                _snackbarMessage.tryEmit(err.localizedMessage ?: "Failed to save writing")
            }
        }
    }

    fun deletePiece(pieceId: String) {
        viewModelScope.launch {
            repository.deleteWriting(pieceId)
                .onSuccess {
                    popOverlay()
                    _snackbarMessage.tryEmit("Writing deleted from cloud")
                }
                .onFailure { err ->
                    _snackbarMessage.tryEmit(err.localizedMessage ?: "Could not delete writing")
                }
        }
    }

    fun updateProfile(
        displayName: String,
        penName: String,
        bio: String,
        preferredLanguage: String,
        specialty: String
    ) {
        viewModelScope.launch {
            repository.updateProfile(displayName, penName, bio, preferredLanguage, specialty)
                .onSuccess { _snackbarMessage.tryEmit("Profile synced") }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Profile update failed") }
        }
    }

    fun getPieceSnapshot(pieceId: String?): WritingPieceUi? {
        if (pieceId == null) return null
        return (allPublishedPieces.value + drafts.value).firstOrNull { it.id == pieceId }
    }

    fun getPromptById(promptId: String?): PromptItem? {
        if (promptId.isNullOrBlank()) return null
        return prompts.value.firstOrNull { it.id == promptId }
    }

    fun showMessage(message: String) {
        _snackbarMessage.tryEmit(message)
    }

    private fun FirestoreWritingPiece.toUi(
        uid: String,
        saved: Set<String>,
        applauded: Set<String>
    ): WritingPieceUi = WritingPieceUi(
        id = id,
        authorId = authorId,
        authorName = authorName,
        authorPenName = authorPenName,
        title = title,
        body = body,
        languageCode = languageCode,
        genreId = genreId,
        moodTag = moodTag,
        promptId = promptId,
        coverImageData = coverImageData,
        isDraft = draftMode,
        isOwnedByCurrentUser = authorId == uid,
        isClassicShowcase = false,
        isBookmarked = id in saved,
        isApplauded = id in applauded,
        applauseCount = applauseCount.toInt(),
        commentsCount = commentsCount.toInt(),
        readTimeMinutes = readTimeMinutes.toInt().coerceAtLeast(1),
        createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        updatedAtMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    )

    companion object {
        private const val TAG = "WriterArenaVM"
    }
}
