package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.OfflineBadge
import com.example.ui.screens.BoardSimulatorScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.ChaptersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamModeScreen
import com.example.ui.screens.FormulaVaultScreen
import com.example.ui.screens.MathSolverScreen
import com.example.ui.screens.MistakeNotebookScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.PyqArenaScreen
import com.example.ui.screens.SettingsBackupScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.MwrAccent
import com.example.ui.theme.MwrBackground
import com.example.ui.theme.MwrBorder
import com.example.ui.theme.MwrPrimary
import com.example.ui.theme.MwrPrimaryContainer
import com.example.ui.theme.MwrSurface
import com.example.ui.theme.MwrTextPrimary
import com.example.ui.theme.MwrTextSecondary
import com.example.ui.viewmodel.WarRoomViewModel
import kotlinx.coroutines.launch

object NavRoutes {
    const val SETUP = "setup"
    const val DASHBOARD = "dashboard"
    const val CHAPTERS = "chapters"
    const val CHAPTER_DETAIL = "chapter/{chapterId}"
    const val FORMULAS = "formulas"
    const val SOLVER = "solver"
    const val PYQ = "pyq"
    const val PERFORMANCE = "performance"
    const val EXAM_MODE = "exam_mode"
    const val MISTAKES = "mistakes"
    const val SIMULATOR = "simulator"
    const val SETTINGS = "settings"

    fun chapterDetail(id: Int) = "chapter/$id"
}

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val primaryBottomItems = listOf(
    NavItem(NavRoutes.DASHBOARD, "Home", Icons.Rounded.Dashboard, "nav_dashboard"),
    NavItem(NavRoutes.CHAPTERS, "Chapters", Icons.Rounded.Book, "nav_chapters"),
    NavItem(NavRoutes.SOLVER, "Solver", Icons.Rounded.Calculate, "nav_solver"),
    NavItem(NavRoutes.PYQ, "PYQ", Icons.Rounded.Quiz, "nav_pyq"),
    NavItem(NavRoutes.EXAM_MODE, "Exam", Icons.Rounded.Schedule, "nav_exam")
)

private val allDrawerDestinations = listOf(
    NavItem(NavRoutes.DASHBOARD, "Dashboard", Icons.Rounded.Dashboard, "drawer_dashboard"),
    NavItem(NavRoutes.CHAPTERS, "Chapters (Part I & II)", Icons.Rounded.Book, "drawer_chapters"),
    NavItem(NavRoutes.FORMULAS, "Formula Vault", Icons.Rounded.Functions, "drawer_formulas"),
    NavItem(NavRoutes.SOLVER, "Offline Math Solver", Icons.Rounded.Calculate, "drawer_solver"),
    NavItem(NavRoutes.PYQ, "PYQ Arena", Icons.Rounded.Quiz, "drawer_pyq"),
    NavItem(NavRoutes.PERFORMANCE, "Performance Analytics", Icons.Rounded.AutoGraph, "drawer_performance"),
    NavItem(NavRoutes.EXAM_MODE, "Emergency Exam Mode", Icons.Rounded.Schedule, "drawer_exam")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarRoomAppShell(viewModel: WarRoomViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier.fillMaxSize().background(MwrBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = MwrPrimary)
                Text("Loading Maths War Room...", style = MaterialTheme.typography.bodyMedium, color = MwrTextSecondary)
            }
        }
        return
    }

    var editingSetup by remember { mutableStateOf(false) }
    if (!state.prefs.onboardingCompleted || editingSetup) {
        SetupScreen(
            chapters = state.chapters,
            initialName = state.prefs.studentName,
            initialExamEpochDay = state.prefs.examDateEpochDay,
            initialDailyHours = state.prefs.dailyStudyHours,
            initialSessionMinutes = state.prefs.sessionDurationMinutes,
            initialTargetMarks = state.prefs.targetMarks,
            initialWeakIds = state.prefs.weakChapterIds,
            onComplete = { name, epoch, hrs, mins, target, weakIds ->
                viewModel.saveSetup(name, epoch, hrs, mins, target, weakIds)
                editingSetup = false
            }
        )
        return
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: NavRoutes.DASHBOARD
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var pyqChapterFilter by remember { mutableStateOf<Int?>(null) }

    fun navigateTop(route: String) {
        if (route != NavRoutes.PYQ) pyqChapterFilter = null
        navController.navigate(route) {
            popUpTo(NavRoutes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isTopLevel = currentRoute in setOf(
        NavRoutes.DASHBOARD, NavRoutes.CHAPTERS, NavRoutes.FORMULAS,
        NavRoutes.SOLVER, NavRoutes.PYQ, NavRoutes.PERFORMANCE, NavRoutes.EXAM_MODE
    )

    val topTitle = when {
        currentRoute == NavRoutes.DASHBOARD -> "Maths War Room"
        currentRoute == NavRoutes.CHAPTERS -> "Chapters"
        currentRoute.startsWith("chapter/") -> "Chapter Study"
        currentRoute == NavRoutes.FORMULAS -> "Formula Vault"
        currentRoute == NavRoutes.SOLVER -> "Math Solver"
        currentRoute == NavRoutes.PYQ -> "PYQ Arena"
        currentRoute == NavRoutes.PERFORMANCE -> "Performance"
        currentRoute == NavRoutes.EXAM_MODE -> "Exam Mode"
        currentRoute == NavRoutes.MISTAKES -> "Mistake Notebook"
        currentRoute == NavRoutes.SIMULATOR -> "Board Simulator"
        currentRoute == NavRoutes.SETTINGS -> "Settings & Backup"
        else -> "Maths War Room"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevel,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MwrSurface) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("MATHS WAR ROOM", style = MaterialTheme.typography.headlineSmall, color = MwrTextPrimary)
                    Text("HSC Class 12 Commerce", style = MaterialTheme.typography.bodySmall, color = MwrAccent)
                    Spacer(modifier = Modifier.height(8.dp))
                    OfflineBadge()
                }
                HorizontalDivider(color = MwrBorder)
                Spacer(modifier = Modifier.height(8.dp))
                allDrawerDestinations.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateTop(item.route)
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MwrPrimaryContainer,
                            selectedIconColor = MwrAccent,
                            selectedTextColor = MwrAccent,
                            unselectedIconColor = MwrTextSecondary,
                            unselectedTextColor = MwrTextPrimary
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp).testTag(item.testTag)
                    )
                }
                HorizontalDivider(color = MwrBorder, modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.ErrorOutline, contentDescription = null) },
                    label = { Text("Mistake Notebook (${state.unresolvedMistakeCount})") },
                    selected = currentRoute == NavRoutes.MISTAKES,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(NavRoutes.MISTAKES) { launchSingleTop = true }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MwrPrimaryContainer,
                        selectedIconColor = MwrAccent,
                        selectedTextColor = MwrAccent,
                        unselectedIconColor = MwrTextSecondary,
                        unselectedTextColor = MwrTextPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                    label = { Text("Board Exam Simulator") },
                    selected = currentRoute == NavRoutes.SIMULATOR,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(NavRoutes.SIMULATOR) { launchSingleTop = true }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MwrPrimaryContainer,
                        selectedIconColor = MwrAccent,
                        selectedTextColor = MwrAccent,
                        unselectedIconColor = MwrTextSecondary,
                        unselectedTextColor = MwrTextPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text("Settings & Backup") },
                    selected = currentRoute == NavRoutes.SETTINGS,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(NavRoutes.SETTINGS) { launchSingleTop = true }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MwrPrimaryContainer,
                        selectedIconColor = MwrAccent,
                        selectedTextColor = MwrAccent,
                        unselectedIconColor = MwrTextSecondary,
                        unselectedTextColor = MwrTextPrimary
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MwrBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = topTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MwrTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        if (isTopLevel) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Open navigation menu", tint = MwrTextPrimary)
                            }
                        } else {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back", tint = MwrTextPrimary)
                            }
                        }
                    },
                    actions = {
                        if (isTopLevel) {
                            IconButton(onClick = { navigateTop(NavRoutes.FORMULAS) }) {
                                Icon(Icons.Rounded.Functions, contentDescription = "Formula Vault", tint = MwrAccent)
                            }
                            IconButton(onClick = { navController.navigate(NavRoutes.SETTINGS) { launchSingleTop = true } }) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings and backup", tint = MwrTextSecondary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MwrSurface)
                )
            },
            bottomBar = {
                if (isTopLevel) {
                    NavigationBar(
                        containerColor = MwrSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        primaryBottomItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTop(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MwrAccent,
                                    selectedTextColor = MwrAccent,
                                    indicatorColor = MwrPrimaryContainer,
                                    unselectedIconColor = MwrTextSecondary,
                                    unselectedTextColor = MwrTextSecondary
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavRoutes.DASHBOARD,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(NavRoutes.DASHBOARD) {
                    DashboardScreen(
                        state = state,
                        onContinueChapter = { id -> navController.navigate(NavRoutes.chapterDetail(id)) },
                        onOpenChapters = { navigateTop(NavRoutes.CHAPTERS) },
                        onOpenFormulas = { navigateTop(NavRoutes.FORMULAS) },
                        onOpenSolver = { navigateTop(NavRoutes.SOLVER) },
                        onOpenPyq = { navigateTop(NavRoutes.PYQ) },
                        onOpenMistakes = { navController.navigate(NavRoutes.MISTAKES) { launchSingleTop = true } },
                        onOpenPerformance = { navigateTop(NavRoutes.PERFORMANCE) },
                        onOpenExamMode = { navigateTop(NavRoutes.EXAM_MODE) },
                        onOpenSimulator = { navController.navigate(NavRoutes.SIMULATOR) { launchSingleTop = true } },
                        onToggleTask = { id, done -> viewModel.toggleTaskCompleted(id, done) }
                    )
                }
                composable(NavRoutes.CHAPTERS) {
                    ChaptersScreen(
                        state = state,
                        onChapterClick = { id -> navController.navigate(NavRoutes.chapterDetail(id)) }
                    )
                }
                composable(
                    route = NavRoutes.CHAPTER_DETAIL,
                    arguments = listOf(navArgument("chapterId") { type = NavType.IntType })
                ) { entry ->
                    val chId = entry.arguments?.getInt("chapterId") ?: 1
                    ChapterDetailScreen(
                        chapterId = chId,
                        state = state,
                        onOpened = { viewModel.markChapterOpened(it) },
                        onUpdateTopicStatus = { tid, status -> viewModel.updateTopicStatus(tid, status) },
                        onToggleFormulaBookmark = { fid, cur -> viewModel.toggleFormulaBookmark(fid, cur) },
                        onPracticeChapter = { id ->
                            pyqChapterFilter = id
                            navigateTop(NavRoutes.PYQ)
                        },
                        onOpenMistakes = { navController.navigate(NavRoutes.MISTAKES) { launchSingleTop = true } }
                    )
                }
                composable(NavRoutes.FORMULAS) {
                    FormulaVaultScreen(
                        state = state,
                        onToggleBookmark = { id, cur -> viewModel.toggleFormulaBookmark(id, cur) },
                        onToggleDifficult = { id, cur -> viewModel.toggleFormulaDifficult(id, cur) },
                        onRecordReview = { id -> viewModel.recordFormulaReview(id) }
                    )
                }
                composable(NavRoutes.SOLVER) {
                    MathSolverScreen(onLogSolution = { mod, sol -> viewModel.logSolverSolution(mod, sol) })
                }
                composable(NavRoutes.PYQ) {
                    PyqArenaScreen(
                        state = state,
                        initialChapterFilter = pyqChapterFilter,
                        onToggleBookmark = { id, cur -> viewModel.toggleQuestionBookmark(id, cur) },
                        onSubmitAttempt = { q, ans, ok, marks, cat ->
                            viewModel.submitAnswer(q, ans, ok, marks, cat)
                        }
                    )
                }
                composable(NavRoutes.PERFORMANCE) {
                    PerformanceScreen(
                        state = state,
                        onOpenChapter = { id -> navController.navigate(NavRoutes.chapterDetail(id)) }
                    )
                }
                composable(NavRoutes.EXAM_MODE) {
                    ExamModeScreen(
                        state = state,
                        timerState = timerState,
                        onToggleTimer = { viewModel.toggleTimer() },
                        onResetTimer = { viewModel.resetTimer() },
                        onSetTimerPreset = { viewModel.setTimerPreset(it) },
                        onToggleTask = { id, done -> viewModel.toggleTaskCompleted(id, done) },
                        onDeleteTask = { viewModel.deleteTask(it) },
                        onRegeneratePlan = { ep, hrs, mins, weak -> viewModel.regeneratePlan(ep, hrs, mins, weak) },
                        onRescheduleMissed = { viewModel.rescheduleMissedTasks() },
                        onAddCustomTask = { ch, t, off, dur, type -> viewModel.addCustomTask(ch, t, off, dur, type) },
                        onOpenSimulator = { navController.navigate(NavRoutes.SIMULATOR) { launchSingleTop = true } }
                    )
                }
                composable(NavRoutes.MISTAKES) {
                    MistakeNotebookScreen(
                        state = state,
                        onResolve = { id, res -> viewModel.setMistakeResolved(id, res) },
                        onUpdateCategory = { id, cat -> viewModel.updateMistakeCategory(id, cat) },
                        onRetryChapter = { chId ->
                            pyqChapterFilter = chId
                            navigateTop(NavRoutes.PYQ)
                        }
                    )
                }
                composable(NavRoutes.SIMULATOR) {
                    BoardSimulatorScreen(
                        state = state,
                        onSaveSession = { viewModel.saveExamSession(it) },
                        onRecordAttempt = { q, ans, ok, m -> viewModel.submitAnswer(q, ans, ok, m) },
                        onExit = { navController.popBackStack() }
                    )
                }
                composable(NavRoutes.SETTINGS) {
                    SettingsBackupScreen(
                        onEditSetup = { editingSetup = true },
                        onExportJson = { viewModel.exportBackupJson() },
                        onImportJson = { viewModel.importBackupJson(it) },
                        onResetAll = { viewModel.resetAllProgress() }
                    )
                }
            }
        }
    }
}
