package com.example.seismofeed.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.seismofeed.R
import com.example.seismofeed.domain.RefreshResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AppLocale = Locale.forLanguageTag("ru-RU")

@Composable
internal fun earthquakeDate(timeMillis: Long): String = remember(timeMillis) {
    SimpleDateFormat("d MMM, HH:mm", AppLocale).format(Date(timeMillis))
}

@Composable
internal fun formatReading(@StringRes format: Int, value: Double): String =
    String.format(AppLocale, stringResource(format), value)

@Composable
internal fun errorMessage(error: RefreshResult.Failure): String = stringResource(
    when (error) {
        RefreshResult.Failure.Network -> R.string.error_network
        RefreshResult.Failure.Server -> R.string.error_server
        RefreshResult.Failure.Storage -> R.string.error_storage
    },
)

@Composable
internal fun EmptyMessage(
    text: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        action()
    }
}

@Composable
internal fun SignalTrace(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val trace = Path().apply {
            moveTo(0f, size.height * .58f)
            lineTo(size.width * .27f, size.height * .58f)
            lineTo(size.width * .38f, size.height * .41f)
            lineTo(size.width * .47f, size.height * .74f)
            lineTo(size.width * .59f, size.height * .13f)
            lineTo(size.width * .67f, size.height * .88f)
            lineTo(size.width * .79f, size.height * .51f)
            lineTo(size.width * .86f, size.height * .58f)
            lineTo(size.width, size.height * .58f)
        }
        drawPath(trace, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
