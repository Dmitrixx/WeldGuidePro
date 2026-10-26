package com.weldguide.pro.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.ui.theme.*

@Composable
fun QuizScreen(
    completedIds: Set<String>,
    onBack: () -> Unit
) {
    var questions by remember { mutableStateOf(SmartGuide.generateQuizQuestions(completedIds, 5)) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Нет пройденных процедур для квиза.", color = TextSecondary)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack) { Text("Назад") }
        }
        return
    }

    if (finished) {
        Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("Квиз завершён!", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(8.dp))
            Text("Результат: $score / ${questions.size}", color = KukaOrange, fontSize = 18.sp)
            Spacer(Modifier.height(24.dp))
            Button(onClick = {
                questions = SmartGuide.generateQuizQuestions(completedIds, 5)
                currentIndex = 0
                score = 0
                selected = null
                finished = false
            }) { Text("Ещё раз") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBack) { Text("Назад") }
        }
        return
    }

    val q = questions[currentIndex]

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel) {
            Row(Modifier.statusBarsPadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = TextPrimary)
                }
                Text("Учебный квиз ${currentIndex + 1}/${questions.size}", color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(q.question, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            q.options.forEachIndexed { idx, option ->
                val isSelected = selected == idx
                val isCorrect = idx == q.correctIndex
                val bg = when {
                    selected == null -> BgCard
                    isSelected && isCorrect -> Success.copy(0.2f)
                    isSelected && !isCorrect -> Danger.copy(0.2f)
                    isCorrect -> Success.copy(0.1f)
                    else -> BgCard
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    color = bg,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                    onClick = {
                        if (selected == null) {
                            selected = idx
                            if (isCorrect) score++
                        }
                    }
                ) {
                    Text(option, modifier = Modifier.padding(14.dp), color = TextPrimary)
                }
            }
        }

        Surface(color = BgPanel) {
            Row(Modifier.navigationBarsPadding().padding(12.dp), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = {
                        if (selected != null) {
                            if (currentIndex < questions.size - 1) {
                                currentIndex++
                                selected = null
                            } else {
                                finished = true
                            }
                        }
                    },
                    enabled = selected != null,
                    colors = ButtonDefaults.buttonColors(containerColor = KukaOrange)
                ) {
                    Text(if (currentIndex < questions.size - 1) "Далее" else "Завершить")
                }
            }
        }
    }
}
