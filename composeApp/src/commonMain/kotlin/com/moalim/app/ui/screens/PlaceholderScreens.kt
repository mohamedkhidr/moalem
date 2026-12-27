package com.moalim.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.theme.MoallemTheme

@Composable
fun SchedulePlaceholderScreen() {
    val gradeOptions = remember {
        listOf("الكل", "الأول الثانوي", "الثاني الثانوي", "الثالث الثانوي")
    }
    var selectedGrade by remember { mutableStateOf(gradeOptions.first()) }

    PlaceholderContainer(
        title = "الجدول والحصص",
        subtitle = "لوحة الجدول الأسبوعي وقائمة الحصص اليومية جاهزة للبناء في الإصدار القادم.",
    ) {
        MoallemDropdown(
            label = "تصفية حسب الصف الدراسي",
            options = gradeOptions,
            selectedOption = selectedGrade,
            optionLabel = { it },
            onOptionSelected = { selectedGrade = it },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "ألوان الصفوف الدراسية",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GradeAccentChip(
                label = "الأول الثانوي",
                color = MoallemTheme.colors.gradeOne,
                modifier = Modifier.weight(1f),
            )
            GradeAccentChip(
                label = "الثاني الثانوي",
                color = MoallemTheme.colors.gradeTwo,
                modifier = Modifier.weight(1f),
            )
            GradeAccentChip(
                label = "الثالث الثانوي",
                color = MoallemTheme.colors.gradeThree,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun GroupsPlaceholderScreen() {
    PlaceholderContainer(
        title = "المجموعات",
        subtitle = "دليل المجموعات وتفاصيل الحصص والاشتراك الشهري.",
    )
}

@Composable
fun StudentsPlaceholderScreen() {
    PlaceholderContainer(
        title = "الطلاب",
        subtitle = "إدارة ملفات الطلاب وبطاقات الحضور السريع (QR).",
    )
}

@Composable
fun PaymentsPlaceholderScreen() {
    PlaceholderContainer(
        title = "المالية",
        subtitle = "متابعة الاشتراكات الشهرية والمدفوعات والمتأخرات.",
    )
}

@Composable
fun StatisticsPlaceholderScreen() {
    PlaceholderContainer(
        title = "الإحصائيات",
        subtitle = "مؤشرات الحضور والإيرادات ومعدل إتمام الحصص.",
    )
}

@Composable
fun SettingsPlaceholderScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    teacherBadgeText: String? = null,
    onSignOut: (() -> Unit)? = null,
) {
    PlaceholderContainer(
        title = "الإعدادات",
        subtitle = teacherBadgeText ?: "ملف المعلم وتفضيلات المظهر والتنبيهات.",
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "الوضع الداكن",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isDarkTheme) "مُفعّل (الوضع الافتراضي)" else "الوضع الفاتح مُفعّل",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleTheme() },
                )
            }
        }

        if (onSignOut != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "تسجيل الخروج",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun PlaceholderContainer(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        content()
    }
}

@Composable
private fun GradeAccentChip(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
