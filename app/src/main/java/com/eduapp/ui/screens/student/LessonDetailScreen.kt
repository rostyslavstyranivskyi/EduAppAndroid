package com.eduapp.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.ui.components.EduTopBar
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.StudentViewModel

@Composable
fun LessonDetailScreen(
    courseId: String,
    lessonId: String,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onComplete: () -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()
    val course = courses.find { it.id == courseId }
    val lesson = course?.lessons?.find { it.id == lessonId }
    val lessonProgress = enrollments[courseId]?.lessonProgress?.get(lessonId)
    val isCompleted = lessonProgress?.completed == true

    if (lesson == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    Scaffold(
        topBar = { EduTopBar(title = lesson.title, onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Lesson meta
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = EduBlueLight),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfoBadge(Icons.Default.Schedule, "${lesson.durationMinutes} хв")
                        if (lesson.quiz != null) {
                            InfoBadge(Icons.Default.Quiz, "${lesson.quiz.questions.size} питань")
                        }
                        if (isCompleted) {
                            InfoBadge(Icons.Default.CheckCircle, "Завершено", EduGreen)
                        }
                        if (lessonProgress?.quizScore != null) {
                            InfoBadge(Icons.Default.Star, "${lessonProgress.quizScore}%", EduAmber)
                        }
                    }
                }

                // Content — simple text renderer
                if (lesson.content.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SimpleMarkdownText(lesson.content)
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Вміст уроку відсутній", color = EduGray, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Bottom action buttons
            Column(
                modifier = Modifier
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val hasQuiz = lesson.quiz != null
                val quizPassed = lessonProgress?.quizScore != null &&
                    lesson.quiz != null &&
                    lessonProgress.quizScore >= lesson.quiz.passingScore

                if (hasQuiz && !isCompleted) {
                    Button(
                        onClick = onStartQuiz,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EduTeal)
                    ) {
                        Icon(Icons.Default.Quiz, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (lessonProgress?.quizScore != null && !quizPassed)
                                "Спробувати знову (потрібно ${lesson.quiz!!.passingScore}%)"
                            else "Пройти тест",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                // "Позначити як виконано" only for lessons WITHOUT a quiz
                if (!hasQuiz && !isCompleted) {
                    Button(
                        onClick = {
                            viewModel.completeLesson(courseId, lessonId)
                            onComplete()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
                    ) {
                        Icon(Icons.Default.CheckCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Позначити як виконано", fontWeight = FontWeight.SemiBold)
                    }
                }
                // Show info when quiz exists but not yet passed
                if (hasQuiz && !isCompleted && lessonProgress?.quizScore != null && !quizPassed) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EduAmber.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "⚠️ Результат: ${lessonProgress.quizScore}% — потрібно ${lesson.quiz!!.passingScore}% для завершення уроку",
                            fontSize = 13.sp,
                            color = EduAmber,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Повернутися до курсу")
                    }
                }
            }
        }
    }
}

@Composable
fun InfoBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: androidx.compose.ui.graphics.Color = EduBlue
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        Text(text, fontSize = 13.sp, color = color, fontWeight = FontWeight.Medium)
    }
}

// Very simple Markdown-like renderer for plain text with ## and ``` blocks
@Composable
fun SimpleMarkdownText(content: String) {
    val lines = content.lines()
    var inCode = false
    val codeBuffer = mutableListOf<String>()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            when {
                line.startsWith("```") -> {
                    if (inCode) {
                        // End code block
                        val codeText = codeBuffer.joinToString("\n")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF0F4F8))
                                .padding(12.dp)
                        ) {
                            Text(
                                codeText,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = Color(0xFF1E3A5F),
                                lineHeight = 18.sp
                            )
                        }
                        codeBuffer.clear()
                        inCode = false
                    } else {
                        inCode = true
                    }
                }
                inCode -> codeBuffer.add(line)
                line.startsWith("## ") -> Text(
                    line.removePrefix("## "),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = EduBlue
                )
                line.startsWith("### ") -> Text(
                    line.removePrefix("### "),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = EduOnSurface
                )
                line.startsWith("- ") || line.startsWith("* ") -> Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("•", color = EduBlue, fontWeight = FontWeight.Bold)
                    Text(
                        line.removePrefix("- ").removePrefix("* ").replace("**", ""),
                        fontSize = 14.sp, color = EduOnSurface, lineHeight = 20.sp
                    )
                }
                line.matches(Regex("^\\d+\\..+")) -> Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val num = line.substringBefore(".")
                    Text("$num.", color = EduBlue, fontWeight = FontWeight.Bold)
                    Text(
                        line.substringAfter(". "),
                        fontSize = 14.sp, color = EduOnSurface, lineHeight = 20.sp
                    )
                }
                line.isBlank() -> Spacer(Modifier.height(2.dp))
                else -> Text(
                    line.replace("**", ""),
                    fontSize = 14.sp,
                    color = EduOnSurface,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
