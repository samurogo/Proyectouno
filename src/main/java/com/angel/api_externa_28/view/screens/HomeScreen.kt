package com.angel.api_externa_28.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.angel.api_externa_28.view.components.*
import com.angel.api_externa_28.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController
) {
    val viewModel: HomeViewModel = viewModel()
    val popularMovies by viewModel.popularMovies.collectAsState()
    val topRatedMovies by viewModel.topRatedMovies.collectAsState()
    val upcomingMovies by viewModel.upcomingMovies.collectAsState()
    val genres by viewModel.genres.collectAsState()
    val selectedGenre by viewModel.selectedGenre.collectAsState()
    val filteredMovies by viewModel.filteredMovies.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "CinePlus",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                actions = {
                    IconButton(
                        onClick = { navController.navigate("search") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar"
                        )
                    }
                    IconButton(
                        onClick = { navController.navigate("favorites") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favoritos"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            LoadingIndicator(modifier = Modifier.padding(innerPadding))
        } else if (error != null) {
            ErrorView(
                error = error!!,
                onRetry = { viewModel.refreshData() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Géneros
                // Géneros
                item {
                    Text(
                        text = "Géneros",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Usa FlowRow en lugar de LazyRow dentro de LazyColumn
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Chip para "Todos"
                        AssistChip(
                            onClick = { viewModel.selectGenre(null) },
                            label = { Text("Todos") },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (selectedGenre == null)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = if (selectedGenre == null)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )

                        // Chips de géneros
                        genres.forEach { genre ->
                            GenreChip(
                                genre = genre,
                                isSelected = selectedGenre?.id == genre.id,
                                onClick = { viewModel.selectGenre(genre) }
                            )
                        }
                    }
                }

                // Si hay género seleccionado, mostrar películas filtradas
                if (selectedGenre != null) {
                    item {
                        Text(
                            text = selectedGenre?.name ?: "Películas",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    if (filteredMovies.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No hay películas en este género")
                            }
                        }
                    } else {
                        items(filteredMovies.chunked(3)) { rowMovies ->
                            MovieRow(
                                movies = rowMovies,
                                onMovieClick = { movieId ->
                                    navController.navigate("details/$movieId")
                                },
                                onFavoriteClick = { movie ->
                                    viewModel.toggleFavorite(movie)
                                }
                            )
                        }
                    }
                } else {
                    // Populares
                    item {
                        Text(
                            text = "Populares",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    if (popularMovies.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No hay películas populares")
                            }
                        }
                    } else {
                        items(popularMovies.chunked(3)) { rowMovies ->
                            MovieRow(
                                movies = rowMovies,
                                onMovieClick = { movieId ->
                                    navController.navigate("details/$movieId")
                                },
                                onFavoriteClick = { movie ->
                                    viewModel.toggleFavorite(movie)
                                }
                            )
                        }
                    }

                    // Mejor valoradas
                    item {
                        Text(
                            text = "Mejor Valoradas",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    if (topRatedMovies.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No hay películas mejor valoradas")
                            }
                        }
                    } else {
                        items(topRatedMovies.chunked(3)) { rowMovies ->
                            MovieRow(
                                movies = rowMovies,
                                onMovieClick = { movieId ->
                                    navController.navigate("details/$movieId")
                                },
                                onFavoriteClick = { movie ->
                                    viewModel.toggleFavorite(movie)
                                }
                            )
                        }
                    }

                    // Próximos estrenos
                    item {
                        Text(
                            text = "Próximos Estrenos",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    if (upcomingMovies.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No hay próximos estrenos")
                            }
                        }
                    } else {
                        items(upcomingMovies.chunked(3)) { rowMovies ->
                            MovieRow(
                                movies = rowMovies,
                                onMovieClick = { movieId ->
                                    navController.navigate("details/$movieId")
                                },
                                onFavoriteClick = { movie ->
                                    viewModel.toggleFavorite(movie)
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}