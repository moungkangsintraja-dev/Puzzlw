package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOut
import com.example.data.model.DocumentCategory
import com.example.data.model.PageColorMode
import com.example.data.model.SintraverseThemeMode
import com.example.data.repository.AiLiteraryRepository
import com.example.data.repository.LiteraryRepository
import com.example.data.repository.PreferencesDataStore
import com.example.data.repository.WordCompanionRepository
import com.example.ui.components.AccountDialog
import com.example.ui.components.PersonalizationSheet
import com.example.ui.components.SwanEmblem
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ExploreLiteratureScreen
import com.example.ui.screens.ExploreTab
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.StorytellingStudioScreen
import com.example.ui.screens.WordToolTab
import com.example.ui.screens.WordToolsScreen
import com.example.ui.theme.SintraverseTheme
import com.example.ui.viewmodel.SintraverseViewModel
import com.example.ui.viewmodel.ToolsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class SintraverseSection(
    val label: String,
    val icon: ImageVector
) {
    SANCTUARY("Sanctuary", Icons.Default.Home),
    LIBRARY("Library", Icons.Default.FolderCopy),
    WORDS("Word Tools", Icons.Default.MenuBook),
    STORY("Story Studio", Icons.Default.AutoAwesome),
    EXPLORE("Canon", Icons.Default.AutoStories)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val auth = remember { Firebase.auth }
            val currentUser by auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = auth.currentUser)

            val localPrefsStore = remember(context) { PreferencesDataStore(context.applicationContext) }
            val localPrefs by localPrefsStore.localPreferences
                .collectAsStateWithLifecycle(initialValue = com.example.data.model.UserPreferences())

            val user = currentUser
            if (user == null) {
                SintraverseTheme(
                    themeMode = SintraverseThemeMode.fromString(localPrefs.themeMode),
                    pageColorMode = PageColorMode.fromString(localPrefs.pageColorMode)
                ) {
                    AuthScreen(onAuthSuccess = {})
                }
            } else {
                key(user.uid) {
                    AuthenticatedSintraverseShell(
                        currentUserId = user.uid,
                        initialDisplayName = user.displayName ?: "Literary Author",
                        initialEmail = user.email,
                        initialPhotoUrl = user.photoUrl?.toString()
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedSintraverseShell(
    currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?,
    initialPhotoUrl: String?
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainViewModel: SintraverseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val repo = LiteraryRepository(appContext)
                val localPrefs = PreferencesDataStore(appContext)
                SintraverseViewModel(
                    repository = repo,
                    localPrefs = localPrefs,
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialEmail = initialEmail,
                    initialPhotoUrl = initialPhotoUrl
                )
            }
        }
    )

    val toolsViewModel: ToolsViewModel = viewModel(
        key = "tools_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val aiRepo = AiLiteraryRepository()
                val wordRepo = WordCompanionRepository(aiRepo)
                ToolsViewModel(
                    wordRepository = wordRepo,
                    aiRepository = aiRepo
                )
            }
        }
    )

    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val userProfile by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val documentsState by mainViewModel.documentsState.collectAsStateWithLifecycle()
    val notebooksState by mainViewModel.notebooksState.collectAsStateWithLifecycle()
    val storyElementsState by mainViewModel.storyElementsState.collectAsStateWithLifecycle()
    val editorState by mainViewModel.editorState.collectAsStateWithLifecycle()
    val snackbarMessage by mainViewModel.snackbarMessage.collectAsStateWithLifecycle()

    val displayName = userProfile?.displayName ?: initialDisplayName

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        mainViewModel.clearSnackbar()
    }

    var activeSection by rememberSaveable { mutableStateOf(SintraverseSection.SANCTUARY) }
    var inEditor by rememberSaveable { mutableStateOf(false) }
    var wordToolInitialTab by rememberSaveable { mutableStateOf(WordToolTab.DICTIONARY) }
    var exploreInitialTab by rememberSaveable { mutableStateOf(ExploreTab.INSPIRATION) }
    var showPersonalizationSheet by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val activeTheme = SintraverseThemeMode.fromString(preferences.themeMode)
    val activePageColor = PageColorMode.fromString(preferences.pageColorMode)

    SintraverseTheme(
        themeMode = activeTheme,
        pageColorMode = activePageColor
    ) {
        if (inEditor) {
            BackHandler {
                mainViewModel.saveNow()
                inEditor = false
            }
        } else if (activeSection != SintraverseSection.SANCTUARY) {
            BackHandler {
                activeSection = SintraverseSection.SANCTUARY
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 720.dp && preferences.showSidebarOnWide

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useNavigationRail && !inEditor) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            SintraverseSection.entries.forEach { section ->
                                NavigationBarItem(
                                    selected = activeSection == section,
                                    onClick = { activeSection = section },
                                    icon = { Icon(section.icon, contentDescription = section.label) },
                                    label = { Text(section.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${section.name.lowercase()}")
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
                    if (useNavigationRail && !(inEditor && editorState.isDistractionFree)) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars),
                            header = {
                                Spacer(Modifier.height(8.dp))
                                SwanEmblem(size = 42.dp)
                                Spacer(Modifier.height(6.dp))
                            }
                        ) {
                            SintraverseSection.entries.forEach { section ->
                                NavigationRailItem(
                                    selected = !inEditor && activeSection == section,
                                    onClick = {
                                        inEditor = false
                                        activeSection = section
                                    },
                                    icon = { Icon(section.icon, contentDescription = section.label) },
                                    label = { Text(section.label) },
                                    modifier = Modifier.testTag("rail_${section.name.lowercase()}")
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { showPersonalizationSheet = true }) {
                                Icon(Icons.Default.Palette, contentDescription = "Themes & Typography")
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        if (inEditor) {
                            EditorScreen(
                                viewModel = mainViewModel,
                                toolsViewModel = toolsViewModel,
                                onBack = {
                                    mainViewModel.saveNow()
                                    inEditor = false
                                },
                                onOpenPersonalization = { showPersonalizationSheet = true },
                                onSendToGrammarAssistant = { text ->
                                    toolsViewModel.updateGrammarText(text)
                                    wordToolInitialTab = WordToolTab.GRAMMAR
                                    inEditor = false
                                    activeSection = SintraverseSection.WORDS
                                }
                            )
                        } else {
                            when (activeSection) {
                                SintraverseSection.SANCTUARY -> DashboardScreen(
                                    displayName = displayName,
                                    userProfile = userProfile,
                                    documentsState = documentsState,
                                    onNewDocument = {
                                        mainViewModel.startNewDocument(DocumentCategory.PERSONAL_NOTES)
                                        inEditor = true
                                    },
                                    onNewPoetry = {
                                        mainViewModel.startNewDocument(DocumentCategory.POEMS)
                                        inEditor = true
                                    },
                                    onOpenDocument = { doc ->
                                        mainViewModel.openDocument(doc)
                                        inEditor = true
                                    },
                                    onNavigateLibrary = { activeSection = SintraverseSection.LIBRARY },
                                    onNavigateDictionary = {
                                        wordToolInitialTab = WordToolTab.DICTIONARY
                                        activeSection = SintraverseSection.WORDS
                                    },
                                    onNavigateRhymes = {
                                        wordToolInitialTab = WordToolTab.POETS_CORNER
                                        activeSection = SintraverseSection.WORDS
                                    },
                                    onNavigateGrammar = {
                                        wordToolInitialTab = WordToolTab.GRAMMAR
                                        activeSection = SintraverseSection.WORDS
                                    },
                                    onNavigateStorytelling = { activeSection = SintraverseSection.STORY },
                                    onNavigateInspiration = {
                                        exploreInitialTab = ExploreTab.INSPIRATION
                                        activeSection = SintraverseSection.EXPLORE
                                    },
                                    onNavigateLiterature = {
                                        exploreInitialTab = ExploreTab.CANON
                                        activeSection = SintraverseSection.EXPLORE
                                    },
                                    onOpenPersonalization = { showPersonalizationSheet = true },
                                    onOpenAccount = { showAccountDialog = true }
                                )

                                SintraverseSection.LIBRARY -> LibraryScreen(
                                    documentsState = documentsState,
                                    notebooksState = notebooksState,
                                    onOpenDocument = { doc ->
                                        mainViewModel.openDocument(doc)
                                        inEditor = true
                                    },
                                    onNewDocument = { cat, notebookId ->
                                        mainViewModel.startNewDocument(category = cat, notebookId = notebookId)
                                        inEditor = true
                                    },
                                    onToggleFavourite = mainViewModel::toggleFavourite,
                                    onTogglePinned = mainViewModel::togglePinned,
                                    onMoveToTrash = mainViewModel::moveToTrash,
                                    onRestoreFromTrash = mainViewModel::restoreFromTrash,
                                    onDeletePermanently = mainViewModel::deletePermanently,
                                    onCreateNotebook = mainViewModel::createNotebook,
                                    onDeleteNotebook = mainViewModel::deleteNotebook,
                                    onSendToGrammar = { doc ->
                                        toolsViewModel.updateGrammarText(doc.content)
                                        wordToolInitialTab = WordToolTab.GRAMMAR
                                        activeSection = SintraverseSection.WORDS
                                    }
                                )

                                SintraverseSection.WORDS -> WordToolsScreen(
                                    initialTab = wordToolInitialTab,
                                    toolsViewModel = toolsViewModel,
                                    documentsState = documentsState,
                                    onInsertOrOpenInEditor = { title, content ->
                                        mainViewModel.startNewDocument(
                                            category = DocumentCategory.PERSONAL_NOTES,
                                            initialTitle = title,
                                            initialBody = content
                                        )
                                        inEditor = true
                                    },
                                    onShowMessage = mainViewModel::showMessage
                                )

                                SintraverseSection.STORY -> StorytellingStudioScreen(
                                    toolsViewModel = toolsViewModel,
                                    storyElementsState = storyElementsState,
                                    onSaveStoryElement = mainViewModel::saveStoryElementToCloud,
                                    onDeleteStoryElement = mainViewModel::deleteStoryElement,
                                    onSendToEditor = { title, body ->
                                        mainViewModel.startNewDocument(
                                            category = DocumentCategory.NOVELS,
                                            initialTitle = title,
                                            initialBody = body
                                        )
                                        inEditor = true
                                    }
                                )

                                SintraverseSection.EXPLORE -> ExploreLiteratureScreen(
                                    initialTab = exploreInitialTab,
                                    onStartPromptInEditor = { category, title, body ->
                                        mainViewModel.startNewDocument(
                                            category = category,
                                            initialTitle = title,
                                            initialBody = body
                                        )
                                        inEditor = true
                                    },
                                    onLookupWord = { word ->
                                        toolsViewModel.lookupWord(word)
                                        wordToolInitialTab = WordToolTab.DICTIONARY
                                        activeSection = SintraverseSection.WORDS
                                    },
                                    onSaveNoteToLibrary = { category, title, body ->
                                        mainViewModel.saveQuickNote(category, title, body)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showPersonalizationSheet) {
            PersonalizationSheet(
                preferences = preferences,
                dailyWordGoal = userProfile?.dailyWordGoal ?: 500L,
                onDismiss = { showPersonalizationSheet = false },
                onThemeChange = mainViewModel::setThemeMode,
                onFontChange = mainViewModel::setEditorFont,
                onFontSizeChange = mainViewModel::setFontSize,
                onLineSpacingChange = mainViewModel::setLineSpacing,
                onParagraphSpacingChange = mainViewModel::setParagraphSpacing,
                onPageColorChange = mainViewModel::setPageColorMode,
                onTogglePageView = mainViewModel::togglePageView,
                onToggleSidebar = mainViewModel::toggleSidebarOnWide,
                onUpdateDailyGoal = mainViewModel::updateDailyGoal
            )
        }

        if (showAccountDialog) {
            AccountDialog(
                displayName = displayName,
                email = userProfile?.email ?: initialEmail,
                photoUrl = userProfile?.photoUrl ?: initialPhotoUrl,
                onDismiss = { showAccountDialog = false },
                onSaveDisplayName = mainViewModel::updateDisplayName,
                onSignOut = {
                    showAccountDialog = false
                    signOut(credentialManager, scope)
                }
            )
        }
    }
}
