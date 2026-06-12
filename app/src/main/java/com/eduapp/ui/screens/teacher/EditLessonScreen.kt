package com.eduapp.ui.screens.teacher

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.data.model.*
import com.eduapp.ui.components.EduTopBar
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.TeacherViewModel

@Composable
fun EditLessonScreen(
    courseId: String,
    lessonId: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: TeacherViewModel = viewModel()
) {
    val lesson = remember { viewModel.getCourse(courseId)?.lessons?.find { it.id == lessonId } }

    if (lesson == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var title by remember { mutableStateOf(lesson.title) }
    var content by remember { mutableStateOf(lesson.content) }
    var duration by remember { mutableStateOf(lesson.durationMinutes.toString()) }
    var addQuiz by remember { mutableStateOf(lesson.quiz != null) }
    var quizTitle by remember { mutableStateOf(lesson.quiz?.title ?: "Перевірка знань") }

    data class QuestionDraft(
        val text: String = "",
        val options: List<String> = List(4) { "" },
        val correctIndex: Int = 0
    )

    fun Quiz.toDrafts() = questions.map { q ->
        QuestionDraft(text = q.text, options = q.options, correctIndex = q.correctIndex)
    }

    var questions by remember {
        mutableStateOf(lesson.quiz?.toDrafts() ?: listOf(QuestionDraft()))
    }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { EduTopBar(title = "Редагувати урок", onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; showError = false },
                label = { Text("Назва уроку *") },
                modifier = Modifier.fillMaxWidth(),
                isError = showError && title.isBlank(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = duration,
                onValueChange = { if (it.all(Char::isDigit)) duration = it },
                label = { Text("Тривалість (хвилин)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Schedule, null, tint = EduGray) }
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Зміст уроку") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 12,
                placeholder = { Text("Введіть текст уроку, пояснення, приклади...") }
            )

            // Quiz toggle
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Тест до уроку", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Перевірте знання студентів", fontSize = 12.sp, color = EduGray)
                    }
                    Switch(
                        checked = addQuiz,
                        onCheckedChange = { addQuiz = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = EduBlue, checkedTrackColor = EduBlueLight)
                    )
                }
            }

            if (addQuiz) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Тест", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EduBlue)

                        OutlinedTextField(
                            value = quizTitle,
                            onValueChange = { quizTitle = it },
                            label = { Text("Назва тесту") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        questions.forEachIndexed { qIdx, q ->
                            HorizontalDivider(color = EduBorder)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Питання ${qIdx + 1}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    if (questions.size > 1) {
                                        IconButton(
                                            onClick = { questions = questions.toMutableList().also { it.removeAt(qIdx) } },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, null, tint = EduRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = q.text,
                                    onValueChange = { newText ->
                                        questions = questions.toMutableList().also { it[qIdx] = q.copy(text = newText) }
                                    },
                                    label = { Text("Текст питання") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                                q.options.forEachIndexed { oIdx, opt ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RadioButton(
                                            selected = q.correctIndex == oIdx,
                                            onClick = {
                                                questions = questions.toMutableList().also { it[qIdx] = q.copy(correctIndex = oIdx) }
                                            },
                                            colors = RadioButtonDefaults.colors(selectedColor = EduGreen)
                                        )
                                        OutlinedTextField(
                                            value = opt,
                                            onValueChange = { newOpt ->
                                                val newOpts = q.options.toMutableList().also { it[oIdx] = newOpt }
                                                questions = questions.toMutableList().also { it[qIdx] = q.copy(options = newOpts) }
                                            },
                                            label = { Text("Варіант ${oIdx + 1}${if (q.correctIndex == oIdx) " ✓" else ""}") },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            singleLine = true
                                        )
                                    }
                                }
                            }
                        }

                        if (questions.size < 5) {
                            TextButton(
                                onClick = { questions = questions + QuestionDraft() },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(4.dp))
                                Text("Додати питання")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (title.isBlank()) { showError = true; return@Button }
                    val quiz = if (addQuiz) {
                        val validQuestions = questions
                            .filter { it.text.isNotBlank() && it.options.any { o -> o.isNotBlank() } }
                            .map { q ->
                                QuizQuestion(
                                    text = q.text,
                                    options = q.options.map { it.ifBlank { "—" } },
                                    correctIndex = q.correctIndex
                                )
                            }
                        if (validQuestions.isNotEmpty()) Quiz(title = quizTitle, questions = validQuestions) else null
                    } else null

                    viewModel.updateLesson(
                        courseId = courseId,
                        updatedLesson = lesson.copy(
                            title = title.trim(),
                            content = content.trim(),
                            durationMinutes = duration.toIntOrNull() ?: 15,
                            quiz = quiz
                        )
                    )
                    onSaved()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
            ) {
                Text("Зберегти зміни", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
