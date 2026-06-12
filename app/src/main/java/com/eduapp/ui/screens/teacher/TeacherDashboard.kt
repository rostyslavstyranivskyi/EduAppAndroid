package com.eduapp.ui.screens.teacher

import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.TeacherViewModel

@Composable
fun TeacherDashboard(
    onCreateCourse: () -> Unit,
    onCourseClick: (String) -> Unit,
    onRoleSwitch: () -> Unit,
    viewModel: TeacherViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            EduTopBar(
                title = "Кабінет викладача",
                actions = {
                    IconButton(onClick = onRoleSwitch) {
                        Icon(Icons.Default.SwitchAccount, contentDescription = "Змінити роль", tint = EduGray)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateCourse,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Новий курс") },
                containerColor = EduBlue,
                contentColor = Color.White
            )
        },
        containerColor = EduSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Greeting
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text("Вітаємо! 👋", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EduOnSurface)
                    Text("Управляйте своїми курсами", fontSize = 14.sp, color = EduGray)
                }
            }

            item {
                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.LibraryBooks,
                        value = "${courses.size}",
                        label = "Курсів",
                        color = EduBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.MenuBook,
                        value = "${courses.sumOf { it.lessons.size }}",
                        label = "Уроків",
                        color = EduTeal,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.Quiz,
                        value = "${courses.sumOf { c -> c.lessons.count { it.quiz != null } }}",
                        label = "Тестів",
                        color = EduAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SectionHeader("Мої курси")
            }

            if (courses.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "📝",
                        title = "Ще немає курсів",
                        subtitle = "Натисніть + щоб створити перший курс"
                    )
                }
            } else {
                items(courses, key = { it.id }) { course ->
                    CourseCard(course = course, onClick = { onCourseClick(course.id) })
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}
