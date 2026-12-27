package com.moalim.app.ui.groups

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudyGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GroupsUiState(
    val selectedGrade: SecondaryGrade? = null,
    val groups: List<StudyGroup> = emptyList(),
    val totalGroupCount: Int = 0,
)

class GroupsViewModel(
    private val groupsRepository: GroupsRepository,
) : ViewModel() {
    val groupsSource: StateFlow<List<StudyGroup>> = groupsRepository.groups

    private val _uiState = MutableStateFlow(buildState(selectedGrade = null))
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.value = buildState(selectedGrade = _uiState.value.selectedGrade)
    }

    fun selectGrade(grade: SecondaryGrade?) {
        _uiState.value = buildState(selectedGrade = grade)
    }

    private fun buildState(selectedGrade: SecondaryGrade?): GroupsUiState {
        val all = groupsRepository.groups.value
        val filtered = if (selectedGrade == null) all else all.filter { it.grade == selectedGrade }
        return GroupsUiState(
            selectedGrade = selectedGrade,
            groups = filtered,
            totalGroupCount = all.size,
        )
    }
}
