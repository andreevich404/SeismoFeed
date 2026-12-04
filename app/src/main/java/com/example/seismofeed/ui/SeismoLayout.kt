package com.example.seismofeed.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun SeismoLayout(
    showingDetails: Boolean,
    feed: @Composable (showHighlight: Boolean) -> Unit,
    details: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Each pane needs room for its header, controls, and readable text.
        val showBothPanes = maxWidth >= 760.dp && maxHeight >= 480.dp
        if (showBothPanes) {
            Row(Modifier.widthIn(max = 1040.dp).fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()) { feed(false) }
                VerticalDivider(Modifier.padding(vertical = 16.dp))
                Box(Modifier.weight(1f).fillMaxHeight()) { details() }
            }
        } else {
            Box(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                if (showingDetails) details() else feed(true)
            }
        }
    }
}
