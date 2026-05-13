package com.example.homeworkapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.homeworkapp.data.AppDatabase
import com.example.homeworkapp.data.HomeworkRepository
import com.example.homeworkapp.ui.screens.addedit.AddEditScreen
import com.example.homeworkapp.ui.screens.addedit.AddEditViewModel
import com.example.homeworkapp.ui.screens.detail.DetailScreen
import com.example.homeworkapp.ui.screens.detail.DetailViewModel
import com.example.homeworkapp.ui.screens.home.HomeScreen
import com.example.homeworkapp.ui.screens.home.HomeViewModel
import androidx.compose.ui.platform.LocalContext

object Routes {
    const val HOME = "home"
    const val ADD = "add"
    const val EDIT = "edit/{homeworkId}"
    const val DETAIL = "detail/{homeworkId}"

    fun detail(id: Long) = "detail/$id"
    fun edit(id: Long) = "edit/$id"
}

@Composable
fun NavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val repository = remember { HomeworkRepository(database.homeworkDao()) }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val app = context.applicationContext as android.app.Application
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app, repository)
            )
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAdd = {
                    navController.navigate(Routes.ADD)
                },
                onNavigateToDetail = { id ->
                    navController.navigate(Routes.detail(id))
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Routes.edit(id))
                }
            )
        }

        composable(Routes.ADD) {
            val viewModel: AddEditViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return AddEditViewModel(context.applicationContext as android.app.Application, repository) as T
                    }
                }
            )
            AddEditScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("homeworkId") { type = NavType.LongType })
        ) { backStackEntry ->
            val homeworkId = backStackEntry.arguments?.getLong("homeworkId") ?: return@composable
            val viewModel: AddEditViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        val vm = AddEditViewModel(context.applicationContext as android.app.Application, repository)
                        vm.loadHomework(homeworkId)
                        return vm as T
                    }
                }
            )
            AddEditScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("homeworkId") { type = NavType.LongType })
        ) { backStackEntry ->
            val homeworkId = backStackEntry.arguments?.getLong("homeworkId") ?: return@composable
            val viewModel: DetailViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return DetailViewModel(context.applicationContext as android.app.Application, repository) as T
                    }
                }
            )
            DetailScreen(
                viewModel = viewModel,
                homeworkId = homeworkId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Routes.edit(id))
                },
                onDeleted = {
                    navController.popBackStack(Routes.HOME, false)
                }
            )
        }
    }
}
