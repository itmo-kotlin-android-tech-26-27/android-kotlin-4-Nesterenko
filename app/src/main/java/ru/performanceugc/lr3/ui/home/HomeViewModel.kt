package ru.performanceugc.lr3.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.performanceugc.lr3.data.BriefRepository

@HiltViewModel
class HomeViewModel @Inject constructor(repository: BriefRepository) : ViewModel() {
    val latestBrief = repository.briefs
        .map { it.firstOrNull() }
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
