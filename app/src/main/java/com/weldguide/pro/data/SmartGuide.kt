package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val density: Double,
        val meltingPoint: Int,
        val thermalConductivity: Double,
        val preheatMin: Int = 0,
        val interpassMax: Int = 250,
        val recommendedFiller: String = "",
        val notes: String = ""
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь (S235)", 7.85, 1500, 50.0, 0, 250, "ER70S-6", "Универсальная"),
        "carbon_steel" to Material("carbon_steel", "Углеродистая сталь", 7.85, 1490, 45.0, 50, 250, "ER70S-6"),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 8.0, 1450, 16.0, 0, 150, "ER308L", "Низкий HI"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 8.0, 1400, 15.0, 0, 150, "ER316L"),
        "stainless_410" to Material("stainless_410", "Нерж. 410", 7.8, 1480, 25.0, 150, 260, "ER410"),
        "aluminum_6061" to Material("aluminum_6061", "Алюминий 6061", 2.7, 660, 170.0, 0, 150, "ER4043", "Чистый газ, AC"),
        "aluminum_3003" to Material("aluminum_3003", "Алюминий 3003", 2.73, 655, 190.0, 0, 150, "ER4043"),
        "tool_steel_h13" to Material("tool_steel_h13", "Инструм. H13", 7.8, 1420, 28.0, 300, 400, "ER H13", "Преднагрев обязателен"),
        "invar_36" to Material("invar_36", "Инвар 36", 8.1, 1425, 10.0, 100, 200, "ERNiFe", "Низкое расширение"),
        "zirconium_702" to Material("zirconium_702", "Цирконий 702", 6.5, 1850, 22.0, 0, 100, "Zr", "Инертный газ, чистота"),
        "titanium" to Material("titanium", "Титан", 4.5, 1660, 20.0, 0, 100, "ERTi-2", "Строгая чистота"),
        "copper" to Material("copper", "Медь", 8.96, 1085, 400.0, 200, 300, "ERCu", "Высокая теплопроводность")
    )

    enum class Process { MIG, TIG, FCAW, SMAW, SAW, PLASMA, LASER }

    data class WeldParams(
        val process: Process,
        val current: Int,
        val voltage: Double,
        val wfs: Double,
        val travelSpeed: Double,
        val heatInput: Double,
        val polarity: String,
        val gas: String,
        val filler: String,
        val preheat: Int,
        val interpass: Int,
        val stickout: Int,
        val riskScore: Int,
        val tips: List<String>,
        val multiPass: Boolean
    )

    fun suggestProcess(materialId: String, thicknessMm: Double): Process {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        return when {
            mat.id.startsWith("aluminum") || mat.id == "titanium" || mat.id == "zirconium_702" -> Process.TIG
            thicknessMm < 2.0 -> Process.TIG
            thicknessMm < 6.0 -> Process.MIG
            thicknessMm < 12.0 -> Process.FCAW
            else -> Process.SAW
        }
    }

    fun calculate(
        materialId: String,
        thicknessMm: Double,
        process: Process? = null,
        goal: String = "balanced"
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val proc = process ?: suggestProcess(materialId, thicknessMm)
        val thick = thicknessMm.coerceIn(0.5, 50.0)

        val baseCurrent = when (proc) {
            Process.MIG -> (thick * 45).toInt().coerceIn(60, 350)
            Process.TIG -> (thick * 35).toInt().coerceIn(40, 250)
            Process.FCAW -> (thick * 50).toInt().coerceIn(80, 400)
            Process.SMAW -> (thick * 40).toInt().coerceIn(50, 300)
            Process.SAW -> (thick * 55).toInt().coerceIn(150, 600)
            else -> (thick * 40).toInt()
        }
        val current = when (goal) {
            "max_speed" -> (baseCurrent * 1.15).toInt()
            "min_hi" -> (baseCurrent * 0.85).toInt()
            "penetration" -> (baseCurrent * 1.1).toInt()
            else -> baseCurrent
        }

        val voltage = when (proc) {
            Process.MIG -> 18.0 + thick * 0.8
            Process.TIG -> 10.0 + thick * 0.4
            Process.FCAW -> 20.0 + thick * 0.6
            else -> 22.0 + thick * 0.5
        }.coerceIn(10.0, 40.0)

        val wfs = when (proc) {
            Process.MIG, Process.FCAW -> current / 25.0
            else -> 0.0
        }

        val travel = when (goal) {
            "max_speed" -> 35.0
            "min_hi" -> 25.0
            "quality" -> 15.0
            else -> 20.0
        } * (1.0 + thick / 20.0)

        val efficiency = when (proc) {
            Process.MIG -> 0.8
            Process.TIG -> 0.6
            Process.FCAW -> 0.85
            Process.SAW -> 0.95
            else -> 0.75
        }
        val hi = (voltage * current * 60 * efficiency) / (travel * 1000)

        val polarity = when (proc) {
            Process.TIG -> if (mat.id.startsWith("aluminum")) "AC" else "DCEN"
            else -> "DCEP"
        }

        val gas = when {
            mat.id.startsWith("aluminum") -> "100% Ar"
            mat.id.startsWith("stainless") -> "Ar + 2% CO2"
            proc == Process.MIG && mat.id.contains("steel") -> "Ar/CO2 82/18"
            else -> "Ar/CO2"
        }

        val risk = (hi * 10 + (if (thick > 15) 20 else 0) + (if (mat.preheatMin > 100) 15 else 0)).toInt().coerceIn(5, 95)

        val tips = mutableListOf<String>()
        if (mat.preheatMin > 0) tips += "Преднагрев ≥ ${mat.preheatMin}°C"
        if (hi > 2.5) tips += "Высокое тепловложение — контролируйте деформацию"
        if (mat.id.startsWith("aluminum")) tips += "Чистый газ, удалите оксид, AC"
        tips += "Учебные ориентиры, не WPS"

        return WeldParams(
            process = proc,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = String.format("%.1f", wfs).toDouble(),
            travelSpeed = String.format("%.1f", travel).toDouble(),
            heatInput = String.format("%.2f", hi).toDouble(),
            polarity = polarity,
            gas = gas,
            filler = mat.recommendedFiller,
            preheat = mat.preheatMin,
            interpass = mat.interpassMax,
            stickout = if (proc == Process.MIG) 15 else 10,
            riskScore = risk,
            tips = tips,
            multiPass = thick > 8
        )
    }

    data class Diagnosis(val defect: String, val probability: Int, val causes: List<String>, val fixes: List<String>)

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()
        if (s.contains("порист") || s.contains("porosity")) {
            results += Diagnosis("Пористость", 80, listOf("Влага", "Загрязнение"), listOf("Сухой газ", "Чистая поверхность"))
        }
        if (s.contains("трещин") || s.contains("crack")) {
            results += Diagnosis("Трещины", 70, listOf("Высокий HI", "Водород"), listOf("Снизить HI", "Преднагрев"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 75, listOf("Высокая скорость"), listOf("Снизить скорость"))
        }
        if (s.contains("брызг") || s.contains("spatter")) {
            results += Diagnosis("Брызги", 65, listOf("Неправильный газ"), listOf("Правильный газ"))
        }
        if (s.contains("прожог") || s.contains("burn")) {
            results += Diagnosis("Прожог", 70, listOf("Высокий ток"), listOf("Снизить ток"))
        }
        if (s.contains("непровар") || s.contains("lack")) {
            results += Diagnosis("Непровар", 60, listOf("Низкий ток"), listOf("Увеличить ток"))
        }
        if (s.contains("деформац") || s.contains("distort")) {
            results += Diagnosis("Деформация", 65, listOf("Высокий HI"), listOf("Снизить HI", "Зажимы"))
        }
        if (results.isEmpty()) {
            results += Diagnosis("Неопределённо", 30, listOf("Уточните симптомы"), listOf("Опишите подробнее"))
        }
        return results.sortedByDescending { it.probability }
    }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "keypad-numpad", "hmi-keys")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys")
        "keypad-numpad" -> listOf("kcp-overview")
        else -> emptyList()
    }

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val newEase = when {
            quality >= 4 -> ease + 0.1
            quality == 3 -> ease
            else -> max(1.3, ease - 0.2)
        }
        val interval = when (quality) {
            5 -> 6
            4 -> 3
            3 -> 1
            else -> 0
        }
        return newEase to interval
    }

    data class QuizQuestion(val question: String, val options: List<String>, val correctIndex: Int, val procedureId: String)

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completed.size.coerceAtMost(10)
        return if (lastTotal > 0 && lastScore * 1.0 / lastTotal < 0.6) base + 3 else base
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completed || weak.isNotEmpty() }
        if (pool.isEmpty()) return emptyList()
        return pool.shuffled().take(count.coerceAtMost(pool.size)).map { p ->
            val correct = p.subtitle
            val options = listOf(correct, "Другая тема A", "Другая тема B", "Другая тема C").shuffled()
            QuizQuestion(
                question = "Какая основная тема у процедуры «${p.title}»?",
                options = options,
                correctIndex = options.indexOf(correct),
                procedureId = p.id
            )
        }
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Учебный сертификат WeldGuide Pro\nПройдено процедур: ${completed.size}\nСерия дней: $streak\nПоследний квиз: $score/$total ($pct%)\n\nЭто учебное достижение, не квалификация сварщика."
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Для алюминия всегда используйте чистый аргон и удаляйте оксидную плёнку.",
            "Инструментальные стали (H13) требуют обязательного преднагрева 300°C+.",
            "Инвар имеет очень низкий коэффициент расширения — контролируйте HI.",
            "Тепловложение по EN 1011-1: HI = (U × I × 60 × η) / (v × 1000) кДж/мм.",
            "В T1 режиме всегда держите enabling в центральном положении."
        )
        return tips.random()
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        val incomplete = allProcedures.filter { it.id !in completed }
        return incomplete.firstOrNull()?.id ?: lastOpened
    }
}
