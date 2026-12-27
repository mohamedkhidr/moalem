package com.moalim.app.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.theme.MoallemTheme

@Composable
fun ScheduleFilterBar(
    selectedGrade: SecondaryGrade?,
    onSelectGrade: (SecondaryGrade?) -> Unit,
    selectedStatus: ClassStatusFilter,
    onSelectStatus: (ClassStatusFilter) -> Unit,
    showGradeFilters: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showGradeFilters) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScheduleChip(
                    label = "الكل",
                    selected = selectedGrade == null,
                    accentDotColor = null,
                    onClick = { onSelectGrade(null) },
                )
                SecondaryGrade.entries.forEach { grade ->
                    ScheduleChip(
                        label = grade.arabicLabel,
                        selected = selectedGrade == grade,
                        accentDotColor = grade.accentColor(),
                        onClick = { onSelectGrade(grade) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClassStatusFilter.entries.forEach { statusFilter ->
                ScheduleChip(
                    label = statusFilter.arabicLabel,
                    selected = selectedStatus == statusFilter,
                    accentDotColor = null,
                    onClick = { onSelectStatus(statusFilter) },
                )
            }
        }
    }
}

@Composable
private fun ScheduleChip(
    label: String,
    selected: Boolean,
    accentDotColor: Color?,
    onClick: () -> Unit,
) {
    val activeColor = accentDotColor ?: MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            activeColor.copy(alpha = if (MoallemTheme.colors.isDark) 0.22f else 0.14f)
        } else {
            MoallemTheme.colors.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) activeColor else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (accentDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentDotColor),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) {
                    if (MoallemTheme.colors.isDark) MaterialTheme.colorScheme.onSurface else activeColor
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SecondaryGrade.accentColor(): Color = when (this) {
    SecondaryGrade.GRADE_ONE -> MoallemTheme.colors.gradeOne
    SecondaryGrade.GRADE_TWO -> MoallemTheme.colors.gradeTwo
    SecondaryGrade.GRADE_THREE -> MoallemTheme.colors.gradeThree
}
