package com.example.seismofeed.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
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
internal fun DetailsScreen(
    state: DetailsUiState,
    onEvent: (DetailsEvent) -> Unit,
    onBack: () -> Unit,
) {
    val scrollState = rememberSaveable(saver = ScrollState.Saver) { ScrollState(initial = 0) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.event_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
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
            when {
                state.loading -> CircularProgressIndicator(Modifier.padding(36.dp))
                state.earthquake == null -> EmptyMessage(stringResource(R.string.missing_event))
                else -> EarthquakeDetails(
                    earthquake = state.earthquake,
                    coordinatesVisible = state.coordinatesVisible,
                    onToggleCoordinates = { onEvent(DetailsEvent.ToggleCoordinates) },
                    modifier = Modifier.fillMaxWidth().verticalScroll(scrollState)
                        .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun EarthquakeDetails(
    earthquake: Earthquake,
    coordinatesVisible: Boolean,
    onToggleCoordinates: () -> Unit,
    modifier: Modifier,
) {
    val unknown = stringResource(R.string.unknown_reading)

    Column(modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = StationBlue,
            contentColor = StationWhite,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    earthquake.place ?: stringResource(R.string.unknown_place),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() },
                )
                HorizontalDivider(color = StationWhite.copy(alpha = 0.22f))
                Text(stringResource(R.string.magnitude), style = MaterialTheme.typography.labelLarge)
                Text(
                    earthquake.magnitude?.let { formatReading(R.string.decimal_reading, it) } ?: unknown,
                    style = ReadingStyle.copy(fontSize = MaterialTheme.typography.headlineLarge.fontSize),
                    color = SignalBlue,
                )
            }
        }

        Surface(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                DetailRow(
                    stringResource(R.string.depth),
                    earthquake.depthKm?.let { formatReading(R.string.km_reading, it) } ?: unknown,
                )
                HorizontalDivider()
                DetailRow(stringResource(R.string.occurred_at), earthquakeDate(earthquake.timeMillis))
                HorizontalDivider()
                TextButton(onClick = onToggleCoordinates) {
                    Text(
                        stringResource(
                            if (coordinatesVisible) R.string.hide_coordinates else R.string.show_coordinates,
                        ),
                    )
                }
                AnimatedVisibility(
                    visible = coordinatesVisible,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Column {
                        DetailRow(
                            stringResource(R.string.latitude),
                            formatReading(R.string.coordinate_reading, earthquake.latitude),
                        )
                        DetailRow(
                            stringResource(R.string.longitude),
                            formatReading(R.string.coordinate_reading, earthquake.longitude),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.titleMedium)
    }
}
