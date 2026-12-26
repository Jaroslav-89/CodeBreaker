package com.jaroapps.codebreaker.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.ui.theme.CyberBackground
import com.jaroapps.codebreaker.ui.theme.CyberOutline
import com.jaroapps.codebreaker.ui.theme.CyberSurface
import com.jaroapps.codebreaker.ui.theme.CyberSurfaceRaised
import com.jaroapps.codebreaker.ui.theme.CyberText
import com.jaroapps.codebreaker.ui.theme.NeonCyan
import com.jaroapps.codebreaker.ui.theme.NeonGreen
import com.jaroapps.codebreaker.ui.theme.NeonPink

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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val landscapeLayout = maxWidth > maxHeight
        val compactLayout = maxHeight < 520.dp
        val ultraCompactLayout = maxHeight < 400.dp

        if (landscapeLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Left column: navigation, session context, current code and history.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        // In compact landscape, let the information/history side
                        // scroll independently while keeping the keypad fixed.
                        .then(
                            if (compactLayout) Modifier.verticalScroll(rememberScrollState())
                            else Modifier
                        ),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    GameHeader(
                        isDaily = isDaily,
                        isBusy = state.isBusy,
                        onHome = onHome,
                    )
                    Text(
                        text = if (isDaily) "ВЗЛОМ КОДА" else "ТРЕНИРОВОЧНАЯ СЕССИЯ",
                        style = MaterialTheme.typography.titleLarge,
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
                        compactLayout = true,
                    )
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = NeonPink,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                        )
                    }
                    if (compactLayout) {
                        GuessHistoryContent(guesses = state.guesses)
                    } else {
                        GuessHistory(
                            guesses = state.guesses,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            autoScrollToLatest = true,
                        )
                    }
                }

                // Right column: numeric keypad and primary submit action.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    NumberPad(
                        input = state.currentInput,
                        enabled = !state.isBusy,
                        onDigit = onAddDigit,
                        onDelete = onDelete,
                        compactLayout = compactLayout,
                        landscapeLayout = true,
                    )
                    SubmitCodeButton(
                        enabled = state.canSubmit,
                        compactLayout = true,
                        modifier = Modifier.fillMaxWidth(),
                        onSubmit = onSubmit,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (ultraCompactLayout) Modifier.verticalScroll(rememberScrollState())
                        else Modifier
                    )
                    .padding(
                        horizontal = if (compactLayout) 12.dp else 20.dp,
                        vertical = if (compactLayout) 2.dp else 12.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(if (compactLayout) 4.dp else 8.dp),
            ) {
                GameHeader(
                    isDaily = isDaily,
                    isBusy = state.isBusy,
                    onHome = onHome,
                )

                Text(
                    text = if (isDaily) "ВЗЛОМ КОДА" else "ТРЕНИРОВОЧНАЯ СЕССИЯ",
                    style = if (compactLayout) MaterialTheme.typography.titleLarge
                    else MaterialTheme.typography.headlineMedium,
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
                    compactLayout = compactLayout,
                )

                NumberPad(
                    input = state.currentInput,
                    enabled = !state.isBusy,
                    onDigit = onAddDigit,
                    onDelete = onDelete,
                    compactLayout = compactLayout,
                )

                SubmitCodeButton(
                    enabled = state.canSubmit,
                    compactLayout = compactLayout,
                    modifier = Modifier.fillMaxWidth(),
                    onSubmit = onSubmit,
                )

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage,
                        color = NeonPink,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                // On ultra-short portrait screens the whole column scrolls.
                if (ultraCompactLayout) {
                    GuessHistoryContent(guesses = state.guesses)
                } else {
                    GuessHistory(
                        guesses = state.guesses,
                        modifier = Modifier.weight(1f),
                        autoScrollToLatest = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun GameHeader(
    isDaily: Boolean,
    isBusy: Boolean,
    onHome: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = onHome, enabled = !isBusy) {
            Text("← НА ГЛАВНУЮ", color = NeonCyan, letterSpacing = 1.sp)
        }
        Text(
            text = if (isDaily) "КОД ДНЯ" else "ТРЕНИРОВКА",
            color = if (isDaily) NeonCyan else NeonGreen,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
private fun SubmitCodeButton(
    enabled: Boolean,
    compactLayout: Boolean,
    modifier: Modifier = Modifier,
    onSubmit: () -> Unit,
) {
    Button(
        onClick = onSubmit,
        enabled = enabled,
        modifier = modifier.height(if (compactLayout) 44.dp else 50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = NeonGreen,
            contentColor = Color(0xFF061910),
            disabledContainerColor = CyberOutline,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        Text("ПРОВЕРИТЬ КОД", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
    }
}

@Composable
private fun CurrentCodePanel(input: String, accent: Color, compactLayout: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(if (compactLayout) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactLayout) 4.dp else 8.dp),
        ) {
            Text(
                "ТВОЯ КОМБИНАЦИЯ",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = if (compactLayout) 10.sp else 12.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(4) { index ->
                    val digit = input.getOrNull(index)?.toString() ?: "·"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compactLayout) 36.dp else 50.dp)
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
    compactLayout: Boolean,
    landscapeLayout: Boolean = false,
) {
    val rows = when {
        landscapeLayout -> listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "⌫"),
        )
        compactLayout -> listOf(
            listOf("1", "2", "3", "4", "5"),
            listOf("6", "7", "8", "9", "0", "⌫"),
        )
        else -> listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "⌫"),
        )
    }
    val keyHeight = when {
        landscapeLayout -> 42.dp
        compactLayout -> 34.dp
        else -> 46.dp
    }

    Column(verticalArrangement = Arrangement.spacedBy(if (compactLayout) 4.dp else 6.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 4.dp else 8.dp),
            ) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.weight(1f).height(keyHeight))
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
                            modifier = Modifier.weight(1f).height(keyHeight),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberOutline),
                        ) {
                            Text(
                                text = key,
                                color = if (isDelete) NeonPink else CyberText,
                                fontSize = if (compactLayout) 16.sp else 20.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}
