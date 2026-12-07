package com.studypilot.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.studypilot.app.ui.screens.ExamsScreen
import com.studypilot.app.ui.screens.HomeScreen
import com.studypilot.app.ui.screens.NotesScreen
import com.studypilot.app.ui.screens.GuardScreen
import com.studypilot.app.ui.screens.AppPickerScreen
import com.studypilot.app.ui.screens.DistractionReportScreen
import com.studypilot.app.ui.screens.RewardsScreen
import com.studypilot.app.ui.screens.SettingsScreen
import com.studypilot.app.ui.screens.FocusHistoryScreen
import com.studypilot.app.ui.screens.FocusScreen
import com.studypilot.app.ui.screens.FormulasScreen
import com.studypilot.app.ui.screens.QuizTakeScreen
import com.studypilot.app.ui.screens.QuizDetailScreen
import com.studypilot.app.ui.screens.QuizzesScreen
import com.studypilot.app.ui.screens.FlashcardReviewScreen
import com.studypilot.app.ui.screens.FlashcardsScreen
import com.studypilot.app.ui.screens.NoteEditorScreen
import com.studypilot.app.ui.screens.PlannerScreen
import com.studypilot.app.ui.screens.ProgressScreen
import com.studypilot.app.ui.screens.SubjectDetailScreen
import com.studypilot.app.ui.screens.TutorScreen
import com.studypilot.app.ui.screens.TimetableScreen

enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Home", Icons.Filled.Home),
    Planner("planner", "Planner", Icons.Filled.CalendarMonth),
    Tutor("tutor", "AI", Icons.Filled.AutoAwesome),
    Notes("notes", "Notes", Icons.Filled.EditNote),
    Progress("progress", "Progress", Icons.Filled.BarChart)
}

@Composable
fun StudyPilotApp(userName: String) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { tab ->
                    val selected = currentRoute?.startsWith(tab.route) == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (selected) {
                                navController.popBackStack(tab.route, inclusive = false)
                            } else {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Tab.Home.route) { HomeScreen(userName, onOpenTimetable = { navController.navigate("planner_timetable") }, onOpenFocus = { navController.navigate("home_focus") }, onOpenGuard = { navController.navigate("home_guard") }, onOpenRewards = { navController.navigate("home_rewards") }, onOpenSettings = { navController.navigate("settings") }) }
            composable(Tab.Planner.route) {
                PlannerScreen(onOpenSubject = { id -> navController.navigate("planner/$id") }, onOpenExams = { navController.navigate("planner_exams") }, onOpenTimetable = { navController.navigate("planner_timetable") })
            }
            composable(
                route = "planner/{subjectId}",
                arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
            ) {
                SubjectDetailScreen(onBack = { navController.popBackStack() })
            }
            composable("planner_exams") { ExamsScreen(onBack = { navController.popBackStack() }) }
            composable("planner_timetable") { TimetableScreen(onBack = { navController.popBackStack() }) }
            composable(Tab.Tutor.route) { TutorScreen() }
            composable(route = "notes/{noteId}", arguments = listOf(navArgument("noteId") { type = NavType.LongType })) { NoteEditorScreen(onBack = { navController.popBackStack() }) }
            composable("notes_flashcards") { FlashcardsScreen(onBack = { navController.popBackStack() }, onReview = { id -> navController.navigate("notes_review/$id") }) }
            composable(route = "notes_review/{subjectId}", arguments = listOf(navArgument("subjectId") { type = NavType.LongType })) { FlashcardReviewScreen(onBack = { navController.popBackStack() }) }
            composable("notes_quizzes") { QuizzesScreen(onBack = { navController.popBackStack() }, onOpenQuiz = { id -> navController.navigate("notes_quiz/$id") }) }
            composable(route = "notes_quiz/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { QuizDetailScreen(onBack = { navController.popBackStack() }, onStart = { id -> navController.navigate("notes_quiz_take/$id") }) }
            composable(route = "notes_quiz_take/{quizId}", arguments = listOf(navArgument("quizId") { type = NavType.LongType })) { QuizTakeScreen(onBack = { navController.popBackStack() }) }
            composable("notes_formulas") { FormulasScreen(onBack = { navController.popBackStack() }) }
            composable("home_focus") { FocusScreen(onBack = { navController.popBackStack() }, onOpenHistory = { navController.navigate("home_focus_history") }) }
            composable("home_focus_history") { FocusHistoryScreen(onBack = { navController.popBackStack() }) }
        composable("home_guard") { GuardScreen(onBack = { navController.popBackStack() }, onOpenPicker = { navController.navigate("home_guard_apps") }, onOpenReport = { navController.navigate("home_guard_report") }) }
        composable("home_guard_apps") { AppPickerScreen(onBack = { navController.popBackStack() }) }
        composable("home_guard_report") { DistractionReportScreen(onBack = { navController.popBackStack() }) }
        composable("home_rewards") { RewardsScreen(onBack = { navController.popBackStack() }) }
        composable("settings") { SettingsScreen(onBack = { navController.popBackStack() }, onOpenGuard = { navController.navigate("home_guard") }, onOpenPicker = { navController.navigate("home_guard_apps") }, onOpenReport = { navController.navigate("home_guard_report") }, onOpenRewards = { navController.navigate("home_rewards") }) }
            composable(Tab.Notes.route) { NotesScreen(onOpenNote = { id -> navController.navigate("notes/$id") }, onOpenFlashcards = { navController.navigate("notes_flashcards") }, onOpenQuizzes = { navController.navigate("notes_quizzes") }, onOpenFormulas = { navController.navigate("notes_formulas") }) }
            composable(Tab.Progress.route) { ProgressScreen(onOpenAchievements = { navController.navigate("home_rewards") }) }
        }
    }
}
