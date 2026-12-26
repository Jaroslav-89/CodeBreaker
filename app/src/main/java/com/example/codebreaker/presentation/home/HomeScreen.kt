package com.example.codebreaker.presentation.home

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
import com.example.codebreaker.presentation.game.GameUiState
import com.example.codebreaker.ui.theme.CyberBackground
import com.example.codebreaker.ui.theme.CyberOutline
import com.example.codebreaker.ui.theme.CyberSurface
import com.example.codebreaker.ui.theme.CyberSurfaceRaised
import com.example.codebreaker.ui.theme.CyberText
import com.example.codebreaker.ui.theme.NeonAmber
import com.example.codebreaker.ui.theme.NeonCyan
import com.example.codebreaker.ui.theme.NeonGreen
import com.example.codebreaker.ui.theme.NeonPink
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    state: GameUiState,
    onStartDaily: () -> Unit,
    onStartTraining: () -> Unit,
    onOpenStatistics: () -> Unit,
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
