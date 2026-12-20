package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.WriterArenaCloudRepository
import com.example.ui.ArenaTab
import com.example.ui.OverlayDestination
import com.example.ui.WriterArenaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.ArenaFeedScreen
import com.example.ui.screens.ComposerScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PromptsScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.WriterArenaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    trySend(currentUser)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WriterArenaTheme {
                val authFlow = remember { Firebase.auth.authStateFlow() }
                val currentUser by authFlow.collectAsStateWithLifecycle(
                    initialValue = Firebase.auth.currentUser
                )
                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = { /* AuthStateListener transitions to authenticated app */ })
                } else {
                    key(user.uid) {
                        WriterArenaApp(currentUser = user)
                    }
                }
            }
        }
    }
}

@Composable
fun WriterArenaApp(
    currentUser: FirebaseUser
) {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as Application }
    val repository = remember(app) { WriterArenaCloudRepository(app) }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    val viewModel: WriterArenaViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                WriterArenaViewModel(
                    repository = repository,
                    currentUserId = currentUser.uid,
                    userDisplayNameHint = currentUser.displayName.orEmpty()
                )
            }
        }
    )

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val overlayStack by viewModel.overlayStack.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val filteredPieces by viewModel.filteredFeedPieces.collectAsStateWithLifecycle()
    val allPublished by viewModel.allPublishedPieces.collectAsStateWithLifecycle()
    val prompts by viewModel.prompts.collectAsStateWithLifecycle()
    val filteredPrompts by viewModel.filteredPrompts.collectAsStateWithLifecycle()
    val promptsLangFilter by viewModel.promptsLanguageFilter.collectAsStateWithLifecycle()
    val libraryTabIndex by viewModel.libraryTabIndex.collectAsStateWithLifecycle()
    val bookmarkedPieces by viewModel.bookmarkedPieces.collectAsStateWithLifecycle()
    val userPublished by viewModel.userPublishedPieces.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val stats by viewModel.writerStats.collectAsStateWithLifecycle()
    val activeReaderPiece by viewModel.activeReaderPiece.collectAsStateWithLifecycle()
    val activeReaderComments by viewModel.activeReaderComments.collectAsStateWithLifecycle()
    val readerPaperMode by viewModel.readerPaperMode.collectAsStateWithLifecycle()
    val readerFontScale by viewModel.readerFontScale.collectAsStateWithLifecycle()
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(syncError) {
        val err = syncError
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar("Sync notice: $err")
        }
    }

    val topOverlay = overlayStack.lastOrNull()

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (topOverlay == null) {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openComposer() },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(R.string.action_write),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                            modifier = Modifier.testTag("fab_write")
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail && topOverlay == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            ArenaTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail && topOverlay == null) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            ArenaTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tabLabel(tab)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            ArenaTab.ARENA -> ArenaFeedScreen(
                                pieces = filteredPieces,
                                featuredPrompt = prompts.firstOrNull { it.featured } ?: prompts.firstOrNull(),
                                filterState = filterState,
                                onLanguageFilterChange = viewModel::setLanguageFilter,
                                onGenreFilterChange = viewModel::setGenreFilter,
                                onSearchToggle = viewModel::toggleSearchActive,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onPieceClick = { pieceId -> viewModel.openReader(pieceId) },
                                onBookmarkClick = viewModel::toggleBookmark,
                                onApplaudClick = viewModel::toggleApplause,
                                onWriteForPrompt = { prompt ->
                                    viewModel.openComposer(
                                        initialPromptId = prompt.id,
                                        initialLanguage = prompt.language,
                                        initialGenre = prompt.genre
                                    )
                                },
                                onStartWriting = { viewModel.openComposer() }
                            )

                            ArenaTab.PROMPTS -> PromptsScreen(
                                prompts = filteredPrompts,
                                allPublishedPieces = allPublished,
                                languageFilter = promptsLangFilter,
                                onLanguageFilterChange = viewModel::setPromptsLanguageFilter,
                                onJoinPrompt = { prompt ->
                                    viewModel.openComposer(
                                        initialPromptId = prompt.id,
                                        initialLanguage = prompt.language,
                                        initialGenre = prompt.genre
                                    )
                                },
                                onOpenPiece = { pieceId -> viewModel.openReader(pieceId) }
                            )

                            ArenaTab.LIBRARY -> LibraryScreen(
                                selectedTabIndex = libraryTabIndex,
                                savedPieces = bookmarkedPieces,
                                myWorks = userPublished,
                                drafts = drafts,
                                onTabSelect = viewModel::setLibraryTab,
                                onPieceClick = { piece ->
                                    if (piece.isDraft) {
                                        viewModel.openComposer(editingPieceId = piece.id)
                                    } else {
                                        viewModel.openReader(piece.id)
                                    }
                                },
                                onBookmarkClick = viewModel::toggleBookmark,
                                onApplaudClick = viewModel::toggleApplause,
                                onStartWriting = { viewModel.openComposer() }
                            )

                            ArenaTab.PROFILE -> ProfileScreen(
                                profile = profile,
                                userEmail = currentUser.email,
                                stats = stats,
                                myPublishedWorks = userPublished,
                                onUpdateProfile = viewModel::updateProfile,
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                },
                                onExplorePoetry = viewModel::openPoetryGroupInArena,
                                onExploreProse = viewModel::openProseGroupInArena,
                                onPieceClick = { pieceId -> viewModel.openReader(pieceId) },
                                onBookmarkClick = viewModel::toggleBookmark,
                                onApplaudClick = viewModel::toggleApplause
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Overlay Stack for Reader & Bilingual Composer
        AnimatedContent(
            targetState = topOverlay,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally { it / 3 } + fadeIn()) togetherWith fadeOut()
                } else {
                    fadeIn() togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
                }
            },
            label = "overlayTransition"
        ) { destination ->
            when (destination) {
                is OverlayDestination.Reader -> ReaderScreen(
                    piece = activeReaderPiece,
                    prompt = viewModel.getPromptById(activeReaderPiece?.promptId),
                    comments = activeReaderComments,
                    paperMode = readerPaperMode,
                    fontScale = readerFontScale,
                    onBack = viewModel::popOverlay,
                    onPaperModeChange = viewModel::cyclePaperMode,
                    onFontScaleChange = viewModel::adjustFontScale,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onToggleApplause = viewModel::toggleApplause,
                    onEdit = { piece -> viewModel.openComposer(editingPieceId = piece.id) },
                    onDelete = viewModel::deletePiece,
                    onAddComment = viewModel::addComment
                )

                is OverlayDestination.Composer -> ComposerScreen(
                    existingPiece = viewModel.getPieceSnapshot(destination.editingPieceId),
                    attachedPrompt = viewModel.getPromptById(destination.initialPromptId),
                    initialLanguage = destination.initialLanguage,
                    initialGenre = destination.initialGenre,
                    onClose = viewModel::popOverlay,
                    onSave = viewModel::savePiece
                )

                null -> Unit
            }
        }
    }
}

@Composable
private fun tabLabel(tab: ArenaTab): String = when (tab) {
    ArenaTab.ARENA -> stringResource(R.string.nav_arena)
    ArenaTab.PROMPTS -> stringResource(R.string.nav_prompts)
    ArenaTab.LIBRARY -> stringResource(R.string.nav_library)
    ArenaTab.PROFILE -> stringResource(R.string.nav_profile)
}

private fun tabIcon(tab: ArenaTab, selected: Boolean) = when (tab) {
    ArenaTab.ARENA -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    ArenaTab.PROMPTS -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    ArenaTab.LIBRARY -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
    ArenaTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
