package com.example.prac1.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.prac1.ui.screen.detail.PhotoDetailScreen
import com.example.prac1.ui.screen.list.PhotoListScreen

const val PHOTO_LIST_ROUTE = "photo_list"
const val PHOTO_DETAIL_ROUTE = "photo_detail/{photoId}"

@Composable
fun PhotoNavHost(
    navController: NavHostController,
    photoListViewModel: androidx.lifecycle.ViewModel,
    photoDetailViewModelFactory: (String) -> androidx.lifecycle.ViewModel
) {
    NavHost(
        navController = navController,
        startDestination = PHOTO_LIST_ROUTE
    ) {
        composable(PHOTO_LIST_ROUTE) {
            PhotoListScreen(
                navController = navController,
                viewModel = photoListViewModel as com.example.prac1.ui.screen.list.PhotoListViewModel
            )
        }
        composable(
            route = PHOTO_DETAIL_ROUTE,
            arguments = listOf(navArgument("photoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val photoId = backStackEntry.arguments?.getString("photoId") ?: return@composable
            PhotoDetailScreen(
                navController = navController,
                viewModel = photoDetailViewModelFactory(photoId) as com.example.prac1.ui.screen.detail.PhotoDetailViewModel
            )
        }
    }
}
