package com.jaroapps.codebreaker.presentation.rules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaroapps.codebreaker.ui.theme.CyberBackground
import com.jaroapps.codebreaker.ui.theme.CyberOutline
import com.jaroapps.codebreaker.ui.theme.CyberSurface
import com.jaroapps.codebreaker.ui.theme.CyberSurfaceRaised
import com.jaroapps.codebreaker.ui.theme.CyberText
import com.jaroapps.codebreaker.ui.theme.NeonAmber
import com.jaroapps.codebreaker.ui.theme.NeonCyan
import com.jaroapps.codebreaker.ui.theme.NeonGreen
import com.jaroapps.codebreaker.ui.theme.NeonPink

@Composable
fun RulesScreen(onBack: () -> Unit) {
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
            text = "ПРАВИЛА ИГРЫ",
            color = NeonCyan,
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            text = "Найди четыре разные цифры и их точный порядок.",
            color = CyberText,
            style = MaterialTheme.typography.titleMedium,
        )

        RulesCard(title = "КАК ИГРАТЬ", accent = NeonCyan) {
            RuleText("Компьютер задумывает код из четырёх различных цифр от 0 до 9.")
            RuleText("Твоя задача — угадать все четыре цифры и их порядок.")
            RuleText("Каждый ход состоит из четырёх разных цифр. Ноль может стоять на первом месте.")
            RuleText("У тебя есть не более 10 попыток, чтобы разгадать код.")
        }

        RulesCard(title = "БЫКИ И КОРОВЫ", accent = NeonGreen) {
            RuleText("Бык — цифра угадана и стоит на том же месте, что и в секретном коде.")
            RuleText("Корова — цифра есть в секретном коде, но в твоём ходе стоит на другом месте.")
            RuleText("Цифры, которых нет в секретном коде, не дают подсказки.")
        }

        RulesCard(title = "КОГДА ПАРТИЯ ЗАВЕРШАЕТСЯ", accent = NeonPink) {
            RuleText("Четыре быка означают победу: код полностью разгадан.")
            RuleText("Если после десятой попытки нет четырёх быков, партия завершается поражением.")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceRaised),
            border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(14.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "ПРИМЕР",
                    color = NeonAmber,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                )
                Text(
                    text = "Компьютер задумал:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                ExampleCodeRow(code = "0834", accent = NeonCyan)
                Text(
                    text = "Твой ход:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                ExampleCodeRow(code = "8134", accent = NeonGreen)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExampleResult(
                        modifier = Modifier.weight(1f),
                        count = "2",
                        label = "БЫКА",
                        accent = NeonGreen,
                    )
                    ExampleResult(
                        modifier = Modifier.weight(1f),
                        count = "1",
                        label = "КОРОВА",
                        accent = NeonCyan,
                    )
                }

                Text(
                    text = "Цифры 3 и 4 стоят на правильных местах — это 2 быка. Цифра 8 есть в секрете, но стоит на другом месте — это 1 корова. Цифры 1 нет в секрете, поэтому она не учитывается.",
                    color = CyberText,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 21.sp,
                )
            }
        }

        Text(
            text = "ПОДСКАЗКА: порядок цифр так же важен, как и сами цифры.",
            color = NeonAmber,
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
private fun RulesCard(
    title: String,
    accent: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                color = accent,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
            )
            content()
        }
    }
}

@Composable
private fun RuleText(text: String) {
    Text(
        text = "•  " + text,
        color = CyberText,
        style = MaterialTheme.typography.bodyMedium,
        lineHeight = 21.sp,
    )
}

@Composable
private fun ExampleCodeRow(code: String, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = code },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        code.forEach { digit ->
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(10.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = digit.toString(),
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExampleResult(
    modifier: Modifier,
    count: String,
    label: String,
    accent: Color,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = count,
                color = accent,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                color = CyberText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
