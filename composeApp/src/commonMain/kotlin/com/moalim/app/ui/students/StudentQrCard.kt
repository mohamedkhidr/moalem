package com.moalim.app.ui.students

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.schedule.accentColor
import com.moalim.app.ui.theme.MoallemTheme

@Composable
fun StudentQrCard(
    studentName: String,
    grade: SecondaryGrade,
    groupName: String,
    scheduleSummary: String?,
    monthlyFeeEgp: Int,
    qrCode: String,
    modifier: Modifier = Modifier,
) {
    val gradeColor = grade.accentColor()
    val displayStudentName = studentName.trim().ifEmpty { "اسم الطالب سيظهر هنا" }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, gradeColor.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(gradeColor),
            )

            Text(
                text = "بطاقة الطالب • مُعلّم",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(164.dp),
            ) {
                DeterministicQrMatrix(
                    payload = qrCode,
                    modifier = Modifier
                        .size(164.dp)
                        .padding(14.dp),
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MoallemTheme.colors.surfaceContainerLow,
            ) {
                Text(
                    text = qrCode,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            Text(
                text = displayStudentName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = grade.arabicLabel,
                style = MaterialTheme.typography.labelLarge,
                color = gradeColor,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "المجموعة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = groupName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (!scheduleSummary.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "المواعيد",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = scheduleSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "الاشتراك الشهري",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$monthlyFeeEgp ج.م",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeterministicQrMatrix(
    payload: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val grid = 13
        val cellSize = size.minDimension / grid
        val ink = Color(0xFF0F172A)
        val seed = payload.fold(17) { acc, ch -> acc * 31 + ch.code }

        fun drawCell(r: Int, c: Int) {
            drawRect(
                color = ink,
                topLeft = Offset(c * cellSize, r * cellSize),
                size = Size(cellSize, cellSize),
            )
        }

        fun isFinder(r: Int, c: Int): Boolean {
            val topLeft = r < 4 && c < 4
            val topRight = r < 4 && c >= grid - 4
            val bottomLeft = r >= grid - 4 && c < 4
            return topLeft || topRight || bottomLeft
        }

        fun drawFinder(startR: Int, startC: Int) {
            for (r in 0..2) {
                for (c in 0..2) {
                    val border = r == 0 || r == 2 || c == 0 || c == 2
                    val center = r == 1 && c == 1
                    if (border || center) drawCell(startR + r, startC + c)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, grid - 3)
        drawFinder(grid - 3, 0)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                if (!isFinder(r, c)) {
                    val bit = ((seed xor (r * 73 + c * 151)) and 1) == 0
                    if (bit) drawCell(r, c)
                }
            }
        }
    }
}
