package com.eduapp.ui.screens.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.StudentViewModel

@Composable
fun StudentDashboard(
    onCatalog: () -> Unit,
    onCourseClick: (String) -> Unit,
    onProgress: () -> Unit,
    onCertificates: () -> Unit,
    onRoleSwitch: () -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()
    val certificates by viewModel.certificates.collectAsStateWithLifecycle()

    val enrolledCourses = courses.filter { enrollments.containsKey(it.id) }

    Scaffold(
        topBar = {
            EduTopBar(
                title = "Моє навчання",
                actions = {
                    IconButton(onClick = onRoleSwitch) {
                        Icon(Icons.Default.SwitchAccount, contentDescription = "Змінити роль", tint = EduGray)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Головна") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onCatalog,
                    icon = { Icon(Icons.Default.Search, null) },
                    label = { Text("Каталог") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onProgress,
                    icon = { Icon(Icons.Default.BarChart, null) },
                    label = { Text("Прогрес") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onCertificates,
                    icon = { Icon(Icons.Default.WorkspacePremium, null) },
                    label = { Text("Сертифікати") }
                )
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
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text("Привіт, Студент! 👋", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EduOnSurface)
                    Text("Продовжуй навчання", fontSize = 14.sp, color = EduGray)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.LibraryBooks,
                        value = "${enrolledCourses.size}",
                        label = "Курсів",
                        color = EduBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.CheckCircle,
                        value = "${viewModel.completedCount}",
                        label = "Завершено",
                        color = EduGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.WorkspacePremium,
                        value = "${certificates.size}",
                        label = "Сертифік.",
                        color = EduAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Мої курси",
                    action = "Каталог" to onCatalog
                )
            }

            if (enrolledCourses.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "🎓",
                        title = "Ще не записаний на курси",
                        subtitle = "Перейди до каталогу та обери перший курс!"
                    )
                }
                item {
                    Button(
                        onClick = onCatalog,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
                    ) {
                        Icon(Icons.Default.Search, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Переглянути курси")
                    }
                }
            } else {
                items(enrolledCourses, key = { it.id }) { course ->
                    CourseCard(
                        course = course,
                        enrollment = enrollments[course.id],
                        onClick = { onCourseClick(course.id) }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
