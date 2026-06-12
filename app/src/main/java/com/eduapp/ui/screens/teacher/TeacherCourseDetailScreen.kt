package com.eduapp.ui.screens.teacher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.data.model.Lesson
import com.eduapp.data.model.CourseStatus
import com.eduapp.ui.screens.admin.StatusBadge
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.TeacherViewModel

@Composable
fun TeacherCourseDetailScreen(
    courseId: String,
    onBack: () -> Unit,
    onAddLesson: () -> Unit,
    onEditCourse: () -> Unit,
    onEditLesson: (String) -> Unit,
    onDeleteCourse: () -> Unit,
    viewModel: TeacherViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val course = courses.find { it.id == courseId }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (course == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Видалити курс?") },
            text = { Text("Курс \"${course.title}\" буде видалено назавжди.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteCourse(courseId); showDeleteDialog = false; onDeleteCourse() },
                    colors = ButtonDefaults.buttonColors(containerColor = EduRed)
                ) { Text("Видалити") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Скасувати") }
            }
        )
    }

    Scaffold(
        topBar = {
            EduTopBar(
                title = course.title,
                onBack = onBack,
                actions = {
                    IconButton(onClick = onEditCourse) {
                        Icon(Icons.Default.Edit, contentDescription = "Редагувати", tint = EduBlue)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Видалити", tint = EduRed)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddLesson, containerColor = EduBlue, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Додати урок")
            }
        },
        containerColor = EduSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = EduBlue),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(course.coverEmoji, fontSize = 36.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            CategoryChip(course.category)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                course.description.ifBlank { "Опис відсутній" },
                                fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text("${course.lessons.size} уроків", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${course.lessons.sumOf { it.durationMinutes }} хв", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            StatusBadge(course.status)
                            if (course.adminComment.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "💬 ${course.adminComment}",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            item { SectionHeader("Уроки") }

            if (course.lessons.isEmpty()) {
                item {
                    EmptyState(emoji = "📖", title = "Уроків ще немає", subtitle = "Натисніть + щоб додати перший урок")
                }
            } else {
                items(course.lessons, key = { it.id }) { lesson ->
                    LessonTeacherCard(
                        lesson = lesson,
                        onEdit = { onEditLesson(lesson.id) },
                        onDelete = { viewModel.deleteLesson(courseId, lesson.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun LessonTeacherCard(lesson: Lesson, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Видалити урок?") },
            text = { Text("Урок \"${lesson.title}\" буде видалено.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EduRed)
                ) { Text("Видалити") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Скасувати") }
            }
        )
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EduBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PlayCircleOutline, null, tint = EduBlue, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(lesson.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = EduOnSurface)
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoChip(Icons.Default.Schedule, "${lesson.durationMinutes} хв")
                    if (lesson.quiz != null) {
                        InfoChip(Icons.Default.Quiz, "${lesson.quiz.questions.size} питань")
                    }
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Редагувати урок", tint = EduBlue)
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Видалити урок", tint = EduGray)
            }
        }
    }
}
