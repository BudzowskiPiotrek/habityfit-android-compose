package com.piodev.habityfit.features.workout.presentation.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piodev.habityfit.features.workout.presentation.viewmodel.SetEditViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessAlarms
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.features.workout.presentation.ui.componets.SetEditorHeader
import com.piodev.habityfit.features.workout.presentation.ui.componets.SetEditorRow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.piodev.habityfit.R
import com.piodev.habityfit.core.componets.BorderedText
import com.piodev.habityfit.core.componets.TextHelp
import com.piodev.habityfit.features.exercises.presentation.ui.componets.ExerciseDetailOverlay
import com.piodev.habityfit.features.exercises.presentation.ui.componets.ExercisePatternViewer
import com.piodev.habityfit.features.workout.presentation.state.SetEvent
import com.piodev.habityfit.features.workout.presentation.ui.componets.RestTimerOverlay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetEditScreen(
    exerciseId: String,
    onBack: () -> Unit,
    viewModel: SetEditViewModel = hiltViewModel()
) {
    val sets by viewModel.setsState.collectAsStateWithLifecycle()
    val timerValue by viewModel.timerValue.collectAsStateWithLifecycle()
    val restSecond by viewModel.restSeconds.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val exercise by viewModel.exercise.collectAsStateWithLifecycle()
    val exerciseSeries by viewModel.exerciseSeries.collectAsStateWithLifecycle()
    var showExerciseDetail by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = showExerciseDetail) { showExerciseDetail = false }

    LaunchedEffect(exerciseId) {
        viewModel.loadSets(exerciseId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.height(60.dp),
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = exercise?.name
                                ?: stringResource(R.string.workout_edit_sets_title_text),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }, actions = {
                    IconButton(
                        onClick = { viewModel.onEvent(SetEvent.OnStartTimer(exerciseId)) },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessAlarms,
                            contentDescription = null
                        )
                    }

                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
                .padding(
                    top = padding.calculateTopPadding(),
                    bottom = 10.dp
                ),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                if (timerValue > 0) {
                    RestTimerOverlay(
                        timeLeft = timerValue,
                        onDismiss = { viewModel.cancelTimer() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    ExercisePatternViewer(
                        imageUrl = exercise?.imageUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f)
                            .alpha(0.9f),
                        onClick = if (exercise != null) {
                            { showExerciseDetail = true }
                        } else {
                            null
                        }
                    )
                }
            }
            item {
                TextHelp(
                    text = stringResource(
                        if (timerValue > 0) {
                            R.string.workout_set_edit_timer_helper_text
                        } else {
                            R.string.workout_set_edit_helper_text
                        }
                    )
                )
            }
            item {
                Spacer(modifier = Modifier.height(5.dp))
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 0.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.workout_edit_sets_section_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (restSecond > 0) {
                        BorderedText(
                            text = stringResource(
                                R.string.workout_set_edit_rest_seconds_text,
                                restSecond
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            item {
                SetEditorHeader()
            }
            items(sets, key = { it.id }) { set ->
                SetEditorRow(
                    set = set,
                    onEvent = viewModel::onEvent
                )
            }
        }
    }
    if (showExerciseDetail && exercise != null) {
        ExerciseDetailOverlay(
            exercise = exercise!!,
            series = exerciseSeries,
            onClose = { showExerciseDetail = false }
        )
    }
}
