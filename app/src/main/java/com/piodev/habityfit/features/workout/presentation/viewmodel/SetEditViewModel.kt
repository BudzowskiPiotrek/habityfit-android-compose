package com.piodev.habityfit.features.workout.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.piodev.data.model.Exercise
import com.piodev.habityfit.core.config.LimitsConfig.MAX_SET_REPS
import com.piodev.habityfit.core.config.LimitsConfig.MAX_SET_RPE
import com.piodev.habityfit.core.config.LimitsConfig.MAX_SET_WEIGHT
import com.piodev.habityfit.core.util.normalizeDouble
import com.piodev.habityfit.core.util.normalizeInt
import com.piodev.data.model.ExerciseSet
import com.piodev.habityfit.features.graphics.domain.model.ExerciseProgressSeries
import com.piodev.habityfit.features.graphics.domain.repository.GraphicsRepository
import com.piodev.habityfit.features.workout.domain.repository.WorkoutRepository
import com.piodev.habityfit.features.workout.presentation.state.SetEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetEditViewModel @Inject constructor(
    private val repository: WorkoutRepository,
    private val graphicsRepository: GraphicsRepository
) : ViewModel() {
    ////////////////////////////////////////////////////////////////////////////////////////////////
    // INIT ESTADO Y EVENTOS DE FORMULARIO
    ////////////////////////////////////////////////////////////////////////////////////////////////
    private var currentWorkoutExerciseId: String? = null
    private var restSecondsForExercise: Int = 0

    // mutable state flows to hold the current state of the sets, exercise, and timer
    private val _setsState = MutableStateFlow<List<ExerciseSet>>(emptyList())
    private val _exerciseSeries = MutableStateFlow<ExerciseProgressSeries?>(null)
    private val _exercise = MutableStateFlow<Exercise?>(null)
    private val _timerValue = MutableStateFlow(0)
    private var _restSeconds = MutableStateFlow(0)

    // public state flows to expose the current state to the UI
    val setsState = _setsState.asStateFlow()
    val timerValue = _timerValue.asStateFlow()
    val restSeconds = _restSeconds.asStateFlow()
    val exercise = _exercise.asStateFlow()
    val exerciseSeries = _exerciseSeries.asStateFlow()

    // job to manage the timer coroutine
    private var timerJob: Job? = null
    private val updateJobs = mutableMapOf<String, Job>()

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // EVENTOS
    ////////////////////////////////////////////////////////////////////////////////////////////////
    fun onEvent(event: SetEvent) {
        when (event) {
            is SetEvent.OnWeightChanged -> handleWeight(event)
            is SetEvent.OnRepsChanged -> handleReps(event)
            is SetEvent.OnRpeChanged -> handleRpe(event)
            is SetEvent.OnCompletedChanged -> handleCompleted(event)
            is SetEvent.OnStartTimer -> startTimer()
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // VALIDACIONES
    ////////////////////////////////////////////////////////////////////////////////////////////////
    private fun handleWeight(event: SetEvent.OnWeightChanged) {
        val value = event.value
        if (value.isEmpty()) {
            updateSet(event.id) { it.copy(weight = null) }
            return
        }
        if (!value.matches(Regex("""^\d*\.?\d*$"""))) return
        val parsed = value.toDoubleOrNull() ?: return
        var normalizer = normalizeDouble(parsed.toString(), max = MAX_SET_WEIGHT).toDouble()
        updateSet(event.id) { it.copy(weight = normalizer) }
    }

    private fun handleReps(event: SetEvent.OnRepsChanged) {
        val value = event.value
        if (!value.all { it.isDigit() }) return
        val parsed = value.toIntOrNull() ?: return
        var normalizer = normalizeInt(parsed.toString(), max = MAX_SET_REPS).toInt()
        updateSet(event.id) { it.copy(reps = normalizer) }
    }

    private fun handleRpe(event: SetEvent.OnRpeChanged) {
        val value = event.value
        if (value.isEmpty()) {
            updateSet(event.id) { it.copy(rpe = null) }
            return
        }
        if (!value.matches(Regex("""^\d*\.?\d*$"""))) return
        val parsed = value.toDoubleOrNull() ?: return
        var normalizer = normalizeDouble(parsed.toString(), max = MAX_SET_RPE).toDouble()
        updateSet(event.id) { it.copy(rpe = normalizer) }
    }

    private fun handleCompleted(event: SetEvent.OnCompletedChanged) {
        updateSet(event.id) { it.copy(completed = event.completed) }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // TIMER
    ////////////////////////////////////////////////////////////////////////////////////////////////
    private fun startTimer() {
        if (restSecondsForExercise <= 0) return
        _timerValue.value = restSecondsForExercise
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerValue.value > 0) {
                delay(1000)
                _timerValue.value -= 1
            }
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        _timerValue.value = 0
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // UPDATE LOCAL + DEBOUNCE
    ////////////////////////////////////////////////////////////////////////////////////////////////
    private fun updateSet(
        setId: String,
        update: (ExerciseSet) -> ExerciseSet
    ) {
        val current = _setsState.value.toMutableList()
        val index = current.indexOfFirst { it.id == setId }
        if (index == -1) return
        val updated = update(current[index])
        current[index] = updated
        _setsState.value = current
        debounceUpdate(updated)
    }

    private fun debounceUpdate(set: ExerciseSet) {
        val exerciseId = currentWorkoutExerciseId ?: return
        updateJobs[set.id]?.cancel()
        updateJobs[set.id] = viewModelScope.launch {
            delay(300)
            repository.updateSet(exerciseId, set)
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LOAD
    ////////////////////////////////////////////////////////////////////////////////////////////////
    fun loadSets(workoutExerciseId: String) {
        currentWorkoutExerciseId = workoutExerciseId
        viewModelScope.launch {
            _restSeconds.value = repository.getRestSecondsForExercise(workoutExerciseId)
            restSecondsForExercise = repository.getRestSecondsForExercise(workoutExerciseId)
            val exercise = repository.getExerciseByWorkoutExerciseId(workoutExerciseId)
            _exercise.value = exercise
            _exerciseSeries.value = null
            exercise?.let {
                viewModelScope.launch {
                    graphicsRepository.getProgressSeriesForExercise(it.id)
                        .collect { series -> _exerciseSeries.value = series }
                }
            }
            repository.getSetsForExercise(workoutExerciseId)
                .collect { sets ->
                    _setsState.value = sets
                }
        }
    }
}