package com.rakshith.mypersonalos

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.rakshith.mypersonalos.ui.settings.SettingsScreen
import com.rakshith.mypersonalos.ui.tasks.Task
import com.rakshith.mypersonalos.ui.tasks.TaskManagerScreen
import com.rakshith.mypersonalos.ui.tasks.TaskViewModel
import com.rakshith.mypersonalos.ui.theme.GroveTheme
import com.rakshith.mypersonalos.widget.MonthlyMoneyWidgetProvider
import com.rakshith.mypersonalos.widget.TodayTasksWidgetProvider
import java.time.LocalDate

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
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
                val bottomItems = remember {
                    listOf(Screen.Home, Screen.Money, Screen.Tasks, Screen.Fitness, Screen.Assistant)
                }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                var requestedTaskTab by remember { mutableIntStateOf(0) }
                var taskTabRequestId by remember { mutableIntStateOf(0) }
                var moneyQuickAdd by remember { mutableStateOf<MoneyQuickAdd?>(null) }
                var taskQuickAdd by remember { mutableStateOf(false) }

                val openTopLevel: (Screen) -> Unit = { screen ->
                    navController.navigateTopLevel(screen.route)
                }

                val onMainPage: (Int) -> Unit = { index ->
                    if (index in bottomItems.indices) openTopLevel(bottomItems[index])
                }

                val onRouteRequest: (String) -> Unit = { route ->
                    val normalized = route.substringBefore("?")
                    when {
                        route.startsWith("tasks") -> {
                            requestedTaskTab = route.substringAfter("tab=", "0")
                                .toIntOrNull()?.coerceIn(0, 4) ?: 0
                            taskTabRequestId++
                            openTopLevel(Screen.Tasks)
                        }
                        normalized == "assistant" -> openTopLevel(Screen.Assistant)
                        normalized == "fitness" || route.startsWith("fitness") -> openTopLevel(Screen.Fitness)
                        normalized == "settings" -> navController.navigate(Screen.Settings.route)
                        else -> {
                            val target = bottomItems.firstOrNull { it.route == normalized }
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

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        AnimatedVisibility(
                            visible = bottomItems.any { it.route == currentRoute },
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(120))
                        ) {
                            Column {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                    thickness = 1.dp
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    bottomItems.forEach { screen ->
                                        val selected = currentRoute == screen.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { if (!selected) openTopLevel(screen) },
                                            icon = {
                                                Icon(screen.icon, contentDescription = null)
                                            },
                                            label = { Text(screen.title) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
                                }
                            }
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
                        enterTransition = { fadeIn(tween(200)) },
                        exitTransition = { fadeOut(tween(140)) },
                        popEnterTransition = { fadeIn(tween(200)) },
                        popExitTransition = { fadeOut(tween(140)) }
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
                                onNavigateToMoney = { onMainPage(1) },
                                onNavigateToTasks = {
                                    requestedTaskTab = 0
                                    taskTabRequestId++
                                    onMainPage(2)
                                },
                                onNavigateToAssistant = { onMainPage(4) },
                                onNavigateToSettings = {
                                    navController.navigate(Screen.Settings.route)
                                },
                                onAddExpense = {
                                    moneyQuickAdd = MoneyQuickAdd.EXPENSE
                                    onMainPage(1)
                                },
                                onAddIncome = {
                                    moneyQuickAdd = MoneyQuickAdd.INCOME
                                    onMainPage(1)
                                },
                                onAddTask = {
                                    taskQuickAdd = true
                                    requestedTaskTab = 0
                                    taskTabRequestId++
                                    onMainPage(2)
                                }
                            )
                        }

                        composable(Screen.Money.route) {
                            MoneyManagerScreen(
                                viewModel = moneyViewModel,
                                quickAdd = moneyQuickAdd,
                                onQuickAddConsumed = { moneyQuickAdd = null }
                            )
                        }

                        composable(Screen.Tasks.route) {
                            TaskManagerScreen(
                                viewModel = taskViewModel,
                                initialTab = requestedTaskTab,
                                tabRequestId = taskTabRequestId,
                                openAddRequest = taskQuickAdd,
                                onOpenAddConsumed = { taskQuickAdd = false }
                            )
                        }

                        composable(Screen.Fitness.route) {
                            HealthScreen(viewModel = healthViewModel)
                        }

                        composable(Screen.Assistant.route) {
                            AiAssistantScreen(
                                viewModel = assistantViewModel,
                                taskViewModel = taskViewModel,
                                moneyViewModel = moneyViewModel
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
                                    TodayTasksWidgetProvider.updateAll(this@MainActivity)
                                    MonthlyMoneyWidgetProvider.updateAll(this@MainActivity)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Standard bottom-navigation behaviour: each tab is its own destination, its state is
     * saved when leaving and restored when coming back, and the back stack never grows by
     * walking between tabs. Back from a secondary tab therefore returns Home, then exits.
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
        TodayTasksWidgetProvider.updateAll(this)
        MonthlyMoneyWidgetProvider.updateAll(this)
    }

    companion object {
        const val EXTRA_NAVIGATION_ROUTE = "navigation_route"
    }
}
