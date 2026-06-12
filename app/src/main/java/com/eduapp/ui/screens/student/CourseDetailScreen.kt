package com.eduapp.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.data.model.Lesson
import com.eduapp.data.model.LessonProgress
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.StudentViewModel

@Composable
fun CourseDetailScreen(
    courseId: String,
    onBack: () -> Unit,
    onLessonClick: (String) -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()
    val course = courses.find { it.id == courseId }
    val enrollment = enrollments[courseId]

    if (course == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val isEnrolled = enrollment != null
    val progress = enrollment?.progressPercent(course.lessons.size) ?: 0
    val completedCount = enrollment?.completedLessons ?: 0

    Scaffold(
        topBar = {
            EduTopBar(title = course.title, onBack = onBack)
        },
        containerColor = EduSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {

            // ── Hero Card ─────────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF1565C0), Color(0xFF1A73E8))
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column {
                        // Emoji + category row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(course.coverEmoji, fontSize = 34.sp)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        course.category,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        null,
                                        tint = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        course.authorName,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            course.description.ifBlank { "Цей курс допоможе вам опанувати нові знання." },
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            lineHeight = 22.sp
                        )

                        Spacer(Modifier.height(20.dp))

                        // Stats row
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            HeroStat("📖", "${course.lessons.size}", "уроків", modifier = Modifier.weight(1f))
                            Box(modifier = Modifier.width(1.dp).height(36.dp).background(Color.White.copy(alpha = 0.2f)))
                            HeroStat("⏱", "${course.lessons.sumOf { it.durationMinutes }}", "хвилин", modifier = Modifier.weight(1f))
                            Box(modifier = Modifier.width(1.dp).height(36.dp).background(Color.White.copy(alpha = 0.2f)))
                            HeroStat(
                                if (isEnrolled) "✅" else "🎓",
                                if (isEnrolled) "$completedCount/${course.lessons.size}" else "Вільно",
                                if (isEnrolled) "завершено" else "доступ",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ── Progress bar ──────────────────────────────────────────────────
            if (isEnrolled && enrollment != null) {
                item {
                    Card(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.TrendingUp, null, tint = EduBlue, modifier = Modifier.size(18.dp))
                                    Text("Ваш прогрес", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = EduOnSurface)
                                }
                                Text(
                                    "$progress%",
                                    fontWeight = FontWeight.Bold,
                                    color = if (progress == 100) EduGreen else EduBlue,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (progress == 100) EduGreen else EduBlue,
                                trackColor = EduBorder
                            )
                            if (progress == 100 && enrollment.certificateIssued) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFFFFBE6))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.WorkspacePremium, null, tint = EduAmber, modifier = Modifier.size(20.dp))
                                    Text(
                                        "Сертифікат отримано! 🎉",
                                        color = Color(0xFF92400E),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Enroll button ─────────────────────────────────────────────────
            if (!isEnrolled) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Button(
                            onClick = { viewModel.enroll(courseId) },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
                        ) {
                            Icon(Icons.Default.School, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Записатися на курс", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // ── Lessons header ────────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Уроки курсу", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = EduOnSurface)
                    Surface(
                        shape = CircleShape,
                        color = EduBlueLight
                    ) {
                        Text(
                            "${course.lessons.size}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EduBlue
                        )
                    }
                }
            }

            // ── Lesson cards ──────────────────────────────────────────────────
            itemsIndexed(course.lessons) { index, lesson ->
                val lessonProgress = enrollment?.lessonProgress?.get(lesson.id)
                val isLocked = isEnrolled && index > 0 &&
                    enrollment?.lessonProgress?.get(course.lessons[index - 1].id)?.completed != true

                LessonStudentCard(
                    lesson = lesson,
                    index = index + 1,
                    progress = lessonProgress,
                    isEnrolled = isEnrolled,
                    isLocked = isLocked,
                    onClick = { if (isEnrolled && !isLocked) onLessonClick(lesson.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroStat(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(emoji, fontSize = 18.sp)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
fun InfoItem(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(emoji, fontSize = 14.sp)
        Text(text, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
fun LessonStudentCard(
    lesson: Lesson,
    index: Int,
    progress: LessonProgress?,
    isEnrolled: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = progress?.completed == true

    val containerColor = when {
        isCompleted -> Color(0xFFF0FBF1)
        isLocked    -> Color(0xFFF9F9F9)
        else        -> Color.White
    }

    val borderColor = when {
        isCompleted -> EduGreen.copy(alpha = 0.4f)
        isLocked    -> EduBorder
        else        -> Color.Transparent
    }

    Card(
        onClick = onClick,
        enabled = isEnrolled && !isLocked,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isCompleted) 1.5.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = when {
                isCompleted -> 0.dp
                isLocked    -> 0.dp
                else        -> 3.dp
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Status indicator ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> EduGreen.copy(alpha = 0.12f)
                            isLocked    -> EduBorder.copy(alpha = 0.6f)
                            else        -> EduBlueLight
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCompleted -> Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EduGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    isLocked -> Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = EduGray.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                    else -> Text(
                        "$index",
                        fontWeight = FontWeight.Bold,
                        color = EduBlue,
                        fontSize = 16.sp
                    )
                }
            }

            // ── Content ───────────────────────────────────────────────────────
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    lesson.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = when {
                        isCompleted -> Color(0xFF2E7D32)
                        isLocked    -> EduGray.copy(alpha = 0.7f)
                        else        -> EduOnSurface
                    }
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InfoChip(Icons.Default.Schedule, "${lesson.durationMinutes} хв")
                    if (lesson.quiz != null) {
                        InfoChip(Icons.Default.Quiz, "Тест")
                    }
                    if (progress?.quizScore != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = EduGreen.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Star, null, tint = EduGreen, modifier = Modifier.size(11.dp))
                                Text(
                                    "${progress.quizScore}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EduGreen
                                )
                            }
                        }
                    }
                }
            }

            // ── Right indicator ───────────────────────────────────────────────
            when {
                isCompleted -> Icon(
                    Icons.Default.CheckCircle,
                    null,
                    tint = EduGreen.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
                isLocked -> Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = EduBorder,
                    modifier = Modifier.size(20.dp)
                )
                isEnrolled -> Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(EduBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                else -> Unit
            }
        }
    }
}
