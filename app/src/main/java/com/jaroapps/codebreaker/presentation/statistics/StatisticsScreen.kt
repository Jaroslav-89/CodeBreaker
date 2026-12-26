package com.jaroapps.codebreaker.presentation.statistics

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.jaroapps.codebreaker.domain.model.GameStats
import com.jaroapps.codebreaker.ui.theme.CyberBackground
import com.jaroapps.codebreaker.ui.theme.CyberOutline
import com.jaroapps.codebreaker.ui.theme.CyberSurface
import com.jaroapps.codebreaker.ui.theme.CyberSurfaceRaised
import com.jaroapps.codebreaker.ui.theme.CyberText
import com.jaroapps.codebreaker.ui.theme.NeonAmber
import com.jaroapps.codebreaker.ui.theme.NeonCyan
import com.jaroapps.codebreaker.ui.theme.NeonGreen
import com.jaroapps.codebreaker.ui.theme.NeonPink
import java.util.Locale

@Composable
fun StatisticsScreen(
    overall: GameStats,
    daily: GameStats,
    training: GameStats,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedButton(
            onClick = onBack,
            border = BorderStroke(1.dp, CyberOutline),
        ) {
            Text("← НА ГЛАВНУЮ", color = NeonCyan, letterSpacing = 1.sp)
        }

        Text(
            text = "СТАТИСТИКА",
            color = NeonCyan,
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            text = "РЕЗУЛЬТАТЫ ТВОИХ ИСПЫТАНИЙ",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = 1.5.sp,
        )

        StatsSection(title = "ВСЕ ИГРЫ", stats = overall, accent = NeonAmber)
        StatsSection(title = "КОД ДНЯ", stats = daily, accent = NeonCyan)
        StatsSection(title = "ТРЕНИРОВКА", stats = training, accent = NeonGreen)
    }
}

@Composable
private fun StatsSection(
    title: String,
    stats: GameStats,
    accent: Color,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = title,
                color = accent,
                style = MaterialTheme.typography.titleLarge,
                letterSpacing = 1.5.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Metric(
                    modifier = Modifier.weight(1f),
                    label = "ПАРТИЙ",
                    value = stats.completedGames.toString(),
                    tint = CyberText,
                )
                Metric(
                    modifier = Modifier.weight(1f),
                    label = "ПОБЕД",
                    value = stats.wins.toString(),
                    tint = NeonGreen,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Metric(
                    modifier = Modifier.weight(1f),
                    label = "ПОРАЖЕНИЙ",
                    value = stats.losses.toString(),
                    tint = NeonPink,
                )
                Metric(
                    modifier = Modifier.weight(1f),
                    label = "ДОЛЯ ПОБЕД",
                    value = stats.winRatePercent.toInt().toString() + "%",
                    tint = NeonCyan,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Metric(
                    modifier = Modifier.weight(1f),
                    label = "СРЕДНЕ ПОБЕДНЫХ",
                    value = stats.averageAttemptsToWin?.let {
                        String.format(Locale.getDefault(), "%.1f", it)
                    } ?: "—",
                    tint = NeonAmber,
                )
                Metric(
                    modifier = Modifier.weight(1f),
                    label = "ЛУЧШИЙ РЕЗУЛЬТАТ",
                    value = stats.bestAttemptsToWin?.toString() ?: "—",
                    tint = NeonAmber,
                )
            }
        }
    }
}

@Composable
private fun Metric(
    modifier: Modifier,
    label: String,
    value: String,
    tint: Color,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = value,
            color = tint,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp,
            lineHeight = 13.sp,
        )
    }
}
