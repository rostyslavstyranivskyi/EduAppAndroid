package com.eduapp.ui.screens.admin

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eduapp.data.model.Course
import com.eduapp.data.model.CourseStatus
import com.eduapp.ui.components.*
import com.eduapp.ui.theme.*
import com.eduapp.viewmodel.AdminViewModel

@Composable
fun AdminDashboard(
    onRoleSwitch: () -> Unit,
    onCourseClick: (String) -> Unit,
    viewModel: AdminViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()

    val pending  = courses.filter { it.status == CourseStatus.PENDING }
    val approved = courses.filter { it.status == CourseStatus.APPROVED }
    val rejected = courses.filter { it.status == CourseStatus.REJECTED }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("На розгляді (${pending.size})", "Схвалені", "Відхилені")

    Scaffold(
        topBar = {
            EduTopBar(
                title = "Панель адміністратора",
                actions = {
                    IconButton(onClick = onRoleSwitch) {
                        Icon(Icons.Default.SwitchAccount, contentDescription = "Змінити роль", tint = EduGray)
                    }
                }
            )
        },
        containerColor = EduSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    icon = Icons.Default.HourglassEmpty,
                    value = "${pending.size}",
                    label = "Очікують",
                    color = EduAmber,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.CheckCircle,
                    value = "${approved.size}",
                    label = "Схвалено",
                    color = EduGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Default.Cancel,
                    value = "${rejected.size}",
                    label = "Відхилено",
                    color = EduRed,
                    modifier = Modifier.weight(1f)
                )
            }

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = EduBlue
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 12.sp) }
                    )
                }
            }

            // List
            val displayList = when (selectedTab) {
                0 -> pending
                1 -> approved
                else -> rejected
            }

            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        emoji = if (selectedTab == 0) "✅" else if (selectedTab == 1) "📚" else "❌",
                        title = when (selectedTab) {
                            0 -> "Нових курсів немає"
                            1 -> "Немає схвалених курсів"
                            else -> "Немає відхилених курсів"
                        },
                        subtitle = if (selectedTab == 0) "Викладачі ще не надіслали курси" else ""
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayList, key = { it.id }) { course ->
                        AdminCourseCard(
                            course = course,
                            onClick = { onCourseClick(course.id) },
                            onApprove = if (course.status != CourseStatus.APPROVED) {
                                { viewModel.approveCourse(course.id) }
                            } else null,
                            onReject = if (course.status != CourseStatus.REJECTED) {
                                { viewModel.rejectCourse(course.id) }
                            } else null
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun AdminCourseCard(
    course: Course,
    onClick: () -> Unit,
    onApprove: (() -> Unit)?,
    onReject: (() -> Unit)?
) {
    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectComment by remember { mutableStateOf("") }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(course.coverEmoji, fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EduOnSurface)
                    Text("Автор: ${course.authorName}", fontSize = 12.sp, color = EduGray)
                    Text("${course.lessons.size} уроків • ${course.category}", fontSize = 12.sp, color = EduGray)
                }
                StatusBadge(course.status)
            }

            if (course.adminComment.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "💬 ${course.adminComment}",
                    fontSize = 12.sp,
                    color = EduGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EduSurface, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                )
            }

            if (onApprove != null || onReject != null) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onApprove != null) {
                        Button(
                            onClick = onApprove,
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EduGreen)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Схвалити", fontSize = 13.sp)
                        }
                    }
                    if (onReject != null) {
                        OutlinedButton(
                            onClick = { showRejectDialog = true },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EduRed),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EduRed)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Відхилити", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Відхилення курсу") },
            text = {
                Column {
                    Text("Вкажіть причину відхилення (необов'язково):", fontSize = 14.sp, color = EduGray)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rejectComment,
                        onValueChange = { rejectComment = it },
                        placeholder = { Text("Причина...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReject?.invoke()
                        showRejectDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EduRed)
                ) { Text("Відхилити") }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) { Text("Скасувати") }
            }
        )
    }
}

@Composable
fun StatusBadge(status: CourseStatus) {
    val (label, color) = when (status) {
        CourseStatus.PENDING  -> "На розгляді" to EduAmber
        CourseStatus.APPROVED -> "Схвалено"    to EduGreen
        CourseStatus.REJECTED -> "Відхилено"   to EduRed
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
