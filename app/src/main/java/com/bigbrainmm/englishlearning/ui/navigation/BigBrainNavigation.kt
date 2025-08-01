package com.bigbrainmm.englishlearning.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bigbrainmm.englishlearning.ui.screens.home.HomeScreen
import com.bigbrainmm.englishlearning.ui.screens.modules.ModulesScreen
import com.bigbrainmm.englishlearning.ui.screens.profile.ProfileScreen
import com.bigbrainmm.englishlearning.ui.screens.lesson.LessonScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Modules : Screen("modules")
    object Lesson : Screen("lesson/{lessonId}")
    object Profile : Screen("profile")
    
    fun createRoute(vararg args: String): String {
        return route.split("/").mapIndexed { index, part ->
            if (part.startsWith("{") && part.endsWith("}")) {
                args.getOrNull(index - 1) ?: part
            } else {
                part
            }
        }.joinToString("/")
    }
}

@Composable
fun BigBrainNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToModules = {
                    navController.navigate(Screen.Modules.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }
        
        composable(Screen.Modules.route) {
            ModulesScreen(
                onLessonClick = { lessonId ->
                    navController.navigate(Screen.Lesson.createRoute(lessonId.toString()))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Lesson.route) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId")?.toIntOrNull() ?: 0
            LessonScreen(
                lessonId = lessonId,
                onBackClick = {
                    navController.popBackStack()
                },
                onLessonComplete = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
