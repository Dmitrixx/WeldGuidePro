package com.weldguide.pro.data

import java.time.LocalDateTime
import kotlin.math.*

/**
 * SMART Layer — WeldGuide Pro
 * Максимально умный экспертный модуль (AI-maintained).
 * v2026.11.21+ enhanced: more materials (S690QL, Al5083, duplex), refined current/voltage/HI/t8/5 models,
 * practical KUKA KR C2 (KR2210) + WAGO 750-334 INTERBUS + SKS/Leipold MULTIPROCESS-Q8p reference.
 * Все расчёты ориентировочные. Всегда сверяйте с WPS, AWS D1.1, ISO 15614, EN 1011.
 */
object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val ce: Double = 0.40,
        val recommendedFiller: String = "ER70S-6",
        val defaultGas: String = "Ar/CO2 82/18",
        val processFactor: Double = 1.0,
        val density: Double = 7.85 // g/cm3 for deposition approx
    )

    data class Recommendation(
        val current: Int,
        val voltage: Double,
        val travelSpeed: Int,
        val hi: Double,
        val t85: Double,
        val preheat: Int,
        val interpassTemp: Int,
        val gasType: String,
        val gasFlow: Int,
        val wireFeedSpeed: Double,
        val stickOut: Int,
        val recommendedWireDia: Double,
        val filler: String,
        val polarity: String,
        val risk: Int,
        val multiPass: Boolean,
        val depositionRate: Double, // kg/h approx
        val insights: List<String>,
        val predictedDefects: List<String>
    )

    data class CalcEntry(
        val timestamp: LocalDateTime,
        val materialId: String,
        val thickness: Double,
        val process: String,
        val hi: Double,
        val risk: Int,
        val note: String = ""
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    private data class QuizFact(
        val procedureId: String,
        val procedureTitle: String,
        val category: String,
        val stepTitle: String,
        val label: String,
        val answer: String
    )

    val materials = listOf(
        Material("s355", "S355 / Ст3сп", 0.38, "ER70S-6", "Ar/CO2 82/18", 1.0),
        Material("s355n", "S355N", 0.36, "ER70S-6", "Ar/CO2 82/18", 1.02),
        Material("s690ql", "S690QL", 0.48, "ER100S-G", "Ar/CO2 90/10", 0.88),
        Material("s890ql", "S890QL", 0.52, "ER100S-G", "Ar/CO2 90/10", 0.85),
        Material("316l", "AISI 316L", 0.04, "ER316LSi", "Ar/CO2 98/2", 0.75),
        Material("ss304", "AISI 304", 0.05, "ER308LSi", "Ar/CO2 98/2", 0.72),
        Material("duplex", "Duplex 2205", 0.03, "ER2209", "Ar/CO2 98/2", 0.70),
        Material("al6082", "Al 6082", 0.0, "ER5356", "Ar 100%", 0.55, 2.70),
        Material("al5754", "Al 5754", 0.0, "ER5356", "Ar 100%", 0.58, 2.67),
        Material("al5083", "Al 5083", 0.0, "ER5183", "Ar 100%", 0.52, 2.66),
        Material("mild", "Mild steel", 0.30, "ER70S-6", "CO2 100%", 1.05)
    )

    val processes = listOf("MIG", "MAG", "TIG", "Stick", "Flux-Core")
    val positions = listOf("PA", "PB", "PC", "PD", "PE", "PF", "PG")
    val joints = listOf("butt", "fillet", "lap", "tee", "corner")

    fun recommendParameters(
        materialId: String,
        thickness: Double,
        process: String,
        position: String,
        joint: String,
        wireDia: Double
    ): Recommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val t = thickness.coerceIn(1.0, 40.0)
        val wd = wireDia.coerceIn(0.8, 2.4)

        // Improved base current with more factors (educational)
        val baseCurrent = when (process.uppercase()) {
            "MIG", "MAG" -> (t * 16 + 50) * mat.processFactor
            "TIG" -> (t * 10 + 40) * mat.processFactor
            "STICK" -> (t * 20 + 60) * mat.processFactor
            "FLUX-CORE" -> (t * 18 + 55) * mat.processFactor
            else -> (t * 16 + 50) * mat.processFactor
        }
        val posFactor = when (position) {
            "PA", "PB" -> 1.0
            "PC", "PF" -> 0.9
            else -> 0.8
        }
        val current = (baseCurrent * posFactor * (1.0 + (wd - 1.2) * 0.12)).toInt().coerceIn(40, 450)

        val voltage = when (process.uppercase()) {
            "TIG" -> 11.0 + t * 0.35
            "STICK" -> 18.0 + current * 0.025
            else -> 15.0 + current * 0.035
        }.coerceIn(10.0, 38.0)

        val travelSpeed = when (position) {
            "PA", "PB" -> 300
            "PC", "PF" -> 240
            "PD", "PE", "PG" -> 190
            else -> 260
        }.let { it + (if (joint == "fillet") 25 else 0) - (if (t > 12) 20 else 0) }

        val efficiency = when (process.uppercase()) {
            "TIG" -> 0.55
            "STICK" -> 0.70
            else -> 0.78
        }
        val hi = ((voltage * current * 60.0) / (travelSpeed * 1000.0)) * efficiency
        val hiRounded = (hi * 100).roundToInt() / 100.0

        // Improved t8/5 educational estimate
        val t85 = (t * t * 0.65 / (hiRounded.coerceAtLeast(0.25) * 8.5)).coerceIn(1.5, 50.0)
        val t85Rounded = (t85 * 10).roundToInt() / 10.0

        val preheat = when {
            mat.ce > 0.48 && t > 10 -> 150
            mat.ce > 0.45 && t > 12 -> 120
            mat.ce > 0.40 && t > 8 -> 80
            mat.id.startsWith("al") -> 0
            t > 25 -> 60
            else -> 0
        }

        val interpass = if (preheat > 0) preheat + 40 else 140

        val gasType = if (process.uppercase() == "STICK") "—" else mat.defaultGas
        val gasFlow = if (process.uppercase() == "STICK") 0 else if (process.uppercase() == "TIG") 8 else if (mat.id.startsWith("al")) 18 else 14

        val wireFeed = if (process.uppercase() in listOf("MIG", "MAG", "FLUX-CORE"))
            (current * 0.028 * (1.2 / wd)).coerceIn(1.5, 22.0) else 0.0

        val stickOut = if (process.uppercase() in listOf("MIG", "MAG")) if (wd > 1.4) 18 else 12 else 0

        val recWire = when {
            t < 3 -> 0.8
            t < 8 -> 1.0
            t < 15 -> 1.2
            else -> 1.6
        }

        val polarity = when (process.uppercase()) {
            "TIG" -> "DCEN"
            else -> "DCEP"
        }

        // Deposition rate approx kg/h
        val depRate = if (wireFeed > 0) (wireFeed * 60 * Math.PI * (wd/2)*(wd/2) * mat.density / 1000 * 0.9) else 0.0
        val depRounded = (depRate * 100).roundToInt() / 100.0

        var risk = 15
        if (mat.ce > 0.45) risk += 20
        else if (mat.ce > 0.40) risk += 10
        if (t > 12) risk += 8
        if (position in listOf("PD", "PE", "PG")) risk += 18
        if (hiRounded > 2.2) risk += 12
        if (preheat == 0 && mat.ce > 0.38 && t > 10) risk += 15
        if (mat.id.startsWith("al") && process.uppercase() != "TIG") risk += 10
        risk = risk.coerceIn(5, 95)

        val multiPass = t > 8 || (joint == "butt" && t > 5)

        val insights = mutableListOf<String>()
        insights += "Ориентировочный HI ≈ ${hiRounded} кДж/мм — проверьте по WPS."
        if (preheat > 0) insights += "Рекомендуется подогрев ~$preheat °C из-за CE/толщины."
        if (position in listOf("PF", "PG", "PD", "PE")) insights += "Позиция $position — снизьте ток на 10-15% и контролируйте ванну."
        if (mat.id.startsWith("al")) insights += "Алюминий: обязательна чистка оксидной плёнки, чистый Ar, короткая дуга."
        if (multiPass) insights += "Многопроходная сварка: контролируйте межпроходную температуру и межпроходную очистку."
        insights += "Диаметр проволоки $wd мм влияет на токовую плотность."
        if (depRounded > 0) insights += "Приблизительная скорость наплавки: ${depRounded} кг/ч."

        val defects = mutableListOf<String>()
        if (hiRounded > 2.5) defects += "Риск перегрева / деформации"
        if (risk > 55) defects += "Повышенный риск холодных трещин"
        if (position == "PG") defects += "Риск непровара или подрезов в PG"
        if (mat.id.startsWith("al") && process.uppercase() != "TIG") defects += "Высокий риск пористости на Al"
        if (wireFeed > 15) defects += "Высокая скорость проволоки — следите за стабильностью"
        if (defects.isEmpty()) defects += "При соблюдении параметров риск дефектов умеренный"

        return Recommendation(
            current = current,
            voltage = (voltage * 10).roundToInt() / 10.0,
            travelSpeed = travelSpeed,
            hi = hiRounded,
            t85 = t85Rounded,
            preheat = preheat,
            interpassTemp = interpass,
            gasType = gasType,
            gasFlow = gasFlow,
            wireFeedSpeed = (wireFeed * 10).roundToInt() / 10.0,
            stickOut = stickOut,
            recommendedWireDia = recWire,
            filler = mat.recommendedFiller,
            polarity = polarity,
            risk = risk,
            multiPass = multiPass,
            depositionRate = depRounded,
            insights = insights,
            predictedDefects = defects
        )
    }

    fun optimizeRecommendation(rec: Recommendation): Recommendation {
        val newCurrent = (rec.current * 0.85).toInt()
        val newSpeed = (rec.travelSpeed * 1.15).toInt()
        val efficiency = 0.78
        val newHi = ((rec.voltage * newCurrent * 60.0) / (newSpeed * 1000.0)) * efficiency
        val newHiR = (newHi * 100).roundToInt() / 100.0
        val newT85 = (rec.t85 * (newHiR / rec.hi.coerceAtLeast(0.1))).coerceIn(1.2, 55.0)
        val newRisk = (rec.risk * 0.80).toInt().coerceAtLeast(5)

        return rec.copy(
            current = newCurrent,
            travelSpeed = newSpeed,
            hi = newHiR,
            t85 = (newT85 * 10).roundToInt() / 10.0,
            risk = newRisk,
            insights = rec.insights + "Оптимизировано: ток ↓15%, скорость ↑15% для снижения HI и риска."
        )
    }

    fun diagnose(input: String): String {
        val q = input.lowercase().trim()
        return when {
            q.contains("tpa20") || q.contains("red_t1_ov_cp") || q.contains("custom.dat") ->
                "TPA20 (\$RED_T1_OV_CP=FALSE в \$CUSTOM.DAT необходима): войдите в Эксперт (пароль kuka), отмените программу (обраб. → Отменить программу), ОТКРОЙТЕ (не Выбрать!) KRC:\\STEU\\MADA\\\$CUSTOM.DAT и измените BOOL \$RED_T1_OV_CP=TRUE на FALSE. В T2 ошибка не блокирует."
            q.contains("1355") || q.contains("deadman") || q.contains("согласия") ->
                "1355 (Требуется переключатель согласия): удерживайте кнопку согласия на тыльной стороне KCP2 в среднем положении до включения приводов (I зелёный). В T1 это требуется и для движения, и для ручного включения выходов."
            q.contains("1376") || q.contains("заблокирован") ->
                "1376 (Активные команды заблокированы): приводы не готовы или есть блокировка выше по журналу. Проверьте кнопку согласия в среднем положении, I зелёный, нажмите «все квит» и пролистайте сообщения вверх (например, общее разрешение перемещения после реконфигурации I/O)."
            q.contains("220") || q.contains("промежуточн") ->
                "220 | KS (напряжение промежуточной схемы ещё загружено): нормальный разряд конденсаторов после выключения приводов. Подождите 5–10 с и нажмите «все квит»."
            q.contains("284") || q.contains("аккумулятор") || q.contains("батаре") ->
                "284 (АКБ 24 В / PM1): разряжены буферные аккумуляторы 2×12 В в шкафу KR C2. Замените батареи, иначе после выключения будет слетать юстировка."
            q.contains("justage") || q.contains("режим пуска") || q.contains("пуска в эксплуатацию") ->
                "Justage (Режим пуска в эксплуатацию активно): закройте окна юстировки (ESC / прерыв) и выполните холодный старт: конфиг → 8 варианты вкл/выкл → 0 Выполнить пуск в холодном состоянии, затем OFF → 15–30 с → ON."
            q.contains("106") || q.contains("юстир") || q.contains("master") ->
                "106 (Произвести юстировку A1–A6): откройте пр. устан → 1 юстировка → 0 часы (для переюстировки сначала 2 деюстировать). Подводите ось строго от + к −."
            q.contains("1356") || q.contains("1058") || q.contains("sak") ->
                "1356 / 1058 (Требуется SAK): в T1 зажмите кнопку согласия и удерживайте зелёную кнопку + до остановки на HOME (1350 SAK достигнут), затем повторно нажмите + для запуска цикла."
            q.contains("1421") || q.contains("sasha1") ->
                "1421 (ошибка при анализе): синтаксическая ошибка в старой пользовательской программе. На запуск других программ и ручное управление не влияет."
            q.contains("wago") || q.contains("interbus") || q.contains("750-334") || q.contains("оптоволок") ->
                "WAGO 750-334 (INTERBUS): проверьте LED (READY, BA, RC, I/O RUN зелёные; RD красный на последнем узле — норма). Если BA и RC погасли — проверьте красный оптический кабель и сделайте: конфиг → 1 вводы/выводы драйвер → 1 Сброс -драйвера → 2 I/O реконфигурировать."
            q.contains("проволок") || q.contains("feed") || q.contains("q8p") ->
                "Нет подачи проволоки на Q8p: проверьте, что в WELD.SRC есть LIN P3 и OUT 25 держится дольше GASPREFLOW (0.2s) + PROG-TIMER (0.2s) = 0.4s. Проверьте OUT 27 (feed fwd) в T1 с зажатой кнопкой согласия и скорость WIREFEED1 в P1/P2."
            q.contains("газ") || q.contains("gas") || q.contains("corgon") || q.contains("co2") ->
                "Газ: выход OUT 26 (gas test) на вкладке «выводы» (Tab +). На SKS Q8p сверяйте SHIELDGAS (100%CO2 vs Corgon18) и WIRE-DIMENSION (0.8 vs 1.2 mm)."
            q.contains("прожог") || q.contains("дырк") || q.contains("burn through") || q.contains("arcoff") ->
                "Прожог при остановке на полшва: обычный OUT 25 'welding on' остаётся TRUE после остановки робота! Используйте ArcOff (ArcTech) или добавьте в SPS.SUB: IF NOT \$PRO_ACT THEN \$OUT[25]=FALSE ENDIF. Также проверьте скорость LIN P3 (ориентир 0.008–0.012 м/с при POV 100%)."
            q.contains("porosity") || q.contains("пористость") || q.contains("поры") ->
                "Пористость: проверьте расход/чистоту газа (OUT 26), вылет проволоки, чистоту металла и настройку SHIELDGAS на Q8p."
            q.contains("undercut") || q.contains("подрез") ->
                "Подрез: слишком высокий ток или скорость, неверный угол горелки. Снизьте ток/подачу в P2 и проверьте TCP."
            q.contains("crack") || q.contains("трещин") ->
                "Трещины: высокий CE, недостаточный подогрев, жёсткое закрепление. Проверьте WPS."
            q.contains("lack of fusion") || q.contains("непровар") || q.contains("lof") ->
                "Непровар: низкий ток или высокая скорость. Уменьшите скорость LIN P3 или поднимите подачу/ток в P2 на Q8p."
            q.contains("spatter") || q.contains("брызг") ->
                "Брызги: нестабильная дуга, неверный вылет, коррекция напряжения Uweld или газ (CO2 даёт больше брызг, чем Corgon18)."
            q.contains("kuka") || q.contains("kss") || q.contains("out 25") ->
                "KUKA KR C2: проверьте режим (T1/T2), enabling, зелёный I, статус-клавишу горелки (без красного X), связь InterBus (25 welding ready) и OUT 25."
            q.isBlank() -> "Введите код ошибки (например: TPA20, 1355, 1376, 220, 284, 106, WAGO, Q8p, прожог) или дефект шва."
            else -> "Проверьте журнал сообщений на KCP2, связь WAGO 750-334 (ввод 25 welding ready), настройки P1/P2 на Q8p и скорость LIN P3."
        }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "На KR C2 вход 25 (welding ready) должен гореть красным после сброса InterBus — иначе Q8p не на связи.",
            "Если OUT 25 включён с CONT, дуга загорится раньше P2. Убирайте CONT с P2, P3 и OUT 25.",
            "В T1 при пробной сварке ставьте POV 100%, чтобы LIN P3 шёл ровно на заданной скорости (например, 0.008 м/с).",
            "Защита от прожога: добавьте в SPS.SUB автосброс IF NOT \$PRO_ACT THEN \$OUT[25]=FALSE ENDIF.",
            "На SKS Q8p GASPREFLOW (0.2s) + PROG-TIMER (0.2s) = 0.4s: если OUT 25 короче, проволока не пойдёт.",
            "Для TPA20 в T1 меняйте BOOL \$RED_T1_OV_CP=FALSE в KRC:\\STEU\\MADA\\\$CUSTOM.DAT (через Открыть, не Выбрать).",
            "Юстируйте оси A1–A6 строго от + к − через «пр. устан → 1 юстировка → 0 часы», чтобы выбрать люфт.",
            "На WAGO 750-334 (INTERBUS) зелёные READY/BA/RC/I/O RUN — норма; красный RD на последнем узле кольца — тоже норма."
        )
        return tips[(LocalDateTime.now().dayOfYear % tips.size)]
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "krc2-power-setup" -> listOf("power-on", "manual-mastering-kcp2", "krc2-errors-kcp2")
            "manual-mastering-kcp2" -> listOf("mastering", "emt-axes", "krc2-errors-kcp2")
            "interbus-wago-diag" -> listOf("krc2-io-map", "sks-q8p-setup", "krc2-errors-kcp2")
            "krc2-io-map" -> listOf("interbus-wago-diag", "sks-q8p-setup", "weld-src-out25")
            "sks-q8p-setup" -> listOf("krc2-io-map", "weld-src-out25", "krc2-errors-kcp2")
            "weld-src-out25" -> listOf("weld-butt-straight", "weld-fillet-corner", "weld-sps-safety")
            "weld-butt-straight" -> listOf("weld-fillet-corner", "weld-lap-thin", "sks-q8p-setup")
            "weld-fillet-corner" -> listOf("weld-butt-straight", "weld-multipass-wide", "sks-q8p-setup")
            "weld-lap-thin" -> listOf("weld-tack-stitch", "weld-sps-safety", "sks-q8p-setup")
            "weld-tack-stitch" -> listOf("weld-butt-straight", "weld-lap-thin", "sks-q8p-setup")
            "weld-circ-pipe" -> listOf("weld-butt-straight", "weld-torch-service", "weld-sps-safety")
            "weld-multipass-wide" -> listOf("weld-fillet-corner", "weld-torch-service", "weld-sps-safety")
            "weld-torch-service" -> listOf("krc2-io-map", "weld-multipass-wide")
            "weld-sps-safety" -> listOf("weld-src-out25", "krc2-io-map", "sks-q8p-setup")
            "krc2-errors-kcp2" -> listOf("interbus-wago-diag", "weld-src-out25", "manual-mastering-kcp2")
            "kcp-overview" -> listOf("mode-switch", "keypad-numpad", "hmi-keys")
            "mode-switch" -> listOf("kcp-overview", "hmi-keys", "krc2-errors-kcp2")
            else -> emptyList()
        }
    }

    /**
     * SM-2 ease-factor update. Quality is scored from 0 (complete blackout) to 5
     * (perfect response). Returns the adjusted ease factor and next repetition count.
     */
    fun updateSm2(quality: Int, currentEase: Double, repetitions: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val nextEase = (
            currentEase + 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        ).coerceAtLeast(1.3)
        val nextRepetitions = if (q < 3) 0 else repetitions + 1
        return nextEase to nextRepetitions
    }

    fun adaptiveQuizCount(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastQuizScore: Int,
        lastQuizTotal: Int
    ): Int {
        if (completedIds.isEmpty()) return 0
        val completedFacts = allProcedures
            .filter { it.id in completedIds }
            .sumOf { procedure -> procedure.steps.sumOf { it.legend.size } }
        if (completedFacts == 0) return 0

        val base = (completedIds.size * 2 + 3).coerceIn(5, 20)
        val accuracy = if (lastQuizTotal > 0) lastQuizScore.toDouble() / lastQuizTotal else 0.75
        val adjusted = when {
            weakCategories.isNotEmpty() || accuracy < 0.60 -> base + 3
            accuracy >= 0.90 -> base - 2
            else -> base
        }
        return adjusted.coerceAtLeast(3).coerceAtMost(completedFacts)
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        if (completedIds.isEmpty() || count <= 0) return emptyList()

        val facts = allProcedures.flatMap { procedure ->
            procedure.steps.flatMap { step ->
                step.legend.map { legend ->
                    QuizFact(
                        procedureId = procedure.id,
                        procedureTitle = procedure.title,
                        category = procedure.category,
                        stepTitle = step.title,
                        label = "${legend.num}: ${legend.title}",
                        answer = legend.desc
                    )
                }
            }
        }.filter { it.procedureId in completedIds }
            .distinctBy { "${it.procedureId}|${it.label}|${it.answer}" }

        if (facts.isEmpty()) return emptyList()

        val prioritized = (
            facts.filter { it.category in weakCategories }.shuffled() +
                facts.filter { it.category !in weakCategories }.shuffled()
            ).take(count)

        val distractorPool = allProcedures.flatMap { procedure ->
            procedure.steps.flatMap { step -> step.legend.map { it.desc.trim() } }
        }.filter { it.isNotBlank() }.distinct()

        return prioritized.map { fact ->
            val distractors = distractorPool
                .asSequence()
                .filter { it != fact.answer }
                .shuffled()
                .take(3)
                .toList()
            val options = (listOf(fact.answer) + distractors).distinct().shuffled()
            QuizQuestion(
                question = "Процедура «${fact.procedureTitle}», шаг «${fact.stepTitle}»: что означает «${fact.label}»?",
                options = options,
                correctIndex = options.indexOf(fact.answer),
                procedureId = fact.procedureId
            )
        }
    }

    fun generateCertificateText(
        completedIds: Set<String>,
        streakDays: Int,
        score: Int,
        total: Int
    ): String {
        val percent = if (total > 0) (score * 100 / total) else 0
        return "Учебный результат WeldGuide Pro: освоено процедур — ${completedIds.size}; " +
            "серия занятий — $streakDays дн.; квиз — $score из $total ($percent%). " +
            "Материал носит учебный характер и не заменяет WPS и производственные инструкции."
    }

}
