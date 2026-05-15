package com.example.weathersnap.ui.navigation

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weathersnap.ui.screens.camera.CameraScreen
import com.example.weathersnap.ui.screens.camera.CapturedImageResult
import com.example.weathersnap.ui.screens.createreport.CreateReportScreen
import com.example.weathersnap.ui.screens.createreport.CreateReportViewModel
import com.example.weathersnap.ui.screens.reports.SavedReportsScreen
import com.example.weathersnap.ui.screens.weather.WeatherScreen
import com.example.weathersnap.ui.screens.weather.WeatherViewModel

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object CreateReport : Screen("create_report")
    object Camera : Screen("camera")
    object SavedReports : Screen("saved_reports")
}

private const val NAV_ANIM_DURATION = 400

@SuppressLint("UnrememberedGetBackStackEntry")
@Composable
fun WeatherSnapNavGraph(
    navController: NavHostController = rememberNavController()
) {
    // WeatherViewModel lives at the nav graph level so selectedWeather persists across destinations
    val weatherViewModel: WeatherViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route,
        enterTransition = { fadeIn(tween(NAV_ANIM_DURATION)) },
        exitTransition = { fadeOut(tween(NAV_ANIM_DURATION)) }
    ) {
        composable(Screen.Weather.route) {
            WeatherScreen(
                onNavigateToCreateReport = {
                    navController.navigate(Screen.CreateReport.route)
                },
                onNavigateToReports = {
                    navController.navigate(Screen.SavedReports.route)
                },
                viewModel = weatherViewModel
            )
        }

        composable(
            route = Screen.CreateReport.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(NAV_ANIM_DURATION)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(NAV_ANIM_DURATION)
                )
            }
        ) { backStackEntry ->
            val createReportViewModel: CreateReportViewModel = hiltViewModel(backStackEntry)
            val selectedWeather by weatherViewModel.selectedWeather.collectAsStateWithLifecycle()

            // Inject the current weather into CreateReportViewModel as soon as we have it
            LaunchedEffect(selectedWeather) {
                selectedWeather?.let { createReportViewModel.setWeather(it) }
            }

            CreateReportScreen(
                onNavigateToCamera = { navController.navigate(Screen.Camera.route) },
                onReportSaved = {
                    navController.navigate(Screen.SavedReports.route) {
                        popUpTo(Screen.CreateReport.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                viewModel = createReportViewModel
            )
        }

        composable(
            route = Screen.Camera.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Up,
                    tween(NAV_ANIM_DURATION)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Down,
                    tween(NAV_ANIM_DURATION)
                )
            }
        ) {
            val createReportEntry = remember(navController) {
                navController.getBackStackEntry(Screen.CreateReport.route)
            }
            val createReportViewModel: CreateReportViewModel = hiltViewModel(createReportEntry)

            CameraScreen(
                onImageCaptured = { result: CapturedImageResult ->
                    createReportViewModel.onImageCaptured(result)
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SavedReports.route,
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(NAV_ANIM_DURATION)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(NAV_ANIM_DURATION)
                )
            }
        ) {
            SavedReportsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}