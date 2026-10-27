package com.weldguide.pro.ui.screens

import com.weldguide.pro.data.allProcedures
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weldguide.pro.data.SmartGuide
import com.weldguide.pro.ui.theme.*
import com.weldguide.pro.viewmodel.ProgressViewModel

@Composable
fun QuizScreen(
    completedIds: Set<String>,
    progressVm: ProgressViewModel,
    onBack: () -> Unit
) {
    val weakCategories by progressVm.weakCategories.collectAsStateWithLifecycle()
    var questions by remember { mutableStateOf(SmartGuide.generateQuizQuestions(completedIds, SmartGuide.adaptiveQuizCount(completedIds, weakCategories, progressVm.lastQuizScore.value, progressVm.lastQuizTotal.value), weakCategories)) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }
    var wrongProcs by remember { mutableStateOf(setOf<String>()) }

    if (questions.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Нет пройденных процедур для квиза.", color = TextSecondary)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack) { Text("Назад") }
        }
        return
    }

    if (finished) {
        val weakCats = wrongProcs.mapNotNull { id -> allProcedures.find { it.id == id }?.category }.toSet()
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Квиз завершён!", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(8.dp))
            Text("Результат: $score / ${questions.size}", color = KukaOrange, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            val cert = SmartGuide.generateCertificateText(completedIds, progressVm.streakDays.value, score, questions.size)
            Text(cert, color = TextSecondary, fontSize = 12.sp)
            if (weakCats.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Слабые темы: ${weakCats.joinToString(", ")}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Text(
                    "На главном экране появятся рекомендации на повторение.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            } else {
                Spacer(Modifier.height(8.dp))
                Text("Отличный результат — слабых тем нет.", color = Success, fontSize = 14.sp)
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = {
                questions = SmartGuide.generateQuizQuestions(completedIds, SmartGuide.adaptiveQuizCount(completedIds, weakCategories, progressVm.lastQuizScore.value, progressVm.lastQuizTotal.value), weakCategories)
                currentIndex = 0
                score = 0
                selected = null
                finished = false
                wrongProcs = emptySet()
            }) { Text("Ещё раз") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBack) { Text("Назад") }
        }
        return
    }

    val q = questions[currentIndex]

    Column(Modifier.fillMaxSize()) {
        Surface(color = BgPanel) {
            Row(
                Modifier.statusBarsPadding().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = TextPrimary)
                }
                Text(
                    "Учебный квиз ${currentIndex + 1}/${questions.size}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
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
                            if (isCorrect) score++ else {
                                val procId = q.id.substringBefore("-")
                                wrongProcs = wrongProcs + procId
                            }
                        }
                    }
                ) {
                    Text(option, modifier = Modifier.padding(14.dp), color = TextPrimary)
                }
            }
        }

        Surface(color = BgPanel) {
            Row(
                Modifier.navigationBarsPadding().padding(12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        if (selected != null) {
                            if (currentIndex < questions.size - 1) {
                                currentIndex++
                                selected = null
                            } else {
                                finished = true
                                val weakCats = wrongProcs
                                    .mapNotNull { id -> allProcedures.find { it.id == id }?.category }
                                    .toSet()
                                progressVm.saveQuizResult(score, questions.size, weakCats)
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
