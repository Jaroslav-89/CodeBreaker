package com.jaroapps.codebreaker.presentation.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.presentation.game.GuessHistoryContent
import com.jaroapps.codebreaker.ui.theme.CyberBackground
import com.jaroapps.codebreaker.ui.theme.CyberOutline
import com.jaroapps.codebreaker.ui.theme.CyberSurface
import com.jaroapps.codebreaker.ui.theme.CyberText
import com.jaroapps.codebreaker.ui.theme.NeonCyan
import com.jaroapps.codebreaker.ui.theme.NeonGreen
import com.jaroapps.codebreaker.ui.theme.NeonPink

@Composable
fun ResultScreen(
    session: GameSession,
    guesses: List<Guess>,
    errorMessage: String? = null,
    onNewTraining: () -> Unit,
    onHome: () -> Unit,
) {
    val context = LocalContext.current
    var isHistoryVisible by remember { mutableStateOf(false) }
    val won = session.status == GameStatus.WON
    val accent = if (won) NeonGreen else NeonPink

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = if (won) "ДОСТУП РАЗРЕШЁН" else "ПОПЫТКИ ИСЧЕРПАНЫ",
            color = accent,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = if (won) "КОД ВЗЛОМАН" else "КОД НЕ РАЗГАДАН",
            color = CyberText,
            style = MaterialTheme.typography.titleLarge,
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            border = BorderStroke(1.dp, accent),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("СЕКРЕТНЫЙ КОД", color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 2.sp)
                Text(
                    text = session.secretCode,
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 8.sp,
                )
                Text(
                    text = "Попыток использовано: " + session.attemptsCount,
                    color = CyberText,
                )
            }
        }

        // Temporary diagnostic action; keep until gameplay behavior is accepted.
        OutlinedButton(
            onClick = { isHistoryVisible = !isHistoryVisible },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, CyberOutline),
        ) {
            Text(
                text = if (isHistoryVisible) "СКРЫТЬ ИСТОРИЮ" else "ИСТОРИЯ ПОПЫТОК",
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
            )
        }

        if (isHistoryVisible) {
            GuessHistoryContent(guesses = guesses)
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = NeonPink,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (won) {
            OutlinedButton(
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, buildResultShareText(session))
                    }
                    context.startActivity(
                        Intent.createChooser(sendIntent, "Поделиться результатом"),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, NeonGreen),
            ) {
                Text("ПОДЕЛИТЬСЯ РЕЗУЛЬТАТОМ", color = NeonGreen, fontWeight = FontWeight.Bold)
            }
        }

        if (session.mode == GameMode.TRAINING) {
            Button(
                onClick = onNewTraining,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonGreen,
                    contentColor = Color(0xFF061910),
                ),
            ) {
                Text("НОВАЯ ТРЕНИРОВКА", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }

        OutlinedButton(
            onClick = onHome,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            border = BorderStroke(1.dp, CyberOutline),
        ) {
            Text("НА ГЛАВНУЮ", color = NeonCyan, fontWeight = FontWeight.Bold)
        }
    }
}
