package com.example.application1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CityApp()
                }
            }
        }
    }
}

@Composable
fun CityApp(viewModel: CityViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < 600.dp

        if (isCompact) {
            Scaffold(
                bottomBar = {
                    CategoryBottomBar(
                        selected = uiState.selectedCategory,
                        onSelected = { category ->
                            viewModel.selectCategory(category)
                            navController.navigateToCategory(category)
                        }
                    )
                }
            ) { padding ->
                CategoryNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    places = uiState.places,
                    modifier = Modifier.padding(padding)
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                CategoryRail(
                    selected = uiState.selectedCategory,
                    onSelected = { category ->
                        viewModel.selectCategory(category)
                        navController.navigateToCategory(category)
                    }
                )
                CategoryNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    places = uiState.places,
                    modifier = Modifier.weight(1f).fillMaxSize()
                )
            }
        }
    }
}

private fun NavHostController.navigateToCategory(category: CityCategory) {
    navigate(category.name) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun CategoryNavHost(
    navController: NavHostController,
    viewModel: CityViewModel,
    places: List<Place>,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = CityCategory.RESTAURANTS.name,
        modifier = modifier
    ) {
        CityCategory.values().forEach { category ->
            composable(category.name) {
                CategoryScreen(
                    category = category,
                    places = places,
                    onPlaceClick = { id -> navController.navigate("detail/$id") }
                )
            }
        }
        composable(
            route = "detail/{placeId}",
            arguments = listOf(navArgument("placeId") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("placeId") ?: 0
            PlaceDetailScreen(
                place = viewModel.getPlace(id),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun CategoryScreen(
    category: CityCategory,
    places: List<Place>,
    onPlaceClick: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "${category.emoji} ${category.label}",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        if (places.isEmpty()) {
            Text("Пусто", modifier = Modifier.padding(16.dp))
        }
        LazyColumn {
            items(places, key = { it.id }) { place ->
                PlaceCard(place = place, onClick = { onPlaceClick(place.id) })
            }
        }
    }
}

@Composable
fun PlaceCard(place: Place, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Color(android.graphics.Color.parseColor(place.colorHex)),
                        shape = MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(place.emoji, fontSize = 28.sp)
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(place.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    place.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun PlaceDetailScreen(place: Place?, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Назад") }
        if (place == null) {
            Text("Не найдено")
            return@Column
        }
        Box(
            modifier = Modifier
                .size(200.dp)
                .background(
                    color = Color(android.graphics.Color.parseColor(place.colorHex)),
                    shape = MaterialTheme.shapes.large
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(place.emoji, fontSize = 80.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(place.name, style = MaterialTheme.typography.headlineSmall)
        Text(
            CityCategory.valueOf(place.category).label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(12.dp))
        Text(place.description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun CategoryBottomBar(
    selected: CityCategory,
    onSelected: (CityCategory) -> Unit
) {
    NavigationBar {
        CityCategory.values().forEach { category ->
            NavigationBarItem(
                selected = category == selected,
                onClick = { onSelected(category) },
                icon = { Text(category.emoji, fontSize = 20.sp) },
                label = { Text(category.label, maxLines = 1) }
            )
        }
    }
}

@Composable
fun CategoryRail(
    selected: CityCategory,
    onSelected: (CityCategory) -> Unit
) {
    NavigationRail {
        CityCategory.values().forEach { category ->
            NavigationRailItem(
                selected = category == selected,
                onClick = { onSelected(category) },
                icon = { Text(category.emoji, fontSize = 22.sp) },
                label = { Text(category.label, maxLines = 1) }
            )
        }
    }
}