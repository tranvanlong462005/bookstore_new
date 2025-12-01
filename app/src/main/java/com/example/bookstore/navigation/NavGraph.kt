package com.bookstore.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bookstore.ui.screen.*

@Composable
fun NavGraph(startDestination: String = "login") {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = startDestination) {

        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }

        composable("home") { HomeScreen(navController) }

        composable(
            "bookDetail/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            BookDetailScreen(navController, bookId)
        }

        composable("cart") { CartScreen(navController) }

        composable("adminDashboard") { AdminDashboard(navController) }

        composable("addBook") { AddBookScreen(navController) }

        composable(
            "editBook/{bookId}",
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            EditBookScreen(navController, bookId)
        }
    }
}
