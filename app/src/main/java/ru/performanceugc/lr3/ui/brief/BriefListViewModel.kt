package ru.performanceugc.lr3.ui.brief

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.performanceugc.lr3.data.BriefPreferences
import ru.performanceugc.lr3.data.BriefRepository

@HiltViewModel
class BriefListViewModel @Inject constructor(
    private val repository: BriefRepository,
    private val preferences: BriefPreferences,
) : ViewModel() {
    private val readAttempt = MutableStateFlow(0)
    private val writeError = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state = readAttempt.flatMapLatest {
        combine(repository.briefs, preferences.sortByBudget) { briefs, byBudget ->
            BriefListUiState(
                briefs = if (byBudget) briefs.sortedBy { it.budget } else briefs,
                sortByBudget = byBudget,
                isLoading = false,
            )
        }.onStart {
            emit(BriefListUiState())
        }.catch {
            emit(BriefListUiState(isLoading = false, readFailed = true))
        }
    }.combine(writeError) { list, error -> list.copy(writeError = error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BriefListUiState())

    fun retry() {
        readAttempt.update { it + 1 }
    }

    fun sortByBudget(enabled: Boolean) {
        write("Не удалось сохранить сортировку. Попробуй ещё раз.") {
            preferences.setSortByBudget(enabled)
        }
    }

    fun delete(id: String) {
        write("Не удалось удалить бриф. Попробуй ещё раз.") {
            repository.deleteBrief(id)
        }
    }

    private fun write(errorMessage: String, action: suspend () -> Unit) {
        viewModelScope.launch {
            writeError.value = null
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                writeError.value = errorMessage
            }
        }
    }
}
