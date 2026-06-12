package com.eduapp.ui.screens.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.StudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseCatalogScreen(
    onBack: () -> Unit,
    onCourseClick: (String) -> Unit,
    viewModel: StudentViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val enrollments by viewModel.enrollments.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Всі") }

    val categories = listOf("Всі") + courses.map { it.category }.distinct()
    val filtered = courses.filter { course ->
        (selectedCategory == "Всі" || course.category == selectedCategory) &&
        (searchQuery.isBlank() || course.title.contains(searchQuery, ignoreCase = true) ||
         course.description.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = { EduTopBar(title = "Каталог курсів", onBack = onBack) },
        containerColor = EduSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Пошук курсів...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = EduGray) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        { IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, null, tint = EduGray)
                        }}
                    } else null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = cat == selectedCategory,
                            onClick = { selectedCategory = cat },
                            label = { androidx.compose.material3.Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EduBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "🔍",
                        title = "Нічого не знайдено",
                        subtitle = "Спробуйте інший пошуковий запит"
                    )
                }
            } else {
                items(filtered, key = { it.id }) { course ->
                    CourseCard(
                        course = course,
                        enrollment = enrollments[course.id],
                        onClick = { onCourseClick(course.id) }
                    )
                }
            }
        }
    }
}
