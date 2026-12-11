package com.example.learn_androidstudio.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation(
    viewModel: AppListViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "app_list"
    ) {
        composable("app_list") {
            AppListScreen(
                viewModel = viewModel,
                uiState = uiState,
                onItemClick = { app ->
                    navController.navigate("app_detail/${app.id}")
                },
                onWishlistClick = {
                    navController.navigate("wishlist")
                }
            )
        }

        composable("wishlist") {
            WishlistScreen(
                onBackClick = { navController.popBackStack() },
                onItemClick = { app ->
                    navController.navigate("app_detail/${app.id}")
                }
            )
        }

        composable(
            route = "app_detail/{appId}",
            arguments = listOf(
                navArgument("appId") { type = NavType.StringType }
            )
        ) {
            AppDetailScreen(
                onBackClick = { navController.popBackStack() },
                onShowcaseItemClick = { app ->
                    navController.navigate("app_detail/${app.id}")
                },
                onSimilarAppClick = { app ->
                    navController.navigate("app_detail/${app.id}")
                }
            )
        }
    }
}