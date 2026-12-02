package ru.performanceugc.lr3.ui.brief

import ru.performanceugc.lr3.domain.model.Brief

data class BriefListUiState(
    val briefs: List<Brief> = emptyList(),
    val sortByBudget: Boolean = false,
    val isLoading: Boolean = true,
    val readFailed: Boolean = false,
    val writeError: String? = null,
)
