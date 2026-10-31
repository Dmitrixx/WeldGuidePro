package com.weldguide.pro.data

import kotlin.math.roundToInt

/**
 * SmartGuide — офлайн умный слой WeldGuide Pro v1.42.0.
 * Максимально точные эмпирические рекомендации (HI по EN 1011),
 * расширенная диагностика KUKA + дефекты сварки, синонимный поиск,
 * SM-2+ nextBestAction, predictIssues, adaptive quiz.
 * Учебные ориентиры, НЕ заменяют WPS, документацию KUKA и оценку рисков.
 */
object SmartGuide {

    data class WeldParams(
        val process: String,
        val currentA: String,
        val voltageV: String,
        val gas: String,
        val wireSpeed: String,
        val notes: String,
        val heatInputNote: String,
        val travelSpeedNote: String,
        val stickOutNote: String,
        val gasFlowNote: String,
        val polarityNote: String,
        val adjustmentHint: String,
        val pulseNote: String,
        val confidence: String,
        val predictedIssues: List<String> = emptyList()
    )

    data class DiagnosisResult(
        val severity: String,
        val confidence: Int,
        val likelyCauses: List<String>,
        val checks: List<String>,
        val recommendedFix: String,
        val relatedProcedureIds: List<String> = emptyList()
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    // Синонимы для умного поиска
    private val synonyms = mapOf(
        "e-stop" to listOf("аварии", "emergency", "стоп", "estop", "safety"),
        "mastering" to listOf("мастер", "battery", "батарея", "rdc", "284", "285", "286"),
        "пористость" to listOf("porosity", "pore", "поры", "порист"),
        "подрез" to listOf("undercut", "подрезы"),
        "брызги" to listOf("spatter", "брызг"),
        "непровар" to listOf("lack of fusion", "lof", "fusion", "непровар"),
        "tcp" to listOf("tool", "центр", "инструмент"),
        "following" to listOf("1445", "ошибка слежения", "перегруз"),
        "drives" to listOf("310", "приводы", "safety circuit"),
        "режим" to listOf("mode", "t1", "t2", "aut", "режимы"),
        "enabling" to listOf("разрешающий", "enabling switch", "три позиции")
    )

    // ---------- Поиск (синонимы + веса) ----------
    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.trim().lowercase()
        val expanded = expandQuery(q)
        return allProcedures.mapNotNull { proc ->
            val score = scoreProcedure(proc, q, expanded)
            if (score > 0) proc to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    private fun expandQuery(q: String): Set<String> {
        val words = q.split(Regex("\\s+")).filter { it.length > 1 }.toMutableSet()
        synonyms.forEach { (key, vals) ->
            if (q.contains(key) || vals.any { q.contains(it) }) {
                words.add(key)
                words.addAll(vals)
            }
        }
        return words
    }

    private fun scoreProcedure(proc: Procedure, q: String, expanded: Set<String>): Int {
        var s = 0
        val title = proc.title.lowercase()
        val sub = proc.subtitle.lowercase()
        val cat = proc.category.lowercase()
        if (title.contains(q)) s += 14
        if (sub.contains(q)) s += 8
        if (cat.contains(q)) s += 5
        expanded.forEach { word ->
            if (title.contains(word)) s += 4
            if (sub.contains(word)) s += 2
            if (cat.contains(word)) s += 2
        }
        proc.steps.forEach { step ->
            val st = step.title.lowercase()
            val tx = step.text.lowercase()
            if (st.contains(q) || tx.contains(q)) s += 5
            step.checks.forEach { if (it.lowercase().contains(q)) s += 4 }
            step.legend.forEach {
                if (it.title.lowercase().contains(q) || it.desc.lowercase().contains(q)) s += 3
            }
            expanded.forEach { word ->
                if (st.contains(word) || tx.contains(word)) s += 1
            }
        }
        return s
    }

    // ---------- Следующее лучшее действие (SM-2+) ----------
    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: List<Pair<Int, Int>>
    ): String {
        val today = java.time.LocalDate.now(java.time.ZoneId.systemDefault()).toEpochDay()
        val avgQuiz = if (quizHistory.isNotEmpty()) {
            quizHistory.map { it.first.toDouble() / it.second.coerceAtLeast(1) }.average()
        } else 1.0

        val due = allProcedures.filter { proc ->
            val reviewed = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = (ease * 2.0).toLong().coerceIn(1, 30)
            reviewed == 0L || (today - reviewed) >= interval
        }

        val weakDue = due.filter { it.category in weakCategories }
        val neverDone = allProcedures.filter { it.id !in completedIds }
        val candidate = weakDue.firstOrNull()
            ?: due.firstOrNull()
            ?: neverDone.firstOrNull()

        val quizHint = when {
            avgQuiz < 0.65 -> " Квиз <65% — срочно повтори основы и слабые темы."
            avgQuiz < 0.80 -> " Квиз ниже 80% — закрепи материал."
            else -> ""
        }
        val streakMsg = when {
            streak > 7 -> "Огненная серия $streak дн.!"
            streak > 3 -> "Хорошая серия $streak дн."
            streak > 0 -> "Серия $streak дн."
            else -> "Начни серию"
        }

        return when {
            candidate != null && candidate.category in weakCategories ->
                "Слабая тема: «${candidate.title}» (${candidate.category}). $streakMsg$quizHint"
            candidate != null && candidate.id !in completedIds ->
                "Новое: «${candidate.title}». $streakMsg$quizHint"
            candidate != null ->
                "Повтор: «${candidate.title}». $streakMsg$quizHint"
            else -> "Все основные пройдены. Квиз, симулятор или калькулятор.$quizHint"
        }
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Перед AUT всегда проверяй программу в T1 и зону безопасности.",
            "Enabling switch — только среднее положение в T1/T2. Паника = полный стоп.",
            "HI (кДж/мм) = (U × I × 60) / (v × 1000), v в мм/мин. Контролируй на тонком.",
            "Пористость чаще от влаги, грязи или плохого газа. Чисти и суши.",
            "Following error 1445 — обычно механика, нагрузка или настройка динамики.",
            "TCP (tool center point) должен быть точным для точной сварки.",
            "В overhead и vertical снижай ток и скорость на 10–20%.",
            "E-STOP красный — всегда доступен. Не полагайся только на softkeys.",
            "Multi-pass: первый проход с меньшим HI, последующие — с проплавлением.",
            "Алюминий: AC или импульс, чистый аргон, тщательная подготовка поверхности.",
            "Ошибка 284/285/286 — низкое напряжение батареи PM. Замени батареи mastering.",
            "Код 310 — цепь безопасности drives not ready. Проверь X11 и E-STOP.",
            "Всегда начинай с нижней границы тока и поднимай по проплавлению.",
            "Stick-out 10–15 мм для MIG — стабильнее дуга, меньше брызг.",
            "Код 106 — mastering required. Выполни mastering всех осей после батареи.",
            "Код 314 — проблема энкодера/кабеля. Проверь разъёмы и батарею RDC.",
            "Arc blow: магнитные поля. Меняй полярность, угол, заземление или последовательность.",
            "Burn-through на тонком: снижай ток, повышай скорость, используй импульс.",
            "Wire stick: слишком низкий ток/напряжение или грязная проволока/контакт.",
            "После смены tool всегда проверяй TCP 4- или 6-точечным методом."
        )
        val weakTip = if (weakCategories.isNotEmpty())
            " Слабые: ${weakCategories.take(2).joinToString()}. Повтори."
        else ""
        return tips[streak % tips.size] + weakTip
    }

    // ---------- Калькулятор (v1.42 — правильный HI, ranges, predict) ----------
    fun recommendWeldParams(
        material: String,
        process: String,
        thicknessMm: Double,
        wireDiaMm: Double,
        position: String,
        jointType: String
    ): WeldParams {
        val mat = material.lowercase()
        val proc = process.uppercase()
        val posFactor = when (position.lowercase()) {
            "overhead" -> 0.70
            "vertical" -> 0.80
            "horizontal" -> 0.90
            else -> 1.0
        }
        val jointFactor = when (jointType.lowercase()) {
            "fillet" -> 1.10
            "lap" -> 1.05
            else -> 1.0
        }
        val multiPass = thicknessMm > 5.0

        val baseAmpPerMm = when {
            mat.contains("alum") || mat.contains("алюм") -> if (proc == "TIG") 28.0 else 36.0
            mat.contains("stain") || mat.contains("нерж") -> if (proc == "TIG") 24.0 else 29.0
            mat.contains("galv") || mat.contains("оцинк") -> if (proc == "TIG") 26.0 else 32.0
            else -> if (proc == "TIG") 27.0 else 34.0
        }
        val wireFactor = when {
            wireDiaMm <= 0.8 -> 0.80
            wireDiaMm <= 0.9 -> 0.90
            wireDiaMm >= 1.2 -> 1.15
            wireDiaMm >= 1.6 -> 1.25
            else -> 1.0
        }

        var amps = (thicknessMm * baseAmpPerMm * wireFactor * posFactor * jointFactor)
            .coerceIn(30.0, 320.0)
        if (multiPass) amps *= 0.85

        val volts = when (proc) {
            "TIG" -> 11.0 + amps * 0.027
            "FCAW" -> 17.0 + amps * 0.037
            else -> 15.0 + amps * 0.040
        }.coerceIn(12.0, 35.0)

        val rangeA = "${(amps * 0.80).roundToInt()}–${(amps * 1.20).roundToInt()}"
        val rangeV = "${"%.1f".format(volts * 0.88)}–${"%.1f".format(volts * 1.12)}"

        val gas = when {
            mat.contains("alum") -> "100% Ar (или Ar+He)"
            mat.contains("stain") -> "Ar + 1–2% CO2 / 98/2"
            proc == "FCAW" -> "CO2 или Ar/CO2 75/25"
            else -> "Ar/CO2 80/20 или 92/8"
        }
        val wfs = when (proc) {
            "TIG" -> "—"
            else -> "${(amps * 0.10).roundToInt()}–${(amps * 0.18).roundToInt()} м/мин"
        }

        val travelCmMin = (22.0 * posFactor * if (thicknessMm < 2.0) 1.15 else 1.0).roundToInt().coerceIn(12, 50)
        val travelMmMin = travelCmMin * 10.0
        val hi = (volts * amps * 60.0) / (travelMmMin * 1000.0)

        val confidence = when {
            thicknessMm in 1.0..8.0 && proc in listOf("MIG", "TIG") &&
                (mat.contains("steel") || mat.contains("stain") || mat.isBlank()) ->
                "высокая (типовые условия)"
            thicknessMm in 0.8..12.0 -> "средняя-высокая"
            else -> "средняя (ориентир, проверяй на образце)"
        }

        val predicted = predictIssues(material, process, thicknessMm, position, amps, volts, hi)

        return WeldParams(
            process = proc,
            currentA = "$rangeA А",
            voltageV = "$rangeV В",
            gas = gas,
            wireSpeed = wfs,
            notes = "Ориентир для ${thicknessMm} мм, $position, $jointType. Начинай с нижней границы, поднимай по проплавлению.",
            heatInputNote = "HI ≈ ${"%.2f".format(hi)} кДж/мм при ~$travelCmMin см/мин (формула EN 1011). На тонком держи ниже.",
            travelSpeedNote = "Скорость ~$travelCmMin см/мин. Выше → меньше HI, риск непровара; ниже → больше тепла/деформация.",
            stickOutNote = "Вылет 10–15 мм (MIG/FCAW). Короче — стабильнее дуга, меньше брызг.",
            gasFlowNote = "10–18 л/мин. Защищай от сквозняка. На алюминии часто выше.",
            polarityNote = when {
                proc == "TIG" && (mat.contains("alum") || mat.contains("алюм")) -> "AC"
                proc == "TIG" -> "DCEN (DC-)"
                else -> "DCEP (DC+)"
            },
            adjustmentHint = if (multiPass)
                "Multi-pass (>5 мм): корневой проход мягче (меньше HI), заполнение/облицовка — с хорошим проплавлением."
            else "Один проход — следи за проплавлением и формой шва. Не гонись за скоростью.",
            pulseNote = if (mat.contains("alum") || thicknessMm < 2.5)
                "Рекомендуется импульс для контроля тепла, брызг и проплавления."
            else "Импульс опционален (контроль брызг и HI).",
            confidence = confidence,
            predictedIssues = predicted
        )
    }

    fun predictIssues(
        material: String,
        process: String,
        thicknessMm: Double,
        position: String,
        amps: Double,
        volts: Double,
        hi: Double
    ): List<String> {
        val issues = mutableListOf<String>()
        val mat = material.lowercase()
        if (thicknessMm < 1.5 && amps > 90) issues.add("Риск burn-through — снизь ток или увеличь скорость")
        if (hi > 1.5 && thicknessMm < 3.0) issues.add("Высокий HI для тонкого металла — риск деформации/прожога")
        if (position.lowercase() in listOf("overhead", "vertical") && amps > 180)
            issues.add("Высокий ток в $position — возможны подрезы и стекание")
        if (mat.contains("alum") && process.uppercase() == "MIG")
            issues.add("Алюминий MIG — чаще брызги и пористость без импульса")
        if (volts / amps > 0.25 && process.uppercase() != "TIG")
            issues.add("Высокое отношение V/A — длинная дуга, брызги")
        if (issues.isEmpty()) issues.add("Параметры в разумном диапазоне — проверяй на образце")
        return issues
    }

    // ---------- Диагностика (v1.42 расширенная) ----------
    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.trim().lowercase()
        if (s.isBlank()) return DiagnosisResult("низкая", 0, listOf("Пустой запрос"), emptyList(), "Введите код или симптом.")

        when {
            s.contains("106") || (s.contains("mastering") && s.contains("required")) ->
                return DiagnosisResult("высокая", 93,
                    listOf("Mastering required (потеря или после батареи)", "Нужен полный mastering осей"),
                    listOf("Проверь батареи PM/RDC", "Выполни mastering всех осей", "Сверь zero marks"),
                    "Выполни mastering. Только обученный персонал.",
                    listOf("kcp-overview", "mode-switch"))
            s.contains("284") || (s.contains("pm1") && s.contains("battery")) ->
                return DiagnosisResult("средняя", 94,
                    listOf("Низкое напряжение батареи PM1 (Accu <22V)", "Старая батарея mastering"),
                    listOf("Проверь батареи на PM1", "Замени при необходимости", "После замены — mastering"),
                    "Замени батареи PM1 и выполни полный mastering.",
                    listOf("kcp-overview"))
            s.contains("285") || s.contains("286") ->
                return DiagnosisResult("средняя", 92,
                    listOf("Низкое напряжение батареи PM2/PM3 (оси)"),
                    listOf("Проверь батареи PM2/PM3", "Замени", "Mastering осей"),
                    "Замени батареи и перемастери оси.")
            s.contains("314") || (s.contains("encoder") && (s.contains("battery") || s.contains("cable"))) ->
                return DiagnosisResult("средняя", 88,
                    listOf("Проблема энкодера / кабеля / батареи RDC", "Потеря сигнала позиции"),
                    listOf("Проверь разъёмы энкодера", "Кабель RDC", "Батарею RDC", "Mastering"),
                    "Проверь соединения и батарею RDC, затем mastering.")
            s.contains("310") || s.contains("drives not ready") || s.contains("safety circuit") ->
                return DiagnosisResult("высокая", 90,
                    listOf("Цепь безопасности drives not ready", "Проблема X11 / safety"),
                    listOf("Проверь X11 разъём", "Все E-STOP отпущены", "Ограждения закрыты", "24V на safety"),
                    "Проверь цепь безопасности. Не сбрасывай без выяснения причины.",
                    listOf("mode-switch"))
            s.contains("1445") || s.contains("following") ->
                return DiagnosisResult("средняя", 87,
                    listOf("Перегрузка оси", "Механическое сопротивление", "Неверные параметры динамики", "Проблема редуктора/двигателя"),
                    listOf("Проверь нагрузку и внешние усилия", "Jog по осям отдельно", "Смотри актуальные значения в HMI", "Mastering при необходимости"),
                    "Сними нагрузку, проверь механику, при необходимости перемастери. Учебно.")
            s.contains("tcp") || (s.contains("tool") && (s.contains("point") || s.contains("center"))) ->
                return DiagnosisResult("средняя", 85,
                    listOf("Неточный TCP", "Смещение инструмента", "Неверный tool number"),
                    listOf("Проверь активный tool", "Пересчитай TCP 4- или 6-точечным методом", "Сверь с эталоном"),
                    "Выполни калибровку TCP. Точный TCP критичен для сварки.")
            s.contains("battery") || s.contains("mastering") || s.contains("мастер") ->
                return DiagnosisResult("высокая", 91,
                    listOf("Разряжена батарея mastering", "Потеря mastering после отключения", "Проблема RDC"),
                    listOf("Проверь батарею на RDC/PM", "Выполни mastering всех осей", "Сверь позиции после"),
                    "Замени батарею (если применимо) и выполни полный mastering.")
            s.contains("e-stop") || s.contains("emergency") || s.contains("аварии") || s.contains("404") ||
                (s.contains("safety") && s.contains("stop")) ->
                return DiagnosisResult("критическая", 96,
                    listOf("Нажата E-STOP", "Цепь безопасности разомкнута", "Ограждение / световая завеса", "Внешний E-STOP"),
                    listOf("Проверь все E-STOP", "Сбрось safety circuit", "Закрой ограждения", "Проверь X11"),
                    "Не сбрасывай без выяснения причины. Безопасность превыше всего.",
                    listOf("kcp-overview", "mode-switch"))
            s.contains("black") || s.contains("no display") || s.contains("чёрный экран") || s.contains("нет изображения") ->
                return DiagnosisResult("средняя", 78,
                    listOf("Проблема подсветки/LCD", "Кабель KCP", "Версия mismatch", "Питание"),
                    listOf("Проверь кабель", "Попробуй другой KCP если есть", "Смотри backlight под углом", "Версии KSS/KCP"),
                    "Проверь подключение и версии. Учебно.")
        }

        when {
            s.contains("порист") || s.contains("porosity") || s.contains("pore") || s.contains("поры") ->
                return DiagnosisResult("средняя", 90,
                    listOf("Влага в проволоке/флюсе", "Грязь/масло на детали", "Недостаточный расход газа", "Сквозняк"),
                    listOf("Просуши проволоку", "Зачисти зону", "Проверь газ и сопло", "Защити от ветра"),
                    "Устрани источник влаги/загрязнения, увеличь защиту газом.")
            s.contains("горяч") && s.contains("трещ") || s.contains("hot crack") ->
                return DiagnosisResult("высокая", 85,
                    listOf("Горячие трещины (S, P, низкий Mn, форма шва)"),
                    listOf("Проверь химию металла", "Форму шва (не глубокий узкий)", "Контроль HI"),
                    "Химия + форма шва + HI. Избегай глубоких узких швов.")
            s.contains("холодн") || s.contains("cold crack") || (s.contains("трещин") && !s.contains("горяч")) ->
                return DiagnosisResult("высокая", 86,
                    listOf("Холодные трещины (водород, жёсткость, охлаждение)"),
                    listOf("Сушка материалов", "Подогрев", "Низководородные электроды/проволока", "Контроль последовательности"),
                    "Сушка, подогрев, низкий водород, мягкая последовательность.")
            s.contains("подрез") || s.contains("undercut") ->
                return DiagnosisResult("средняя", 84,
                    listOf("Слишком высокий ток/скорость", "Неправильный угол горелки", "Длинная дуга"),
                    listOf("Снизь ток или скорость", "Угол 10–15° в сторону шва", "Короткая дуга"),
                    "Уменьши тепловую нагрузку на кромку.")
            s.contains("брызг") || s.contains("spatter") ->
                return DiagnosisResult("низкая", 80,
                    listOf("Неверный stick-out", "Загрязнённая поверхность", "Неоптимальные параметры V/A"),
                    listOf("Stick-out 10–15 мм", "Зачисти", "Подбери V/A, попробуй импульс"),
                    "Оптимизируй параметры и защиту.")
            s.contains("непровар") || s.contains("lack of fusion") || s.contains("lof") || s.contains("fusion") ->
                return DiagnosisResult("высокая", 88,
                    listOf("Низкий ток / высокая скорость", "Неправильный угол", "Грязь/окалина", "Слишком длинная дуга"),
                    listOf("Увеличь ток", "Снизь скорость", "Зачисти", "Правильный угол и короткая дуга"),
                    "Обеспечь проплавление: ток, скорость, подготовка.")
            s.contains("прожог") || s.contains("burn") || s.contains("burn-through") || s.contains("burn through") ->
                return DiagnosisResult("средняя", 87,
                    listOf("Слишком высокий ток / низкая скорость", "Тонкий металл", "Большой зазор"),
                    listOf("Снизь ток", "Увеличь скорость", "Импульс", "Подложка / меньший зазор"),
                    "Снизь тепловой ввод. Импульс помогает на тонком.")
            s.contains("arc blow") || s.contains("дуговой") && s.contains("сдув") || s.contains("магнит") ->
                return DiagnosisResult("средняя", 82,
                    listOf("Магнитные поля (остаточная намагниченность, заземление)", "Длинная дуга"),
                    listOf("Измени положение заземления", "Угол горелки", "Полярность", "Последовательность сварки"),
                    "Перенеси массу, измени угол/последовательность, короткая дуга.")
            s.contains("wire stick") || s.contains("прилип") || s.contains("залип") || (s.contains("stick") && s.contains("wire")) ->
                return DiagnosisResult("средняя", 83,
                    listOf("Слишком низкий ток/напряжение", "Грязная проволока или контактный наконечник", "Неверный stick-out"),
                    listOf("Подними ток/напряжение", "Зачисти наконечник и проволоку", "Stick-out 10–15 мм"),
                    "Оптимизируй параметры старта и чистоту.")
            s.contains("деформац") || s.contains("warp") || s.contains("distortion") ->
                return DiagnosisResult("средняя", 81,
                    listOf("Высокий HI", "Несимметричная последовательность", "Жёсткая фиксация"),
                    listOf("Снизь HI", "Симметричная сварка", "Прихватки / приспособления", "Охлаждение"),
                    "Контроль HI и последовательности. Прихватки помогают.")
        }

        return DiagnosisResult("низкая", 40,
            listOf("Симптом не распознан точно"),
            listOf("Уточни код (106, 284, 310, 314, 1445…) или дефект (пористость, подрез, непровар, arc blow)"),
            "Попробуй более точный запрос или открой соответствующую процедуру.")
    }

    fun relatedProcedures(procedureId: String, limit: Int = 4): List<Procedure> {
        val current = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.id != procedureId }
            .sortedByDescending { scoreRelated(current, it) }
            .take(limit)
    }

    private fun scoreRelated(a: Procedure, b: Procedure): Int {
        var s = 0
        if (a.category == b.category) s += 5
        val aWords = (a.title + " " + a.subtitle).lowercase().split(" ").filter { it.length > 3 }
        val bText = (b.title + " " + b.subtitle).lowercase()
        aWords.forEach { if (bText.contains(it)) s += 2 }
        return s
    }

    fun generateQuizQuestions(count: Int = 8, focusCategories: Set<String> = emptySet()): List<QuizQuestion> {
        val pool = allProcedures.filter { focusCategories.isEmpty() || it.category in focusCategories }
            .ifEmpty { allProcedures }
        val questions = mutableListOf<QuizQuestion>()
        val used = mutableSetOf<String>()

        for (proc in pool.shuffled()) {
            if (questions.size >= count) break
            proc.steps.forEach { step ->
                if (questions.size >= count) return@forEach
                if (step.checks.isNotEmpty() && proc.id !in used) {
                    val correct = step.checks.random()
                    val distractors = allProcedures.flatMap { it.steps.flatMap { st -> st.checks } }
                        .filter { it != correct }.distinct().shuffled().take(3)
                    if (distractors.size >= 2) {
                        val options = (distractors + correct).shuffled()
                        questions.add(QuizQuestion(
                            question = "Что важно проверить в «${step.title}» (${proc.title})?",
                            options = options,
                            correctIndex = options.indexOf(correct),
                            procedureId = proc.id
                        ))
                        used.add(proc.id)
                    }
                }
            }
        }
        if (questions.size < count) {
            val generics = listOf(
                QuizQuestion("Какое положение enabling в T1/T2?", listOf("Отпущено", "Среднее (центр)", "Паника", "Любое"), 1, "kcp-overview"),
                QuizQuestion("Что делать перед переходом в AUT?", listOf("Сразу Start", "Проверить в T1 и зону", "Выключить drives", "Сменить tool"), 1, "mode-switch"),
                QuizQuestion("Формула Heat Input (кДж/мм)?", listOf("(U×I)/v", "(U×I×60)/(v×1000)", "U×I×v", "Только ток"), 1, "kcp-overview"),
                QuizQuestion("Типичный stick-out для MIG?", listOf("3–5 мм", "10–15 мм", "25–30 мм", "Не важен"), 1, "kcp-overview")
            )
            questions.addAll(generics.filter { q -> questions.none { it.question == q.question } }.take(count - questions.size))
        }
        return questions.take(count)
    }

    fun certificateText(score: Int, total: Int, streak: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        val level = when {
            pct >= 90 -> "Отлично"
            pct >= 75 -> "Хорошо"
            pct >= 60 -> "Удовлетворительно"
            else -> "Нужно повторить"
        }
        return "Сертификат обучения WeldGuide Pro\nРезультат: $score/$total ($pct%) — $level\nСерия дней: $streak\nЭто учебный ориентир, не заменяет официальное обучение KUKA."
    }
}
