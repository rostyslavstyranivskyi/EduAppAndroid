package com.eduapp.ui.screens.teacher

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.ui.components.EduTopBar
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.TeacherViewModel

private val EDIT_EMOJIS = listOf("📚", "🚀", "🎨", "💻", "🔬", "🎵", "📊", "🌍", "🏆", "⚙️", "🧪", "🎯")
private val EDIT_CATEGORIES = listOf("Програмування", "Дизайн", "Бізнес", "Наука", "Мови", "Математика", "Мистецтво", "Інше")

@Composable
fun EditCourseScreen(
    courseId: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: TeacherViewModel = viewModel()
) {
    val course = remember { viewModel.getCourse(courseId) }

    if (course == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var title by remember { mutableStateOf(course.title) }
    var description by remember { mutableStateOf(course.description) }
    var category by remember { mutableStateOf(course.category) }
    var emoji by remember { mutableStateOf(course.coverEmoji) }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { EduTopBar(title = "Редагувати курс", onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Emoji picker
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Обкладинка", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EDIT_EMOJIS) { e ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (e == emoji) EduBlue else EduBlueLight)
                                    .clickable { emoji = e },
                                contentAlignment = Alignment.Center
                            ) { Text(e, fontSize = 22.sp) }
                        }
                    }
                }
            }

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; showError = false },
                label = { Text("Назва курсу *") },
                modifier = Modifier.fillMaxWidth(),
                isError = showError && title.isBlank(),
                supportingText = if (showError && title.isBlank()) {
                    { Text("Вкажіть назву курсу") }
                } else null,
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Опис курсу") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )

            // Category
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Категорія", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EDIT_CATEGORIES) { cat ->
                            FilterChip(
                                selected = cat == category,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EduBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        viewModel.updateCourse(
                            course.copy(
                                title = title.trim(),
                                description = description.trim(),
                                category = category,
                                coverEmoji = emoji
                            )
                        )
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
            ) {
                Text("Зберегти зміни", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
