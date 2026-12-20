package com.unitbv.fmi.fitnessapp.ui.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.unitbv.fmi.fitnessapp.data.remote.Quote
import com.unitbv.fmi.fitnessapp.data.repository.WorkoutRepository
import com.unitbv.fmi.fitnessapp.data.repository.safeCall
import com.unitbv.fmi.fitnessapp.models.Workout
import com.unitbv.fmi.fitnessapp.ui.common.appContainer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class WorkoutsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val today: LocalDate = LocalDate.now(),
    val workouts: List<Workout> = emptyList(),
    val quote: Quote? = null
) {
    val completedCount get() = workouts.count { it.completed }
}

sealed interface WorkoutsEvent {
    data class ShowMessage(val message: String) : WorkoutsEvent
}

class WorkoutsViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val quote = MutableStateFlow<Quote?>(null)

    val uiState: StateFlow<WorkoutsUiState> = combine(
        repository.observeWorkouts(), isRefreshing, quote
    ) { workouts, refreshing, quote ->
        WorkoutsUiState(isLoading = false, isRefreshing = refreshing, workouts = workouts, quote = quote)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutsUiState())

    private val _events = Channel<WorkoutsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        refresh(force = false)
        viewModelScope.launch { quote.value = repository.quoteOfTheDay() }
    }

    fun onRefresh() = refresh(force = true)

    private fun refresh(force: Boolean) {
        viewModelScope.launch {
            isRefreshing.value = true
            repository.refresh(force)
                .onSuccess { generated -> if (generated) _events.send(WorkoutsEvent.ShowMessage("Antrenament nou generat!")) }
                .onFailure { _events.send(WorkoutsEvent.ShowMessage("Nu s-au putut prelua exercițiile. Se afișează cele salvate.")) }
            isRefreshing.value = false
        }
    }

    fun onToggleCompleted(workout: Workout) {
        viewModelScope.launch { safeCall { repository.setCompleted(workout, !workout.completed) } }
    }

    fun onDelete(workout: Workout) {
        viewModelScope.launch { safeCall { repository.delete(workout) } }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { WorkoutsViewModel(appContainer().workoutRepository) }
        }
    }
}
