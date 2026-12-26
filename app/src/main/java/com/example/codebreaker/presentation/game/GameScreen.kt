package com.example.codebreaker.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.Guess
import com.example.codebreaker.ui.theme.CyberBackground
import com.example.codebreaker.ui.theme.CyberOutline
import com.example.codebreaker.ui.theme.CyberSurface
import com.example.codebreaker.ui.theme.CyberSurfaceRaised
import com.example.codebreaker.ui.theme.CyberText
import com.example.codebreaker.ui.theme.NeonCyan
import com.example.codebreaker.ui.theme.NeonGreen
import com.example.codebreaker.ui.theme.NeonPink

@Composable
fun GameScreen(
    state: GameUiState,
    onAddDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onSubmit: () -> Unit,
    onHome: () -> Unit,
) {
    val session = state.session ?: return
    val isDaily = session.mode == GameMode.DAILY

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onHome, enabled = !state.isBusy) {
                Text("← НА ГЛАВНУЮ", color = NeonCyan, letterSpacing = 1.sp)
            }
            Text(
                text = if (isDaily) "КОД ДНЯ" else "ТРЕНИРОВКА",
                color = if (isDaily) NeonCyan else NeonGreen,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }

        Text(
            text = if (isDaily) "ВЗЛОМ КОДА" else "ТРЕНИРОВОЧНАЯ СЕССИЯ",
            style = MaterialTheme.typography.headlineMedium,
            color = CyberText,
        )
        Text(
            text = "ПОПЫТОК ОСТАЛОСЬ: " + state.remainingAttempts,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )

        CurrentCodePanel(
            input = state.currentInput,
            accent = if (isDaily) NeonCyan else NeonGreen,
        )

        NumberPad(
            input = state.currentInput,
            enabled = !state.isBusy,
            onDigit = onAddDigit,
            onDelete = onDelete,
        )

        Button(
            onClick = onSubmit,
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonGreen,
                contentColor = Color(0xFF061910),
                disabledContainerColor = CyberOutline,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            Text("ПРОВЕРИТЬ КОД", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        }

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                color = NeonPink,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        // Only the history scrolls. The code slots, keypad and submit action
        // stay in place while the player inspects older guesses.
        GuessHistory(
            guesses = state.guesses,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CurrentCodePanel(input: String, accent: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("ТВОЯ КОМБИНАЦИЯ", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(4) { index ->
                    val digit = input.getOrNull(index)?.toString() ?: "·"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .background(CyberSurfaceRaised, RoundedCornerShape(10.dp))
                            .border(1.dp, CyberOutline, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = digit,
                            color = if (digit == "·") CyberOutline else accent,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberPad(
    input: String,
    enabled: Boolean,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "⌫"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.weight(1f).height(46.dp))
                    } else {
                        val isDelete = key == "⌫"
                        val canUse = enabled && if (isDelete) {
                            input.isNotEmpty()
                        } else {
                            input.length < 4 && key.first() !in input
                        }
                        OutlinedButton(
                            onClick = {
                                if (isDelete) onDelete() else onDigit(key.first())
                            },
                            enabled = canUse,
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberOutline),
                        ) {
                            Text(
                                text = key,
                                color = if (isDelete) NeonPink else CyberText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuessHistory(
    guesses: List<Guess>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "ИСТОРИЯ ПОПЫТОК",
            color = NeonCyan,
            style = MaterialTheme.typography.titleMedium,
            letterSpacing = 1.5.sp,
        )

        if (guesses.isEmpty()) {
            Text(
                text = "Здесь появятся твои комбинации и подсказки.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            guesses.forEach { guess ->
                GuessHistoryRow(guess = guess)
            }
        }
    }
}

@Composable
private fun GuessHistoryRow(guess: Guess) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, CyberOutline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = guess.attemptNumber.toString().padStart(2, '0'),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )
            Text(
                text = guess.guessCode,
                color = CyberText,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = guess.bulls.toString() + " бык.",
                color = NeonGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
            Text(
                text = guess.cows.toString() + " кор.",
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
    }
}
