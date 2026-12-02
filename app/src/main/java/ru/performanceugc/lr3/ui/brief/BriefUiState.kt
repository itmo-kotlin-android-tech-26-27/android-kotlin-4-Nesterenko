package ru.performanceugc.lr3.ui.brief

import ru.performanceugc.lr3.domain.model.BriefField
import ru.performanceugc.lr3.domain.model.BriefInput

data class BriefUiState(
    val input: BriefInput = BriefInput(),
    val invalidFields: Set<BriefField> = emptySet(),
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUnavailable: Boolean = false,
    val storageError: String? = null,
    val savedBriefId: String? = null,
)
