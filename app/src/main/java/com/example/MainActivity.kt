package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PromptHistoryRepository
import com.example.data.local.UserPreferencesRepository
import com.example.data.media.MediaProcessor
import com.example.ui.StudioViewModel
import com.example.ui.UploadTab
import com.example.ui.components.YasirBrandLogoMark
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.EnglishStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.UrduStrings
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PromptsScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DeepOnyx
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.YasirEditorTheme
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_UPLOAD = "upload"
const val ROUTE_ANALYSIS = "analysis"
const val ROUTE_PROMPTS = "prompts"
const val ROUTE_HISTORY = "history"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(DeepOnyx.toArgb())
        )

        val appContext = applicationContext
        val database = AppDatabase.getInstance(appContext)
        val viewModelFactory = StudioViewModel.Factory(
            mediaProcessor = MediaProcessor(appContext),
            aiRepository = PlaceholderAiRepository(),
            historyRepository = PromptHistoryRepository(database.promptHistoryDao()),
            preferencesRepository = UserPreferencesRepository(appContext)
        )

        setContent {
            val studioViewModel: StudioViewModel = viewModel(factory = viewModelFactory)
            YasirEditorApp(viewModel = studioViewModel)
        }
    }
}

@Composable
fun YasirEditorApp(viewModel: StudioViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val videoState by viewModel.videoState.collectAsStateWithLifecycle()
    val photoState by viewModel.photoState.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val promptEditor by viewModel.promptEditor.collectAsStateWithLifecycle()
    val historyItems by viewModel.promptHistory.collectAsStateWithLifecycle()
    val selectedUploadTab by viewModel.selectedUploadTab.collectAsStateWithLifecycle()
    val historySearchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()

    val isUrdu = language == AppLanguage.URDU
    val strings = if (isUrdu) UrduStrings else EnglishStrings
    val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showToastMessage: (String) -> Unit = { msg ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Yasir Editor Prompt", text))
        showToastMessage(strings.copiedToast)
    }

    val shareText: (String) -> Unit = { text ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
        context.startActivity(chooser)
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navItems = listOf(
        NavDestinationItem(ROUTE_HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavDestinationItem(ROUTE_UPLOAD, strings.navUpload, Icons.Filled.UploadFile, Icons.Outlined.UploadFile, "nav_upload"),
        NavDestinationItem(ROUTE_ANALYSIS, strings.navAnalysis, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_analysis"),
        NavDestinationItem(ROUTE_PROMPTS, strings.navPrompts, Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_prompts"),
        NavDestinationItem(ROUTE_HISTORY, strings.navHistory, Icons.Filled.History, Icons.Outlined.History, "nav_history")
    )

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        YasirEditorTheme(isUrdu = isUrdu) {
            val density = LocalDensity.current
            var isWideScreen by remember { mutableStateOf(false) }

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size ->
                        val widthDp = with(density) { size.width.toDp() }
                        val wide = widthDp >= 600.dp
                        if (isWideScreen != wide) {
                            isWideScreen = wide
                        }
                    },
                color = ObsidianBlack
            ) {
                Scaffold(
                    containerColor = ObsidianBlack,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar(
                                containerColor = DeepOnyx,
                                contentColor = ChampagneGold,
                                windowInsets = NavigationBarDefaults.windowInsets
                            ) {
                                navItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ChampagneGold,
                                            selectedTextColor = ChampagneGold,
                                            indicatorColor = GoldContainerDark,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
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
                        if (isWideScreen) {
                            NavigationRail(
                                containerColor = DeepOnyx,
                                contentColor = ChampagneGold,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                                    .width(96.dp),
                                header = {
                                    Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
                                        YasirBrandLogoMark(compact = true)
                                    }
                                }
                            ) {
                                Spacer(modifier = Modifier.weight(0.1f))
                                navItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ChampagneGold,
                                            selectedTextColor = ChampagneGold,
                                            indicatorColor = GoldContainerDark,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME,
                                enterTransition = { EnterTransition.None },
                                exitTransition = { ExitTransition.None },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                    composable(ROUTE_HOME) {
                                        HomeScreen(
                                            currentLanguage = language,
                                            recentPrompts = historyItems,
                                            isWideScreen = isWideScreen,
                                            onSelectLanguage = viewModel::toggleLanguage,
                                            onNavigateToUploadVideo = {
                                                viewModel.selectUploadTab(UploadTab.VIDEO)
                                                navigateToTab(ROUTE_UPLOAD)
                                            },
                                            onNavigateToUploadPhoto = {
                                                viewModel.selectUploadTab(UploadTab.PHOTO)
                                                navigateToTab(ROUTE_UPLOAD)
                                            },
                                            onNavigateToHistory = { navigateToTab(ROUTE_HISTORY) },
                                            onOpenHistoryPrompt = { entity ->
                                                viewModel.loadHistoryItemIntoEditor(entity)
                                                navigateToTab(ROUTE_PROMPTS)
                                            }
                                        )
                                    }

                                    composable(ROUTE_UPLOAD) {
                                        UploadScreen(
                                            selectedTab = selectedUploadTab,
                                            videoState = videoState,
                                            photoState = photoState,
                                            onSelectTab = viewModel::selectUploadTab,
                                            onVideoPicked = viewModel::onVideoSelected,
                                            onPhotoPicked = viewModel::onPhotoSelected,
                                            onClearVideo = viewModel::clearVideo,
                                            onClearPhoto = viewModel::clearPhoto,
                                            onPurgeAllMedia = {
                                                viewModel.purgeAllLoadedMedia()
                                                showToastMessage(strings.mediaPurgedMessage)
                                            },
                                            onProceedToAnalysis = {
                                                navigateToTab(ROUTE_ANALYSIS)
                                            }
                                        )
                                    }

                                    composable(ROUTE_ANALYSIS) {
                                        AnalysisScreen(
                                            videoState = videoState,
                                            photoState = photoState,
                                            analysisState = analysisState,
                                            onRunAnalysis = viewModel::runAiAnalysis,
                                            onNavigateToUpload = { navigateToTab(ROUTE_UPLOAD) },
                                            onNavigateToPrompts = { navigateToTab(ROUTE_PROMPTS) }
                                        )
                                    }

                                    composable(ROUTE_PROMPTS) {
                                        PromptsScreen(
                                            editorState = promptEditor,
                                            onSelectTab = viewModel::selectPromptTab,
                                            onTitleChanged = viewModel::updatePromptTitle,
                                            onPromptTextChanged = viewModel::updateActivePromptText,
                                            onResetPrompt = viewModel::resetActivePromptText,
                                            onCopyPrompt = copyToClipboard,
                                            onConfirmSavePrompt = {
                                                viewModel.saveCurrentPromptToHistory {
                                                    showToastMessage(strings.savedToast)
                                                }
                                            },
                                            onConfirmSharePrompt = shareText,
                                            onNavigateToUpload = { navigateToTab(ROUTE_UPLOAD) }
                                        )
                                    }

                                    composable(ROUTE_HISTORY) {
                                        HistoryScreen(
                                            historyItems = historyItems,
                                            searchQuery = historySearchQuery,
                                            onSearchQueryChange = viewModel::updateHistorySearchQuery,
                                            onLoadPrompt = { entity ->
                                                viewModel.loadHistoryItemIntoEditor(entity)
                                                navigateToTab(ROUTE_PROMPTS)
                                            },
                                            onCopyPrompt = copyToClipboard,
                                            onConfirmSharePrompt = shareText,
                                            onDeletePrompt = { id ->
                                                viewModel.deleteHistoryItem(id) {
                                                    showToastMessage(strings.deletedToast)
                                                }
                                            }
                                        )
                                    }
                            }
                        }
                    }
                }
            }
        }
    }
}
