package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object SmartGuide {

    data class WeldParams(
        val process: String,
        val currentA: String,
        val voltageV: String,
        val wireSpeed: String,
        val gas: String,
        val notes: String,
        val heatInputNote: String = "",
        val travelSpeedNote: String = "",
        val stickOutNote: String = "",
        val gasFlowNote: String = "",
        val polarityNote: String = ""
    )

    data class DiagnosisResult(
        val severity: String, // low | medium | high
        val likelyCauses: List<String>,
        val checks: List<String>,
        val relatedProcedureIds: List<String>
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String,
        val explanation: String = ""
    )

    // --- SM-2-like spaced repetition ---
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val intervalDays = when {
            q < 3 -> 1
            else -> max(1, (ease * (q / 5.0) * 3).toInt())
        }
        return newEase to intervalDays
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>
    ): String {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val due = allProcedures.filter { proc ->
            val last = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = max(1, (ease * 2).toInt())
            (today - last) >= interval && proc.id !in completedIds
        }

        if (due.isNotEmpty()) {
            val next = due.minByOrNull { lastReviewed[it.id] ?: 0L }
            return "Пора повторить: ${next?.title ?: "урок"} (due review, SM-2)"
        }

        if (weakCategories.isNotEmpty()) {
            val weakProc = allProcedures.firstOrNull { it.category in weakCategories && it.id !in completedIds }
            if (weakProc != null) return "Слабая тема: ${weakProc.title} (${weakProc.category})"
        }

        val unfinished = allProcedures.firstOrNull { it.id !in completedIds }
        if (unfinished != null) return "Продолжить обучение: ${unfinished.title}"

        if (streak >= 3) return "Отличная серия $streak дней! Пройдите квиз или симулятор."
        return "Все процедуры пройдены. Практикуйтесь на пульте KCP2."
    }

    // ... (truncated for this example call; in real it would be full)
}