package com.piodev.habityfit.features.rm.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.piodev.habityfit.features.rm.presentation.viewmodel.RMViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.text.style.TextAlign
import com.piodev.habityfit.features.rm.presentation.ui.components.RMInputSelector
import com.piodev.habityfit.features.rm.presentation.ui.components.RMResultItem
import com.piodev.habityfit.features.rm.presentation.ui.components.RMFirstResultItem
import com.piodev.habityfit.core.componets.TextHelp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.res.stringResource
import com.piodev.habityfit.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RMScreen(
    onBack: () -> Unit,
    viewModel: RMViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val primaryResult = state.results.firstOrNull { it.reps == 1 }
    val otherResults = state.results.filter { it.reps != 1 }
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.height(60.dp),
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.rm1_title_text),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 10.dp,
                    )
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
        ) {
            TextHelp(
                text = stringResource(R.string.rm1_input_help_text),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RMInputSelector(
                            label = stringResource(R.string.rm1_weight_lifted_label),
                            value = if (state.weight % 1 == 0.0) state.weight.toInt()
                                .toString() else state.weight.toString(),
                            onIncrement = { viewModel.onWeightChange(state.weight + 2.5) },
                            onDecrement = { viewModel.onWeightChange(state.weight - 2.5) },
                            onValueManualChange = { viewModel.onWeightManualChange(it) }
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        RMInputSelector(
                            label = stringResource(R.string.rm1_repetitions_label),
                            value = state.reps.toString(),
                            onIncrement = { viewModel.onRepsChange(state.reps + 1) },
                            onDecrement = { viewModel.onRepsChange(state.reps - 1) },
                            onValueManualChange = {
                                it.toIntOrNull()?.let { reps -> viewModel.onRepsChange(reps) }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            primaryResult?.let { result ->
                RMFirstResultItem(weight = result.weight)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = stringResource(R.string.rm1_body_text),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                otherResults.chunked(3).forEach { rowResults ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowResults.forEach { result ->
                            RMResultItem(
                                reps = result.reps,
                                weight = result.weight,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        repeat(3 - rowResults.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextHelp(
                text = stringResource(R.string.rm1_results_help_text),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}