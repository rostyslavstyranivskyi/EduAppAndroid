package com.eduapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eduapp.data.model.Course
import com.eduapp.data.model.CourseEnrollment
import com.eduapp.data.model.CourseStatus
import com.eduapp.ui.theme.*

// ── Top App Bar ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = EduOnSurface
        )
    )
}

// ── Course Card ───────────────────────────────────────────────────────────────
@Composable
fun CourseCard(
    course: Course,
    enrollment: CourseEnrollment? = null,
    onClick: () -> Unit
) {
    val progress = enrollment?.progressPercent(course.lessons.size) ?: 0

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Emoji cover
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EduBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(course.coverEmoji, fontSize = 26.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EduOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = course.authorName,
                        fontSize = 13.sp,
                        color = EduGray
                    )
                }
                CategoryChip(course.category)
            }
            if (course.status != CourseStatus.APPROVED) {
                Spacer(Modifier.height(6.dp))
                val (statusLabel, statusColor) = when (course.status) {
                    CourseStatus.PENDING  -> "⏳ На розгляді" to androidx.compose.ui.graphics.Color(0xFFFFB300)
                    CourseStatus.REJECTED -> "❌ Відхилено"   to androidx.compose.ui.graphics.Color(0xFFE53935)
                    else -> "" to androidx.compose.ui.graphics.Color.Transparent
                }
                if (statusLabel.isNotEmpty()) {
                    Text(
                        text = statusLabel,
                        fontSize = 11.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = course.description,
                fontSize = 13.sp,
                color = EduGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoChip(Icons.Default.MenuBook, "${course.lessons.size} уроків")
                InfoChip(
                    Icons.Default.Schedule,
                    "${course.lessons.sumOf { it.durationMinutes }} хв"
                )
            }

            if (enrollment != null) {
                Spacer(Modifier.height(12.dp))
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Прогрес", fontSize = 12.sp, color = EduGray)
                        Text(
                            "${enrollment.completedLessons}/${course.lessons.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = EduBlue
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (progress == 100) EduGreen else EduBlue,
                        trackColor = EduBorder
                    )
                }
            }
        }
    }
}

// ── Category Chip ─────────────────────────────────────────────────────────────
@Composable
fun CategoryChip(category: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = EduBlueLight
    ) {
        Text(
            text = category,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = EduBlue
        )
    }
}

// ── Info Chip ─────────────────────────────────────────────────────────────────
@Composable
fun InfoChip(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = EduGray, modifier = Modifier.size(14.dp))
        Text(text, fontSize = 12.sp, color = EduGray)
    }
}

// ── Stat Card ─────────────────────────────────────────────────────────────────
@Composable
fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color = EduBlue,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = EduOnSurface)
            Text(label, fontSize = 11.sp, color = EduGray)
        }
    }
}

// ── Empty State ───────────────────────────────────────────────────────────────
@Composable
fun EmptyState(emoji: String, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji, fontSize = 48.sp)
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EduOnSurface)
        Text(
            subtitle,
            fontSize = 14.sp,
            color = EduGray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// ── Section Header ─────────────────────────────────────────────────────────────
@Composable
fun SectionHeader(title: String, action: Pair<String, () -> Unit>? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = EduOnSurface)
        if (action != null) {
            TextButton(onClick = action.second) {
                Text(action.first, color = EduBlue, fontSize = 14.sp)
            }
        }
    }
}
