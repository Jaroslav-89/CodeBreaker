package com.example.codebreaker.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStatus
import com.example.codebreaker.domain.model.Guess
import com.example.codebreaker.presentation.game.GameRoute
import com.example.codebreaker.presentation.game.GameScreen
import com.example.codebreaker.presentation.game.GameUiState
import com.example.codebreaker.presentation.result.ResultScreen
import com.example.codebreaker.ui.theme.CodeBreakerTheme
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameScreensInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun resultHistoryCanBeExpandedAndCollapsed() {
        val session = completedTraining()
        val guess = Guess(
            id = 1L,
            sessionId = session.id,
            attemptNumber = 1,
            guessCode = "1234",
            bulls = 1,
            cows = 2,
            createdAtEpochMs = 10L,
        )

        composeRule.setContent {
            CodeBreakerTheme {
                ResultScreen(
                    session = session,
                    guesses = listOf(guess),
                    onNewTraining = {},
                    onHome = {},
                )
            }
        }

        composeRule.onNodeWithText("ИСТОРИЯ ПОПЫТОК").performClick()
        composeRule.onNodeWithText("СКРЫТЬ ИСТОРИЮ").assertIsDisplayed()
        composeRule.onNodeWithText("1234").assertIsDisplayed()
        composeRule.onNodeWithText("1 бык.").assertIsDisplayed()
        composeRule.onNodeWithText("2 кор.").assertIsDisplayed()

        composeRule.onNodeWithText("СКРЫТЬ ИСТОРИЮ").performClick()
        composeRule.onNodeWithText("1234").assertDoesNotExist()
    }

    @Test
    fun resultActionsRemainReachableOnShortViewport() {
        composeRule.setContent {
            CodeBreakerTheme {
                Box(Modifier.size(width = 360.dp, height = 320.dp)) {
                    ResultScreen(
                        session = completedTraining(),
                        guesses = emptyList(),
                        onNewTraining = {},
                        onHome = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("НА ГЛАВНУЮ")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun ultraShortGameViewportCanScrollToSubmitAction() {
        val activeSession = GameSession(
            id = "training:ultra-compact-ui",
            mode = GameMode.TRAINING,
            challengeDate = null,
            generatorVersion = 0,
            secretCode = "9876",
            status = GameStatus.IN_PROGRESS,
            attemptsCount = 0,
            startedAtEpochMs = 1L,
        )

        composeRule.setContent {
            CodeBreakerTheme {
                Box(Modifier.size(width = 360.dp, height = 340.dp)) {
                    GameScreen(
                        state = GameUiState(
                            route = GameRoute.GAME,
                            isLoading = false,
                            session = activeSession,
                        ),
                        onAddDigit = {},
                        onDelete = {},
                        onSubmit = {},
                        onHome = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun resultDisplaysTrainingStartError() {
        composeRule.setContent {
            CodeBreakerTheme {
                ResultScreen(
                    session = completedTraining(),
                    guesses = emptyList(),
                    errorMessage = "Не удалось открыть игру. Повторите попытку.",
                    onNewTraining = {},
                    onHome = {},
                )
            }
        }

        composeRule.onNodeWithText("Не удалось открыть игру. Повторите попытку.")
            .assertIsDisplayed()
    }

    @Test
    fun compactGameKeepsDigitKeysAndSubmitActionVisible() {
        val activeSession = GameSession(
            id = "training:compact-ui",
            mode = GameMode.TRAINING,
            challengeDate = null,
            generatorVersion = 0,
            secretCode = "9876",
            status = GameStatus.IN_PROGRESS,
            attemptsCount = 0,
            startedAtEpochMs = 1L,
        )

        composeRule.setContent {
            CodeBreakerTheme {
                Box(Modifier.size(width = 360.dp, height = 480.dp)) {
                    GameScreen(
                        state = GameUiState(
                            route = GameRoute.GAME,
                            isLoading = false,
                            session = activeSession,
                        ),
                        onAddDigit = {},
                        onDelete = {},
                        onSubmit = {},
                        onHome = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("0").assertIsDisplayed()
        composeRule.onNodeWithText("1").assertIsDisplayed()
        composeRule.onNodeWithText("9").assertIsDisplayed()
        composeRule.onNodeWithText("⌫").assertIsDisplayed()
        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД").assertIsDisplayed()
    }

    private fun completedTraining() = GameSession(
        id = "training:result-ui",
        mode = GameMode.TRAINING,
        challengeDate = null,
        generatorVersion = 0,
        secretCode = "9876",
        status = GameStatus.WON,
        attemptsCount = 2,
        startedAtEpochMs = 1L,
        finishedAtEpochMs = 2L,
    )
}
