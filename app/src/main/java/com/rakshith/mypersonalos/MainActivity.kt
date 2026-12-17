package com.rakshith.mypersonalos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rakshith.mypersonalos.ui.assistant.AiAssistantScreen
import com.rakshith.mypersonalos.ui.assistant.AiAssistantViewModel
import com.rakshith.mypersonalos.ui.dashboard.DashboardScreen
import com.rakshith.mypersonalos.ui.dashboard.HabitSummary
import com.rakshith.mypersonalos.ui.health.HealthScreen
import com.rakshith.mypersonalos.ui.health.HealthViewModel
import com.rakshith.mypersonalos.ui.money.MoneyManagerScreen
import com.rakshith.mypersonalos.ui.money.MoneyQuickAdd
import com.rakshith.mypersonalos.ui.money.MoneyViewModel
import com.rakshith.mypersonalos.ui.readlisten.ReadListenScreen
import com.rakshith.mypersonalos.ui.readlisten.ReadingRecommendations
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingDefaults
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingRepository
import com.rakshith.mypersonalos.ui.readlisten.playback.PlaybackManager
import com.rakshith.mypersonalos.ui.settings.SettingsScreen
import com.rakshith.mypersonalos.ui.shell.GroveIndexOverlay
import com.rakshith.mypersonalos.ui.shell.MiniPlayerBar
import com.rakshith.mypersonalos.ui.tasks.Task
import com.rakshith.mypersonalos.ui.tasks.TaskManagerScreen
import com.rakshith.mypersonalos.ui.tasks.TaskSection
import com.rakshith.mypersonalos.ui.tasks.TaskViewModel
import com.rakshith.mypersonalos.ui.theme.GroveTheme
import com.rakshith.mypersonalos.widget.GroveWidgets
import java.time.LocalDate

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object ReadListen : Screen("readlisten", "Read & Listen", Icons.Default.AutoStories)
    data object Money : Screen("money", "Money", Icons.Default.AccountBalanceWallet)
    data object Tasks : Screen("tasks", "Tasks", Icons.Default.Checklist)
    data object Fitness : Screen("fitness", "Fitness", Icons.Default.FitnessCenter)
    data object Assistant : Screen("assistant", "Assistant", Icons.Default.AutoAwesome)
    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    private lateinit var preferences: AppPreferences
    private var requestedRoute by mutableStateOf<String?>(null)
    private var routeNonce by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = AppPreferences(this)
        requestedRoute = intent.getStringExtra(EXTRA_NAVIGATION_ROUTE)
        PlaybackManager.initialize(applicationContext)
        GroveWidgets.start(applicationContext)
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(preferences.themeMode) }
            var displayName by remember { mutableStateOf(preferences.displayName) }
            var balanceHidden by remember { mutableStateOf(preferences.balanceHidden) }
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            GroveTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val moneyViewModel: MoneyViewModel = viewModel()
                val taskViewModel: TaskViewModel = viewModel()
                val healthViewModel: HealthViewModel = viewModel()
                val assistantViewModel: AiAssistantViewModel = viewModel()
                val readingRepository = remember { ReadingRepository(this@MainActivity) }
                val readingItems by readingRepository.observeItems().collectAsState(initial = emptyList())
                val brief = remember(readingItems) {
                    ReadingRecommendations.dailyBrief(readingItems, ReadingDefaults.defaultTopics)
                }
                val playback by PlaybackManager.state.collectAsState()
                val versionName = remember {
                    runCatching {
                        this@MainActivity.packageManager
                            .getPackageInfo(this@MainActivity.packageName, 0).versionName
                    }.getOrNull().orEmpty().ifBlank { "1.4.0" }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                var requestedTaskSection by remember { mutableStateOf(TaskSection.TODAY) }
                var taskSectionRequestId by remember { mutableIntStateOf(0) }
                var moneyQuickAdd by remember { mutableStateOf<MoneyQuickAdd?>(null) }
                var taskQuickAdd by remember { mutableStateOf(false) }
                var indexOpen by remember { mutableStateOf(false) }

                val openIndex: () -> Unit = { indexOpen = true }

                val openTopLevel: (Screen) -> Unit = { screen ->
                    navController.navigateTopLevel(screen.route)
                }

                val openTasksSection: (TaskSection) -> Unit = { section ->
                    requestedTaskSection = section
                    taskSectionRequestId++
                    openTopLevel(Screen.Tasks)
                }

                val onRouteRequest: (String) -> Unit = { route ->
                    val normalized = route.substringBefore("?")
                    val params = route.substringAfter("?", "")
                        .split("&")
                        .mapNotNull { part ->
                            val pieces = part.split("=", limit = 2)
                            if (pieces.size == 2 && pieces[0].isNotBlank()) {
                                pieces[0] to pieces[1]
                            } else {
                                null
                            }
                        }
                        .toMap()
                    when {
                        normalized == "tasks" -> {
                            val index = params["tab"]?.toIntOrNull()?.coerceIn(0, 4) ?: 0
                            if (params["add"] == "1") taskQuickAdd = true
                            openTasksSection(TaskSection.entries[index])
                        }
                        normalized == "money" -> {
                            when (params["add"]) {
                                "expense" -> moneyQuickAdd = MoneyQuickAdd.EXPENSE
                                "income" -> moneyQuickAdd = MoneyQuickAdd.INCOME
                            }
                            openTopLevel(Screen.Money)
                        }
                        normalized == "readlisten" -> openTopLevel(Screen.ReadListen)
                        normalized == "assistant" -> openTopLevel(Screen.Assistant)
                        normalized == "fitness" -> openTopLevel(Screen.Fitness)
                        normalized == "settings" -> navController.navigate(Screen.Settings.route) {
                            launchSingleTop = true
                        }
                        else -> {
                            val target = listOf(
                                Screen.Home, Screen.ReadListen, Screen.Money, Screen.Tasks,
                                Screen.Fitness, Screen.Assistant
                            ).firstOrNull { it.route == normalized }
                            if (target != null) openTopLevel(target)
                        }
                    }
                }

                LaunchedEffect(routeNonce) {
                    requestedRoute?.let { route ->
                        onRouteRequest(route)
                        requestedRoute = null
                    }
                }

                LaunchedEffect(Unit) {
                    readingRepository.ensureSeeded()
                }

                BackHandler(enabled = indexOpen) { indexOpen = false }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(indexOpen) {
                            // A left-edge swipe pulls the full-screen Index in.
                            val edgeZone = 22.dp.toPx()
                            val threshold = 64.dp.toPx()
                            var edgeStart = Float.MAX_VALUE
                            var pulled = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { offset -> edgeStart = offset.x; pulled = 0f },
                                onDragEnd = { edgeStart = Float.MAX_VALUE; pulled = 0f },
                                onDragCancel = { edgeStart = Float.MAX_VALUE; pulled = 0f },
                                onHorizontalDrag = { _, dragAmount ->
                                    if (!indexOpen && edgeStart <= edgeZone && dragAmount > 0f) {
                                        pulled += dragAmount
                                        if (pulled >= threshold) {
                                            pulled = 0f
                                            edgeStart = Float.MAX_VALUE
                                            indexOpen = true
                                        }
                                    }
                                }
                            )
                        }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            if (playback.mediaId != null) {
                                MiniPlayerBar(
                                    state = playback,
                                    onTogglePlay = { PlaybackManager.togglePlayPause() },
                                    onClose = { PlaybackManager.stop() },
                                    onOpen = { openTopLevel(Screen.ReadListen) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Home.route,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding),
                            enterTransition = {
                                fadeIn(tween(260)) + scaleIn(tween(300), initialScale = 0.97f)
                            },
                            exitTransition = {
                                fadeOut(tween(140)) + scaleOut(tween(180), targetScale = 1.015f)
                            },
                            popEnterTransition = {
                                fadeIn(tween(260)) + scaleIn(tween(300), initialScale = 0.97f)
                            },
                            popExitTransition = {
                                fadeOut(tween(160)) + scaleOut(tween(200), targetScale = 1.015f)
                            }
                        ) {
                            composable(Screen.Home.route) {
                                val today = LocalDate.now()
                                val todayKey = today.toString()
                                val todayTasks = taskViewModel.tasksFor(todayKey).sortedWith(
                                    compareBy<Task> { it.isCompleted }
                                        .thenBy { it.priority.ordinal }
                                        .thenBy { it.scheduledMinute ?: Int.MAX_VALUE }
                                        .thenBy { it.title.lowercase() }
                                )
                                val habits = taskViewModel.habits.map { habit ->
                                    HabitSummary(
                                        title = habit.title,
                                        done = taskViewModel.habitCompleted(habit.id, today)
                                    )
                                }
                                DashboardScreen(
                                    displayName = displayName,
                                    todayTasks = todayTasks,
                                    habits = habits,
                                    transactions = moneyViewModel.transactions,
                                    weeklyExpenses = moneyViewModel.lastSevenDaysExpenses(),
                                    monthIncomePaise = moneyViewModel.currentMonthIncomePaise,
                                    monthExpensePaise = moneyViewModel.currentMonthExpensePaise,
                                    monthBudgetPaise = moneyViewModel.monthBudgetPaise,
                                    monthInvestedPaise = moneyViewModel.currentMonthInvestedPaise,
                                    balanceHidden = balanceHidden,
                                    onToggleBalance = {
                                        balanceHidden = !balanceHidden
                                        preferences.balanceHidden = balanceHidden
                                    },
                                    onToggleTask = { taskViewModel.toggleTaskCompletion(it) },
                                    onOpenMenu = openIndex,
                                    onNavigateToMoney = { openTopLevel(Screen.Money) },
                                    onNavigateToTasks = { openTasksSection(TaskSection.TODAY) },
                                    onNavigateToHabits = { openTasksSection(TaskSection.HABITS) },
                                    onNavigateToAssistant = { openTopLevel(Screen.Assistant) },
                                    onNavigateToReadListen = { openTopLevel(Screen.ReadListen) },
                                    onNavigateToSettings = {
                                        navController.navigate(Screen.Settings.route)
                                    },
                                    onAddExpense = {
                                        moneyQuickAdd = MoneyQuickAdd.EXPENSE
                                        openTopLevel(Screen.Money)
                                    },
                                    onAddIncome = {
                                        moneyQuickAdd = MoneyQuickAdd.INCOME
                                        openTopLevel(Screen.Money)
                                    },
                                    onAddTask = {
                                        taskQuickAdd = true
                                        openTasksSection(TaskSection.TODAY)
                                    },
                                    briefStoryTitle = brief.stories.firstOrNull()?.title,
                                    briefPodcastTitle = brief.podcast?.title
                                )
                            }

                            composable(Screen.ReadListen.route) {
                                ReadListenScreen(onOpenMenu = openIndex)
                            }

                            composable(Screen.Money.route) {
                                MoneyManagerScreen(
                                    viewModel = moneyViewModel,
                                    quickAdd = moneyQuickAdd,
                                    onQuickAddConsumed = { moneyQuickAdd = null },
                                    onOpenMenu = openIndex
                                )
                            }

                            composable(Screen.Tasks.route) {
                                TaskManagerScreen(
                                    viewModel = taskViewModel,
                                    initialSection = requestedTaskSection,
                                    sectionRequestId = taskSectionRequestId,
                                    openAddRequest = taskQuickAdd,
                                    onOpenAddConsumed = { taskQuickAdd = false },
                                    onOpenMenu = openIndex
                                )
                            }

                            composable(Screen.Fitness.route) {
                                HealthScreen(
                                    viewModel = healthViewModel,
                                    onOpenMenu = openIndex
                                )
                            }

                            composable(Screen.Assistant.route) {
                                AiAssistantScreen(
                                    viewModel = assistantViewModel,
                                    taskViewModel = taskViewModel,
                                    moneyViewModel = moneyViewModel,
                                    onOpenMenu = openIndex
                                )
                            }

                            composable(
                                route = Screen.Settings.route,
                                enterTransition = {
                                    slideInHorizontally(tween(240)) { it / 4 } + fadeIn(tween(200))
                                },
                                exitTransition = { fadeOut(tween(120)) },
                                popEnterTransition = { fadeIn(tween(200)) },
                                popExitTransition = {
                                    slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(160))
                                }
                            ) {
                                SettingsScreen(
                                    displayName = displayName,
                                    themeMode = themeMode,
                                    onDisplayNameChange = {
                                        displayName = it
                                        preferences.displayName = it
                                    },
                                    onThemeModeChange = {
                                        themeMode = it
                                        preferences.themeMode = it
                                    },
                                    onBackClick = {
                                        if (!navController.popBackStack()) {
                                            navController.navigateTopLevel(Screen.Home.route)
                                        }
                                    },
                                    transactionCount = moneyViewModel.transactions.size,
                                    investmentCount = moneyViewModel.investments.size,
                                    taskCount = taskViewModel.tasks.size,
                                    habitCount = taskViewModel.habits.size,
                                    noteCount = taskViewModel.notes.size,
                                    exerciseCount = healthViewModel.exercises.size,
                                    mealCount = healthViewModel.meals.size,
                                    onDataRestored = {
                                        displayName = preferences.displayName
                                        themeMode = preferences.themeMode
                                        balanceHidden = preferences.balanceHidden
                                        healthViewModel.reloadTargets()
                                        GroveWidgets.refreshAll(this@MainActivity)
                                    }
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = indexOpen,
                        enter = fadeIn(tween(220)) + slideInHorizontally(tween(300)) { -it / 5 },
                        exit = fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { -it / 8 }
                    ) {
                        GroveIndexOverlay(
                            currentRoute = currentRoute,
                            displayName = displayName,
                            versionName = versionName,
                            onNavigate = { route ->
                                indexOpen = false
                                onRouteRequest(route)
                            },
                            onDismiss = { indexOpen = false }
                        )
                    }
                }
            }
        }
    }

    /**
     * Top-level modules are separate destinations: state is saved when leaving
     * and restored when returning, and the back stack never grows by walking
     * between modules. Back from a module returns Home, then exits.
     */
    private fun NavHostController.navigateTopLevel(route: String) {
        navigate(route) {
            popUpTo(graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedRoute = intent.getStringExtra(EXTRA_NAVIGATION_ROUTE)
        routeNonce++
    }

    override fun onStart() {
        super.onStart()
        GroveWidgets.refreshAll(this)
    }

    companion object {
        const val EXTRA_NAVIGATION_ROUTE = "navigation_route"
    }
}
