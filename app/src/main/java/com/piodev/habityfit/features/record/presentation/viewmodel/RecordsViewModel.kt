package com.piodev.habityfit.features.record.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.piodev.data.model.Exercise
import com.piodev.data.model.RecordSlot
import com.piodev.data.model.User
import com.piodev.data.model.WorkoutSession
import com.piodev.habityfit.core.config.LimitsConfig
import com.piodev.habityfit.core.util.normalizeForSearch
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.exercises.domain.repository.ExerciseRepository
import com.piodev.habityfit.features.workout.domain.repository.WorkoutRepository
import com.piodev.habityfit.features.record.data.mapper.toRecordStatsByExercise
import com.piodev.habityfit.features.record.domain.repository.RecordRepository
import com.piodev.habityfit.features.record.presentation.state.RecordSlotUi
import com.piodev.habityfit.features.record.presentation.state.RecordsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val recordRepository: RecordRepository,
    private val exerciseRepository: ExerciseRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    var state by mutableStateOf(RecordsState())
        private set

    private val query = MutableStateFlow("")
    private val selectedSlotIndex = MutableStateFlow<Int?>(null)

    init {
        observeRecords()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeRecords() {
        viewModelScope.launch {
            val userFlow = authRepository.getCurrentUser()
            val slotsWithUser = userFlow.flatMapLatest { user ->
                if (user == null) {
                    flowOf<Pair<User?, List<RecordSlot>>>(null to emptyList())
                } else {
                    recordRepository.observeSlots(user.id)
                        .map { slots -> Pair<User?, List<RecordSlot>>(user, slots) }
                }
            }
            val sessions = userFlow.flatMapLatest { user ->
                if (user == null) flowOf(emptyList<WorkoutSession>())
                else workoutRepository.getSessions(user.id)
            }

            combine(
                slotsWithUser,
                exerciseRepository.getExercises(),
                sessions,
                query,
                selectedSlotIndex
            ) { (_, slots), exercises, workoutSessions, queryText, selectedIndex ->
                val exerciseById = exercises.associateBy { it.id }
                val statsByExercise = workoutSessions.toRecordStatsByExercise()
                val uiSlots = (0 until LimitsConfig.MAX_RECORD_SLOTS).map { index ->
                    val slot = slots.find { it.slotIndex == index }
                    RecordSlotUi(
                        slotIndex = index,
                        exercise = slot?.let { exerciseById[it.exerciseId] },
                        stats = slot?.let { statsByExercise[it.exerciseId] }
                    )
                }

                val excludedIds = slots
                    .filter { it.slotIndex != selectedIndex }
                    .map { it.exerciseId }
                    .toSet()
                val tokens = queryText.split(" ")
                    .filter { it.isNotBlank() }
                    .map { it.normalizeForSearch() }
                val results = if (tokens.isEmpty()) {
                    emptyList()
                } else {
                    exercises.filter { exercise ->
                        exercise.id !in excludedIds && tokens.all { token ->
                            exercise.name.normalizeForSearch().contains(token)
                        }
                    }
                }

                RecordsState(
                    slots = uiSlots,
                    query = queryText,
                    searchResults = results,
                    isSearching = false,
                    selectedSlotIndex = selectedIndex
                )
            }.collect { newState ->
                state = newState
            }
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onSlotClick(slotIndex: Int) {
        query.value = ""
        selectedSlotIndex.value = slotIndex
    }

    fun onDismissPicker() {
        selectedSlotIndex.value = null
    }

    fun onExerciseSelected(exercise: Exercise) {
        val slotIndex = selectedSlotIndex.value ?: return
        viewModelScope.launch {
            val userId = authRepository.getCurrentUser().first()?.id
            if (userId != null) {
                recordRepository.assignExercise(userId, slotIndex, exercise.id)
            }
            selectedSlotIndex.value = null
        }
    }
}
