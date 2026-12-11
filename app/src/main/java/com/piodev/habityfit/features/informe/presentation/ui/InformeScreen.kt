package com.piodev.habityfit.features.informe.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.piodev.habityfit.R
import com.piodev.habityfit.core.componets.ContentLoading
import com.piodev.habityfit.core.componets.TextHelp
import com.piodev.habityfit.features.informe.presentation.ui.components.InformeSelectorSection
import com.piodev.habityfit.features.informe.presentation.ui.components.InformeSummarySection
import com.piodev.habityfit.features.informe.presentation.ui.components.MuscleGroupSection
import com.piodev.habityfit.features.informe.presentation.viewmodel.InformeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InformeScreen(
    onBack: () -> Unit,
    viewModel: InformeViewModel = hiltViewModel()
) {
    val state = viewModel.state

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
                            text = stringResource(R.string.informe_title_text),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            ContentLoading(innerPadding)
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 10.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            TextHelp(
                text = stringResource(R.string.informe_help_text),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            InformeSelectorSection(
                selected = state.period,
                onSelected = { viewModel.onPeriodChange(it) }
            )

            val summary = state.summary
            if (summary != null) {

                Spacer(modifier = Modifier.height(6.dp))

                InformeSummarySection(summary = summary)

                Spacer(modifier = Modifier.height(6.dp))

                MuscleGroupSection(
                    stats = summary.muscleGroupStats,
                    weeksInPeriod = summary.weeksInPeriod,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}