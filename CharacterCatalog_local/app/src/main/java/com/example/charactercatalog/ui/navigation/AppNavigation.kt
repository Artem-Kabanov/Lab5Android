package com.example.charactercatalog.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.charactercatalog.ui.screens.*
import com.example.charactercatalog.ui.theme.Ink
import com.example.charactercatalog.ui.theme.SurfaceCard
import com.example.charactercatalog.ui.viewmodel.CatalogViewModel

private const val CATALOG = "catalog"
private const val FAVORITES = "favorites"
private const val ABOUT = "about"
private const val DETAIL = "details/{characterId}"

@Composable
fun AppNavigation(viewModel: CatalogViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val isDetails = route == DETAIL
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            if (!isDetails && route != "filters") {
                NavigationBar(containerColor = SurfaceCard) {
                    val tabs = listOf(Triple(CATALOG, "Каталог", 0), Triple(FAVORITES, "Избранное", 1), Triple(ABOUT, "О проекте", 2))
                    tabs.forEach { (destination, label, iconIndex) ->
                        val selected = route == destination
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                val image = when (iconIndex) {
                                    0 -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                    1 -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
                                    else -> if (selected) Icons.Filled.Info else Icons.Outlined.Info
                                }
                                Icon(image, contentDescription = null)
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CATALOG,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CATALOG) {
                CharacterListScreen(viewModel, onFilters = { navController.navigate("filters") }) { id ->
                    navController.navigate("details/$id")
                }
            }
            composable(FAVORITES) {
                FavoritesScreen(viewModel) { id ->
                    navController.navigate("details/$id")
                }
            }
            composable(ABOUT) { SettingsScreen() }
            composable("filters") {
                val filters by viewModel.filters.collectAsStateWithLifecycle()
                FilterScreen(filters, onBack = { navController.popBackStack() }, onApply = { viewModel.applyFilters(it); navController.popBackStack() })
            }
            composable(
                route = DETAIL,
                arguments = listOf(navArgument("characterId") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("characterId") ?: -1
                val saved by viewModel.favorites.collectAsStateWithLifecycle()
                val character = saved.firstOrNull { it.id == id } ?: viewModel.getCharacter(id)
                if (character != null) {
                    CharacterDetailScreen(
                        character = character,
                        isFavorite = id in favoriteIds,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = { viewModel.toggleFavorite(id) }
                    )
                } else {
                    EmptyState("Персонаж не найден", "Вернись в каталог и выбери другого героя")
                }
            }
        }
    }
}
