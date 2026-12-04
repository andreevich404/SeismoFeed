package com.example.seismofeed.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.seismofeed.R
import com.example.seismofeed.domain.Earthquake
import com.example.seismofeed.ui.theme.ReadingStyle
import com.example.seismofeed.ui.theme.SignalBlue
import com.example.seismofeed.ui.theme.StationBlue
import com.example.seismofeed.ui.theme.StationWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeedScreen(
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    onOpen: (String) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    selectedId: String? = null,
    showHighlight: Boolean = true,
) {
    val refresh = { onEvent(FeedEvent.Refresh) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = refresh, enabled = !state.loading && !state.refreshing) {
                        Icon(painterResource(R.drawable.ic_refresh), stringResource(R.string.refresh))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { insets ->
        Box(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentAlignment = Alignment.TopCenter,
        ) {
            PullToRefreshBox(
                isRefreshing = state.refreshing,
                onRefresh = refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                ) {
                    item { FeedHeader() }
                    state.error?.let { error ->
                        if (state.hasCachedEvents) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                                        .semantics { liveRegion = LiveRegionMode.Polite },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            stringResource(R.string.cached_events),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(errorMessage(error), style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                    if (showHighlight) {
                        state.summary.strongest?.let { strongest ->
                            item(key = "daily-highlight") {
                                StrongestEvent(
                                    earthquake = strongest,
                                    onClick = { onOpen(strongest.id) },
                                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                                )
                            }
                        }
                    }
                    item {
                        FeedFilters(
                            strongOnly = state.strongOnly,
                            count = state.earthquakes.size.takeIf {
                                !state.loading && (state.hasCachedEvents || state.error == null)
                            },
                            onFilter = { onEvent(FeedEvent.Filter(it)) },
                        )
                    }

                    when {
                        state.loading -> item {
                            val label = stringResource(R.string.loading)
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(36.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(Modifier.semantics { contentDescription = label })
                            }
                        }
                        state.error != null && !state.hasCachedEvents -> item {
                            EmptyMessage(errorMessage(state.error)) {
                                TextButton(onClick = refresh) { Text(stringResource(R.string.retry)) }
                            }
                        }
                        state.earthquakes.isEmpty() -> item {
                            EmptyMessage(
                                stringResource(
                                    if (state.strongOnly) R.string.empty_filter else R.string.empty_feed,
                                ),
                            )
                        }
                        else -> items(state.earthquakes, key = { it.id }) { earthquake ->
                            EarthquakeRow(
                                earthquake = earthquake,
                                isSelected = earthquake.id == selectedId,
                                onClick = { onOpen(earthquake.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedHeader() {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        shape = RoundedCornerShape(24.dp),
        color = StationBlue,
        contentColor = StationWhite,
    ) {
        BoxWithConstraints(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
            val showTrace = maxWidth >= 290.dp && LocalDensity.current.fontScale < 1.5f
            HeaderContent(showTrace)
        }
    }
}

@Composable
private fun HeaderContent(showTrace: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                stringResource(R.string.source_usgs),
                style = MaterialTheme.typography.labelLarge,
                color = SignalBlue,
            )
            Text(
                stringResource(R.string.feed_title),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(R.string.feed_caption), style = MaterialTheme.typography.bodyMedium)
        }
        if (showTrace) SignalTrace(SignalBlue, Modifier.fillMaxWidth(0.28f).height(72.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeedFilters(strongOnly: Boolean, count: Int?, onFilter: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 9.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.events),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            if (count != null) {
                Text(
                    stringResource(R.string.event_count, count),
                    style = ReadingStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !strongOnly,
                onClick = { onFilter(false) },
                label = { Text(stringResource(R.string.all_events)) },
            )
            FilterChip(
                selected = strongOnly,
                onClick = { onFilter(true) },
                label = { Text(stringResource(R.string.strong_events)) },
            )
        }
    }
}

@Composable
private fun EarthquakeRow(earthquake: Earthquake, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var highlighted by remember { mutableStateOf(false) }
    LaunchedEffect(isSelected) { highlighted = isSelected }
    val rowColor by animateColorAsState(
        targetValue = if (highlighted) colors.surfaceVariant else colors.surface,
        label = "Earthquake selection",
    )
    val magnitude = earthquake.magnitude
    val strong = magnitude != null && magnitude >= STRONG_MAGNITUDE
    val reading = magnitude?.let { formatReading(R.string.decimal_reading, it) }
        ?: stringResource(R.string.unknown_reading)
    val accessibleReading = stringResource(R.string.magnitude_description, reading)

    Column {
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().semantics { if (isSelected) selected = true },
            color = rowColor,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (strong) colors.tertiaryContainer else colors.primaryContainer,
                    contentColor = if (strong) colors.onTertiaryContainer else colors.onPrimaryContainer,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Box(
                        modifier = Modifier.widthIn(min = 58.dp).padding(horizontal = 8.dp, vertical = 11.dp)
                            .semantics { contentDescription = accessibleReading },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(reading, style = ReadingStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        earthquake.place ?: stringResource(R.string.unknown_place),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        earthquakeDate(earthquake.timeMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = colors.outline)
            }
        }
        HorizontalDivider(color = colors.outlineVariant)
    }
}
