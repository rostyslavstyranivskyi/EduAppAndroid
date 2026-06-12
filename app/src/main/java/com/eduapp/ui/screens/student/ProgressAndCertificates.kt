package com.eduapp.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.data.model.Certificate
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.StudentViewModel

// ── Progress Screen ───────────────────────────────────────────────────────────
@Composable
fun StudentProgressScreen(
    onBack: () -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()

    val enrolledCourses = courses.filter { enrollments.containsKey(it.id) }

    Scaffold(
        topBar = { EduTopBar(title = "Мій прогрес", onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.LibraryBooks,
                        value = "${enrolledCourses.size}",
                        label = "Записаний",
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
                        icon = Icons.Default.MenuBook,
                        value = "${enrollments.values.sumOf { it.completedLessons }}",
                        label = "Уроків",
                        color = EduTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { SectionHeader("По курсах") }

            if (enrolledCourses.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "📊",
                        title = "Немає даних",
                        subtitle = "Запишіться на курс щоб відстежувати прогрес"
                    )
                }
            } else {
                items(enrolledCourses, key = { it.id }) { course ->
                    val enrollment = enrollments[course.id]!!
                    val progress = enrollment.progressPercent(course.lessons.size)

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(course.coverEmoji, fontSize = 28.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(course.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text("${enrollment.completedLessons}/${course.lessons.size} уроків",
                                        fontSize = 13.sp, color = EduGray)
                                }
                                Text(
                                    "$progress%",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (progress == 100) EduGreen else EduBlue
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (progress == 100) EduGreen else EduBlue,
                                trackColor = EduBorder
                            )
                            // Lesson details
                            if (course.lessons.isNotEmpty()) {
                                Spacer(Modifier.height(12.dp))
                                course.lessons.forEach { lesson ->
                                    val lp = enrollment.lessonProgress[lesson.id]
                                    Row(
                                        modifier = Modifier.padding(vertical = 2.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (lp?.completed == true) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            null,
                                            tint = if (lp?.completed == true) EduGreen else EduBorder,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(lesson.title, fontSize = 13.sp, color = EduOnSurface, modifier = Modifier.weight(1f))
                                        if (lp?.quizScore != null) {
                                            Text("${lp.quizScore}%", fontSize = 12.sp, color = EduAmber, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ── Certificates Screen ───────────────────────────────────────────────────────
@Composable
fun CertificatesScreen(
    onBack: () -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val certificates by viewModel.certificates.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { EduTopBar(title = "Мої сертифікати", onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (certificates.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "🏆",
                        title = "Сертифікатів ще немає",
                        subtitle = "Завершіть курс щоб отримати свій перший сертифікат"
                    )
                }
            } else {
                items(certificates, key = { it.id }) { cert ->
                    CertificateCard(cert)
                }
            }
        }
    }
}

@Composable
fun CertificateCard(cert: Certificate) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1A237E), Color(0xFF1565C0), Color(0xFF00897B))
                )
            )
            .border(2.dp,
                Brush.linearGradient(colors = listOf(EduAmber, Color(0xFFFFD54F))),
                RoundedCornerShape(20.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏅", fontSize = 28.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "СЕРТИФІКАТ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = EduAmber,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.width(8.dp))
                Text("🏅", fontSize = 28.sp)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "про завершення курсу",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = EduAmber.copy(alpha = 0.3f))
            Spacer(Modifier.height(16.dp))
            Text(
                cert.studentName,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "успішно завершив(ла) курс",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "«${cert.courseTitle}»",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = EduAmber,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = EduAmber.copy(alpha = 0.3f))
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Дата видачі", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                    Text(cert.issuedDate, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("ID сертифікату", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                    Text(cert.id.take(8).uppercase(), fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
