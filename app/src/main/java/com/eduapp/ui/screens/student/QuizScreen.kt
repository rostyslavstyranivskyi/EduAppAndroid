package com.eduapp.ui.screens.student

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.eduapp.ui.components.EduTopBar
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.StudentViewModel

@Composable
fun QuizScreen(
    courseId: String,
    lessonId: String,
    onBack: () -> Unit,
    onFinished: (score: Int, passed: Boolean) -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val lesson = courses.find { it.id == courseId }?.lessons?.find { it.id == lessonId }
    val quiz = lesson?.quiz

    if (quiz == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var currentQuestion by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var answered by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }

    val question = quiz.questions[currentQuestion]

    Scaffold(
        topBar = { EduTopBar(title = quiz.title, onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Питання ${currentQuestion + 1} з ${quiz.questions.size}",
                    fontSize = 14.sp, color = EduGray, fontWeight = FontWeight.Medium
                )
                Text(
                    "${(currentQuestion * 100 / quiz.questions.size)}%",
                    fontSize = 13.sp, color = EduBlue, fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { currentQuestion / quiz.questions.size.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = EduBlue,
                trackColor = EduBorder
            )

            Spacer(Modifier.height(24.dp))

            // Question card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    question.text,
                    modifier = Modifier.padding(20.dp),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = EduOnSurface,
                    lineHeight = 24.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Options
            question.options.forEachIndexed { idx, option ->
                val bgColor = when {
                    !answered -> if (selectedOption == idx) EduBlueLight else Color.White
                    idx == question.correctIndex -> EduGreen.copy(alpha = 0.1f)
                    selectedOption == idx && idx != question.correctIndex -> EduRed.copy(alpha = 0.1f)
                    else -> Color.White
                }
                val borderColor = when {
                    !answered -> if (selectedOption == idx) EduBlue else EduBorder
                    idx == question.correctIndex -> EduGreen
                    selectedOption == idx && idx != question.correctIndex -> EduRed
                    else -> EduBorder
                }
                val borderWidth = if (selectedOption == idx || (answered && idx == question.correctIndex)) 2.dp else 1.dp

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(borderWidth, borderColor, RoundedCornerShape(12.dp))
                        .clickable(enabled = !answered) { selectedOption = idx }
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(borderColor.copy(alpha = 0.15f))
                                .border(1.dp, borderColor, androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (answered && idx == question.correctIndex) {
                                Icon(Icons.Default.Check, null, tint = EduGreen, modifier = Modifier.size(16.dp))
                            } else if (answered && selectedOption == idx && idx != question.correctIndex) {
                                Icon(Icons.Default.Close, null, tint = EduRed, modifier = Modifier.size(16.dp))
                            } else {
                                Text(
                                    ('A' + idx).toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = borderColor
                                )
                            }
                        }
                        Text(option, fontSize = 15.sp, color = EduOnSurface, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Action button
            Button(
                onClick = {
                    if (!answered && selectedOption != null) {
                        answered = true
                        if (selectedOption == question.correctIndex) correctCount++
                    } else if (answered) {
                        if (currentQuestion + 1 < quiz.questions.size) {
                            currentQuestion++
                            selectedOption = null
                            answered = false
                        } else {
                            val score = (correctCount * 100 / quiz.questions.size)
                            val passed = score >= quiz.passingScore
                            // Only mark lesson as complete if the quiz was passed
                            if (passed) {
                                viewModel.completeLesson(courseId, lessonId, score)
                            }
                            onFinished(score, passed)
                        }
                    }
                },
                enabled = selectedOption != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
            ) {
                Text(
                    when {
                        !answered -> "Відповісти"
                        currentQuestion + 1 < quiz.questions.size -> "Наступне питання"
                        else -> "Завершити тест"
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
