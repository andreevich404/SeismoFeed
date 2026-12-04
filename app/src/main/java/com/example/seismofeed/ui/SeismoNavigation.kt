package com.example.seismofeed.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.seismofeed.domain.EarthquakeRepository
import kotlinx.serialization.Serializable

@Serializable
private data object FeedRoute

@Serializable
private data class DetailsRoute(val id: String)

@Composable
fun SeismoNavigation(repository: EarthquakeRepository) {
    val nav = rememberNavController()
    val listState = rememberLazyListState()
    val feedModel: FeedViewModel = viewModel(
        factory = viewModelFactory { initializer { FeedViewModel(repository) } },
    )
    val openEarthquake: (String) -> Unit = { id ->
        nav.navigate(DetailsRoute(id)) {
            popUpTo<FeedRoute>()
            launchSingleTop = true
        }
    }
    val feedPane: @Composable (String?, Boolean) -> Unit = { selectedId, showHighlight ->
        val state by feedModel.uiState.collectAsStateWithLifecycle()
        FeedScreen(
            state = state,
            onEvent = feedModel::onEvent,
            onOpen = { id -> if (id != selectedId) openEarthquake(id) },
            listState = listState,
            selectedId = selectedId,
            showHighlight = showHighlight,
        )
    }

    NavHost(
        navController = nav,
        startDestination = FeedRoute,
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        composable<FeedRoute> {
            SeismoLayout(
                showingDetails = false,
                feed = { showHighlight -> feedPane(null, showHighlight) },
                details = {
                    val state by feedModel.uiState.collectAsStateWithLifecycle()
                    SummaryPane(state, onOpen = openEarthquake)
                },
            )
        }

        composable<DetailsRoute> { entry ->
            val id = entry.toRoute<DetailsRoute>().id
            val model: DetailsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { DetailsViewModel(repository, id, createSavedStateHandle()) }
                },
            )
            val state by model.uiState.collectAsStateWithLifecycle()
            SeismoLayout(
                showingDetails = true,
                feed = { showHighlight -> feedPane(id, showHighlight) },
                details = {
                    DetailsScreen(
                        state = state,
                        onEvent = model::onEvent,
                        onBack = { nav.navigateUp() },
                    )
                },
            )
        }
    }
}
