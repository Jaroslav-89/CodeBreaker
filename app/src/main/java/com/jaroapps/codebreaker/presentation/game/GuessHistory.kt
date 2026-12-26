package com.jaroapps.codebreaker.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.ui.theme.CyberOutline
import com.jaroapps.codebreaker.ui.theme.CyberSurface
import com.jaroapps.codebreaker.ui.theme.CyberText
import com.jaroapps.codebreaker.ui.theme.NeonCyan
import com.jaroapps.codebreaker.ui.theme.NeonGreen

/**
 * Scrollable in-game history. New feedback is brought into view after each
 * submitted guess, including when a saved game is resumed.
 */
@Composable
fun GuessHistory(
    guesses: List<Guess>,
    modifier: Modifier = Modifier,
    autoScrollToLatest: Boolean = true,
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(guesses.size) {
        if (autoScrollToLatest) {
            withFrameNanos { }
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState),
    ) {
        GuessHistoryContent(guesses = guesses)
    }
}

/**
 * Non-scrollable history content for screens that already own a scroll area.
 */
@Composable
fun GuessHistoryContent(guesses: List<Guess>) {
    Column(
        modifier = Modifier.fillMaxWidth(),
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
