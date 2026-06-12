package com.eduapp.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eduapp.ui.components.EduTopBar
import com.eduapp.ui.theme.*

@Composable
fun QuizResultScreen(
    score: Int,
    passed: Boolean,
    onFinish: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = { EduTopBar(title = "Результат тесту") },
        containerColor = EduSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(if (passed) "🎉" else "📚", fontSize = 72.sp)

            Spacer(Modifier.height(16.dp))

            Text(
                if (passed) "Вітаємо! Тест пройдено!" else "Майже вийшло!",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = EduOnSurface,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                if (passed) "Ви успішно завершили цей урок"
                else "Повторіть матеріал і спробуйте ще раз",
                fontSize = 15.sp,
                color = EduGray,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(32.dp))

            // Score circle
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(if (passed) EduGreen.copy(alpha = 0.08f) else EduRed.copy(alpha = 0.08f))
                    .border(3.dp, if (passed) EduGreen else EduRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$score%",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        color = if (passed) EduGreen else EduRed
                    )
                    Text(
                        if (passed) "ЗАРАХОВАНО" else "НЕ ЗАРАХОВАНО",
                        fontSize = 10.sp,
                        color = if (passed) EduGreen else EduRed,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(Modifier.height(40.dp))

            // Detail cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ResultDetailCard(
                    icon = Icons.Default.CheckCircle,
                    label = "Результат",
                    value = "$score%",
                    color = if (passed) EduGreen else EduRed,
                    modifier = Modifier.weight(1f)
                )
                ResultDetailCard(
                    icon = if (passed) Icons.Default.EmojiEvents else Icons.Default.Refresh,
                    label = if (passed) "Статус" else "Дія",
                    value = if (passed) "Зараховано" else "Повторити",
                    color = if (passed) EduTeal else EduAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(32.dp))

            if (passed) {
                Button(
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EduGreen)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Завершити урок", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EduBlue)
                ) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Пройти ще раз", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Повернутися до уроку", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun ResultDetailCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
            Text(label, fontSize = 12.sp, color = EduGray)
        }
    }
}
