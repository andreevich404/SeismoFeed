package com.example.seismofeed.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.seismofeed.R
import com.example.seismofeed.domain.Earthquake
import com.example.seismofeed.ui.theme.ReadingStyle

@Composable
internal fun SummaryPane(state: FeedUiState, onOpen: (String) -> Unit) {
    val summary = state.summary
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(R.string.daily_summary),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        if (summary.total == 0) {
            Text(
                stringResource(if (state.loading || state.error != null) R.string.summary_unavailable else R.string.empty_feed),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            summary.strongest?.let { event ->
                StrongestEvent(event, onClick = { onOpen(event.id) }, modifier = Modifier.fillMaxWidth())
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(stringResource(R.string.magnitude_breakdown), style = MaterialTheme.typography.titleMedium)
                    SummaryBar(stringResource(R.string.below_strong), summary.belowStrong, summary.total)
                    SummaryBar(stringResource(R.string.strong_range), summary.strong, summary.total)
                    SummaryBar(stringResource(R.string.above_five), summary.aboveFive, summary.total)
                    if (summary.unknown > 0) {
                        SummaryBar(stringResource(R.string.unknown_magnitude), summary.unknown, summary.total)
                    }
                }
            }
        }
    }
}

@Composable
internal fun StrongestEvent(earthquake: Earthquake, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val magnitude = earthquake.magnitude?.let { formatReading(R.string.decimal_reading, it) }
                ?: stringResource(R.string.unknown_reading)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.strongest_event), style = MaterialTheme.typography.labelLarge)
                Text(
                    earthquake.place ?: stringResource(R.string.unknown_place),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(magnitude, style = ReadingStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize))
            Icon(painterResource(R.drawable.ic_chevron), contentDescription = null)
        }
    }
}

@Composable
private fun SummaryBar(label: String, count: Int, total: Int) {
    val colors = MaterialTheme.colorScheme
    val fraction by animateFloatAsState(
        targetValue = count.toFloat() / total,
        animationSpec = tween(durationMillis = 220),
        label = "Magnitude range",
    )
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.event_count, count), style = MaterialTheme.typography.labelLarge)
        }
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)).background(colors.surfaceVariant)) {
            Box(Modifier.fillMaxWidth(fraction).height(6.dp).background(colors.primary))
        }
    }
}
