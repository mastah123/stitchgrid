package com.example.stitchgrid.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.PatternStats
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.capabilities
import com.example.stitchgrid.ui.durationText
import com.example.stitchgrid.ui.formatDateTime
import com.example.stitchgrid.ui.labelRes
import com.example.stitchgrid.ui.progressText
import com.example.stitchgrid.ui.sizeText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternDetailsScreen(
    viewModel: PatternDetailsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val title = (state as? DetailsUiState.Loaded)?.summary?.name.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = state) {
                DetailsUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                DetailsUiState.NotFound -> CenteredMessage(stringResource(R.string.details_not_found))
                DetailsUiState.Failed -> CenteredMessage(stringResource(R.string.load_error))
                is DetailsUiState.Loaded -> DetailsContent(current.summary)
            }
        }
    }
}

@Composable
private fun BoxScope.CenteredMessage(text: String) {
    Text(
        text = text,
        modifier = Modifier.align(Alignment.Center).padding(32.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun DetailsContent(summary: PatternSummary) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DetailRow(stringResource(R.string.details_craft), stringResource(summary.craftType.labelRes()))
        DetailRow(stringResource(R.string.details_size), summary.sizeText())
        if (summary.craftType.capabilities().tracking) {
            DetailRow(stringResource(R.string.details_stitches), summary.stitchCount.toString())
            DetailRow(stringResource(R.string.details_progress), summary.progressText())
            val stats = PatternStats.of(summary.trackedMillis, summary.doneCount, summary.stitchCount)
            DetailRow(stringResource(R.string.details_time), durationText(stats.trackedMillis))
            stats.stitchesPerHour?.let {
                DetailRow(stringResource(R.string.details_speed), stringResource(R.string.details_speed_value, it))
            }
            stats.remainingMillis?.let {
                DetailRow(stringResource(R.string.details_remaining), durationText(it))
            }
            if (stats.stitchesPerHour == null && summary.stitchCount > summary.doneCount) {
                Text(
                    text = stringResource(R.string.details_stats_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        DetailRow(stringResource(R.string.details_created), formatDateTime(summary.createdAt))
        DetailRow(stringResource(R.string.details_updated), formatDateTime(summary.updatedAt))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
