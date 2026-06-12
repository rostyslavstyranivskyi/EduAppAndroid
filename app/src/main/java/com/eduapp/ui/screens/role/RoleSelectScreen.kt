package com.eduapp.ui.screens.role

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eduapp.data.model.UserRole
import com.eduapp.ui.theme.*

@Composable
fun RoleSelectScreen(onRoleSelected: (UserRole) -> Unit) {
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EduBlueLight, Color.White, Color.White)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎓", fontSize = 72.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "EduApp",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EduBlue
            )
            Text(
                text = "Платформа дистанційного навчання",
                fontSize = 15.sp,
                color = EduGray,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            Text(
                text = "Оберіть свою роль",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = EduOnSurface
            )
            Spacer(Modifier.height(20.dp))

            // Row 1: Teacher + Student
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RoleCard(
                    modifier = Modifier.weight(1f),
                    emoji = "👨‍🏫",
                    title = "Викладач",
                    subtitle = "Створюйте курси та тести",
                    icon = Icons.Default.School,
                    selected = selectedRole == UserRole.TEACHER,
                    accentColor = EduBlue,
                    onClick = { selectedRole = UserRole.TEACHER }
                )
                RoleCard(
                    modifier = Modifier.weight(1f),
                    emoji = "👨‍🎓",
                    title = "Студент",
                    subtitle = "Навчайтеся та отримуйте сертифікати",
                    icon = Icons.Default.Person,
                    selected = selectedRole == UserRole.STUDENT,
                    accentColor = EduTeal,
                    onClick = { selectedRole = UserRole.STUDENT }
                )
            }

            Spacer(Modifier.height(12.dp))

            // Row 2: Admin (full width card)
            RoleCard(
                modifier = Modifier.fillMaxWidth(),
                emoji = "🛡️",
                title = "Адміністратор",
                subtitle = "Перевіряйте та схвалюйте курси перед публікацією",
                icon = Icons.Default.AdminPanelSettings,
                selected = selectedRole == UserRole.ADMIN,
                accentColor = EduRed,
                onClick = { selectedRole = UserRole.ADMIN }
            )

            Spacer(Modifier.height(32.dp))

            AnimatedVisibility(visible = selectedRole != null) {
                val (label, color) = when (selectedRole) {
                    UserRole.TEACHER -> "Увійти як Викладач" to EduBlue
                    UserRole.STUDENT -> "Увійти як Студент"  to EduTeal
                    UserRole.ADMIN   -> "Увійти як Адміністратор" to EduRed
                    null             -> "" to EduBlue
                }
                Button(
                    onClick = { selectedRole?.let(onRoleSelected) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color)
                ) {
                    Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "MVP версія • Без реєстрації",
                fontSize = 12.sp,
                color = EduGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun RoleCard(
    modifier: Modifier = Modifier,
    emoji: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val borderColor = if (selected) accentColor else EduBorder
    val bgColor = if (selected) accentColor.copy(alpha = 0.07f) else Color.White

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 38.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (selected) accentColor else EduOnSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = EduGray,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}
