package com.jaroapps.codebreaker.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.presentation.game.GameRoute
import com.jaroapps.codebreaker.presentation.game.GameScreen
import com.jaroapps.codebreaker.presentation.game.GameUiState
import com.jaroapps.codebreaker.presentation.navigation.CodeBreakerApp
import com.jaroapps.codebreaker.presentation.result.ResultScreen
import com.jaroapps.codebreaker.ui.theme.CodeBreakerTheme
import java.time.LocalDate
import org.junit.Assert.assertTrue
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
    fun ultraShortLandscapeGameKeepsSubmitAndHistoryAccessible() {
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

        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД").assertIsDisplayed()
        composeRule.onNodeWithText("ИСТОРИЯ ПОПЫТОК")
            .performScrollTo()
            .assertIsDisplayed()
        // The information column scrolls independently; the action column stays visible.
        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД").assertIsDisplayed()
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

    @Test
    fun portraitGameKeepsVerticalLayoutUntilDeviceRotates() {
        val activeSession = GameSession(
            id = "training:portrait-ui",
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
                Box(Modifier.size(width = 360.dp, height = 800.dp)) {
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

        composeRule.onNodeWithText("← НА ГЛАВНУЮ").assertIsDisplayed()
        composeRule.onNodeWithText("ТРЕНИРОВКА").assertIsDisplayed()
        composeRule.onNodeWithText("ТВОЯ КОМБИНАЦИЯ").assertIsDisplayed()
        composeRule.onNodeWithText("1").assertIsDisplayed()
        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД").assertIsDisplayed()
        composeRule.onNodeWithText("ИСТОРИЯ ПОПЫТОК").assertIsDisplayed()

        val combination = composeRule.onNodeWithText("ТВОЯ КОМБИНАЦИЯ")
            .fetchSemanticsNode().boundsInRoot
        val keypad = composeRule.onNodeWithText("1")
            .fetchSemanticsNode().boundsInRoot
        val submit = composeRule.onNodeWithText("ПРОВЕРИТЬ КОД")
            .fetchSemanticsNode().boundsInRoot
        val history = composeRule.onNodeWithText("ИСТОРИЯ ПОПЫТОК")
            .fetchSemanticsNode().boundsInRoot

        assertTrue("The keypad must stay below the combination in portrait.", keypad.center.y > combination.center.y)
        assertTrue("The submit action must stay below the keypad in portrait.", submit.center.y > keypad.center.y)
        assertTrue("The history must stay below the submit action in portrait.", history.center.y > submit.center.y)
    }

    @Test
    fun landscapeGameUsesTwoColumnsAndKeepsKeypadOnTheRight() {
        val activeSession = GameSession(
            id = "training:landscape-ui",
            mode = GameMode.TRAINING,
            challengeDate = null,
            generatorVersion = 0,
            secretCode = "9876",
            status = GameStatus.IN_PROGRESS,
            attemptsCount = 3,
            startedAtEpochMs = 1L,
        )
        val previousGuess = Guess(
            id = 1L,
            sessionId = activeSession.id,
            attemptNumber = 1,
            guessCode = "1234",
            bulls = 1,
            cows = 2,
            createdAtEpochMs = 2L,
        )

        composeRule.setContent {
            CodeBreakerTheme {
                Box(Modifier.size(width = 800.dp, height = 360.dp)) {
                    GameScreen(
                        state = GameUiState(
                            route = GameRoute.GAME,
                            isLoading = false,
                            session = activeSession,
                            guesses = listOf(previousGuess),
                        ),
                        onAddDigit = {},
                        onDelete = {},
                        onSubmit = {},
                        onHome = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("← НА ГЛАВНУЮ").assertIsDisplayed()
        composeRule.onNodeWithText("ТРЕНИРОВКА").assertIsDisplayed()
        composeRule.onNodeWithText("ТРЕНИРОВОЧНАЯ СЕССИЯ").assertIsDisplayed()
        composeRule.onNodeWithText("ПОПЫТОК ОСТАЛОСЬ: 7").assertIsDisplayed()
        composeRule.onNodeWithText("ТВОЯ КОМБИНАЦИЯ").assertIsDisplayed()
        composeRule.onNodeWithText("ИСТОРИЯ ПОПЫТОК")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("1234")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("0").assertIsDisplayed()
        // Scrolling the left information column must not hide the right-side controls.
        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД").assertIsDisplayed()
        composeRule.onNodeWithText("⌫").assertIsDisplayed()
        composeRule.onNodeWithText("ПРОВЕРИТЬ КОД").assertIsDisplayed()

        val leftColumn = composeRule.onNodeWithText("ТРЕНИРОВОЧНАЯ СЕССИЯ")
            .fetchSemanticsNode().boundsInRoot
        val rightColumn = composeRule.onNodeWithText("ПРОВЕРИТЬ КОД")
            .fetchSemanticsNode().boundsInRoot
        assertTrue("The keypad/submit column must be on the right.", rightColumn.center.x > leftColumn.center.x)
    }

    @Test
    fun rulesCanBeOpenedFromHomeAndShowWorkedExample() {
        composeRule.setContent {
            var state by remember { mutableStateOf(GameUiState(isLoading = false)) }
            CodeBreakerTheme {
                CodeBreakerApp(
                    state = state,
                    onStartDaily = {},
                    onStartTraining = {},
                    onAddDigit = {},
                    onDeleteDigit = {},
                    onSubmitGuess = {},
                    onOpenStatistics = {},
                    onOpenRules = { state = state.copy(route = GameRoute.RULES) },
                    onHome = { state = state.copy(route = GameRoute.HOME) },
                )
            }
        }

        composeRule.onNodeWithText("ПРАВИЛА ИГРЫ").performClick()
        composeRule.onNodeWithText("ПРИМЕР").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Компьютер задумал:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Твой ход:").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("0834").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithContentDescription("8134").performScrollTo().assertIsDisplayed()
        // The four visual digits must be exposed as one complete code to TalkBack,
        // not as four additional standalone text nodes.
        composeRule.onNodeWithText("0").assertDoesNotExist()
        composeRule.onNodeWithText("8").assertDoesNotExist()
        composeRule.onNodeWithText("БЫКА").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("КОРОВА").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(
            "Цифры 3 и 4 стоят на правильных местах — это 2 быка. Цифра 8 есть в секрете, но стоит на другом месте — это 1 корова. Цифры 1 нет в секрете, поэтому она не учитывается."
        ).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("← НА ГЛАВНУЮ").performScrollTo().performClick()
        composeRule.onNodeWithText("CODE BREAKER").assertIsDisplayed()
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
