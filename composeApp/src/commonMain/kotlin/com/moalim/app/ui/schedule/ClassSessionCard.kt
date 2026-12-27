package com.moalim.app.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.ui.theme.MoallemTheme

@Composable
fun ClassSessionCard(
    session: ClassSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gradeColor = session.grade.accentColor()
    val statusColors = statusBadgeColors(session.status, isDark = MoallemTheme.colors.isDark)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(
            width = if (session.status == ClassSessionStatus.LIVE) 1.5.dp else 1.dp,
            color = if (session.status == ClassSessionStatus.LIVE) {
                MoallemTheme.colors.livePillContent.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Vertical grade color indicator bar
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(gradeColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = session.groupName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = session.grade.arabicLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = gradeColor,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        session.type.arabicLabel?.let { typeLabel ->
                            val typeColors = typeBadgeColors(session.type, isDark = MoallemTheme.colors.isDark)
                            SessionBadge(
                                label = typeLabel,
                                containerColor = typeColors.first,
                                contentColor = typeColors.second,
                                showPulseDot = false,
                            )
                        }
                        SessionBadge(
                            label = session.status.arabicLabel,
                            containerColor = statusColors.first,
                            contentColor = statusColors.second,
                            showPulseDot = session.status == ClassSessionStatus.LIVE,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = session.timeRangeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${session.studentCount} طالب",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                val secondaryNote = session.cancellationReason ?: session.topicNote
                if (!secondaryNote.isNullOrBlank()) {
                    Text(
                        text = secondaryNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (session.cancellationReason != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun SessionBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
    showPulseDot: Boolean,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (showPulseDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(contentColor),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

fun statusBadgeColors(
    status: ClassSessionStatus,
    isDark: Boolean,
): Pair<Color, Color> = when (status) {
    ClassSessionStatus.LIVE -> if (isDark) {
        Color(0xFF064E3B) to Color(0xFF6EE7B7)
    } else {
        Color(0xFFDCFCE7) to Color(0xFF166534)
    }

    ClassSessionStatus.UPCOMING -> if (isDark) {
        Color(0xFF1E3A5F) to Color(0xFF93C5FD)
    } else {
        Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
    }

    ClassSessionStatus.COMPLETED -> if (isDark) {
        Color(0xFF1E293B) to Color(0xFFCBD5E1)
    } else {
        Color(0xFFE2E8F0) to Color(0xFF334155)
    }

    ClassSessionStatus.MISSED -> if (isDark) {
        Color(0xFF451A03) to Color(0xFFFCD34D)
    } else {
        Color(0xFFFEF3C7) to Color(0xFF92400E)
    }

    ClassSessionStatus.CANCELLED -> if (isDark) {
        Color(0xFF450A0A) to Color(0xFFFECACA)
    } else {
        Color(0xFFFEE2E2) to Color(0xFF991B1B)
    }
}

fun typeBadgeColors(
    type: ClassSessionType,
    isDark: Boolean,
): Pair<Color, Color> = when (type) {
    ClassSessionType.EXCEPTIONAL -> if (isDark) {
        Color(0xFF3B1D5E) to Color(0xFFD8B4FE)
    } else {
        Color(0xFFF3E8FF) to Color(0xFF6B21A8)
    }

    ClassSessionType.MAKEUP -> if (isDark) {
        Color(0xFF164E63) to Color(0xFF67E8F9)
    } else {
        Color(0xFFCFFAFE) to Color(0xFF155E75)
    }

    ClassSessionType.REGULAR -> Color.Transparent to Color.Transparent
}
