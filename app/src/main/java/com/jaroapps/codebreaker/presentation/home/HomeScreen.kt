package com.jaroapps.codebreaker.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaroapps.codebreaker.presentation.game.GameUiState
import com.jaroapps.codebreaker.ui.theme.CyberBackground
import com.jaroapps.codebreaker.ui.theme.CyberOutline
import com.jaroapps.codebreaker.ui.theme.CyberSurface
import com.jaroapps.codebreaker.ui.theme.CyberSurfaceRaised
import com.jaroapps.codebreaker.ui.theme.CyberText
import com.jaroapps.codebreaker.ui.theme.NeonAmber
import com.jaroapps.codebreaker.ui.theme.NeonCyan
import com.jaroapps.codebreaker.ui.theme.NeonGreen
import com.jaroapps.codebreaker.ui.theme.NeonPink
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    state: GameUiState,
    onStartDaily: () -> Unit,
    onStartTraining: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenRules: () -> Unit,
) {
    val dateLabel = LocalDate.now(ZoneId.of("Europe/Moscow"))
        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = "CODE BREAKER",
            style = MaterialTheme.typography.displaySmall,
            color = NeonCyan,
        )
        Text(
            text = "ЛОГИКА. ВНИМАНИЕ. ВЗЛОМ.",
            style = MaterialTheme.typography.labelLarge,
            color = CyberText,
            letterSpacing = 2.sp,
        )
        Text(
            text = "Ежедневный код: " + dateLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedButton(
            onClick = onOpenRules,
            enabled = !state.isBusy && !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, CyberOutline),
        ) {
            Text("ПРАВИЛА ИГРЫ", color = NeonCyan, fontWeight = FontWeight.Bold)
        }

        if (state.isLoading || state.isBusy) {
            CircularProgressIndicator(color = NeonCyan)
        }

        ModeCard(
            title = "КОД ДНЯ",
            description = state.dailyDescription,
            action = state.dailyActionLabel,
            accent = NeonCyan,
            enabled = !state.isBusy && state.canOpenDaily,
            onClick = onStartDaily,
        )
        ModeCard(
            title = "ТРЕНИРОВКА",
            description = if (state.hasActiveTraining) {
                "У тебя есть незавершённая партия. Продолжай с сохранённой историей."
            } else {
                "Тренируй логику без ограничений: новая комбинация после каждого результата."
            },
            action = if (state.hasActiveTraining) "ПРОДОЛЖИТЬ" else "НАЧАТЬ ТРЕНИРОВКУ",
            accent = NeonGreen,
            enabled = !state.isBusy,
            onClick = onStartTraining,
        )

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                color = NeonPink,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        StatsPanel(state = state)

        OutlinedButton(
            onClick = onOpenStatistics,
            enabled = !state.isBusy && !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, CyberOutline),
        ) {
            Text("ПОДРОБНАЯ СТАТИСТИКА", color = NeonCyan, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "РАБОТАЕТ ОФЛАЙН • ПРОГРЕСС ХРАНИТСЯ НА УСТРОЙСТВЕ",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
private fun ModeCard(
    title: String,
    description: String,
    action: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                color = accent,
                style = MaterialTheme.typography.titleLarge,
                letterSpacing = 2.sp,
            )
            Text(
                text = description,
                color = CyberText,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF07111A),
                    disabledContainerColor = CyberOutline,
                    disabledContentColor = CyberText,
                ),
            ) {
                Text(action, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun StatsPanel(state: GameUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurfaceRaised),
        border = BorderStroke(1.dp, CyberOutline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "СТАТИСТИКА",
                color = NeonAmber,
                style = MaterialTheme.typography.titleMedium,
                letterSpacing = 2.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatValue(
                    modifier = Modifier.weight(1f),
                    label = "ПАРТИЙ",
                    value = state.stats.completedGames.toString(),
                    tint = CyberText,
                )
                StatValue(
                    modifier = Modifier.weight(1f),
                    label = "ПОБЕД",
                    value = state.stats.wins.toString(),
                    tint = NeonGreen,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatValue(
                    modifier = Modifier.weight(1f),
                    label = "ПОРАЖЕНИЙ",
                    value = state.stats.losses.toString(),
                    tint = NeonPink,
                )
                StatValue(
                    modifier = Modifier.weight(1f),
                    label = "ДОЛЯ ПОБЕД",
                    value = state.stats.winRatePercent.toInt().toString() + "%",
                    tint = NeonCyan,
                )
            }
        }
    }
}

@Composable
private fun StatValue(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    tint: Color,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(value, color = tint, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(Modifier.height(2.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
    }
}

