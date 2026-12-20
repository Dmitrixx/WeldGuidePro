package com.weldguide.pro.data

import java.time.LocalDateTime
import kotlin.math.*

/**
 * WeldGuide Pro — справочный и расчётный модуль
 * Практические справочные данные, диагностика и ориентировочные расчёты.
 * Reference data: materials (S690QL, Al5083, duplex), current/voltage/HI/t8/5 estimates,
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
        val predictedDefects: List<String>,
        val efficiencyFactor: Double = 0.78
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

        // Approximate base current using process and material factors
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

        // Approximate t8/5 estimate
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
            predictedDefects = defects,
            efficiencyFactor = efficiency
        )
    }

    fun optimizeRecommendation(rec: Recommendation): Recommendation {
        val newCurrent = (rec.current * 0.85).toInt()
        val newSpeed = (rec.travelSpeed * 1.15).toInt()
        val efficiency = rec.efficiencyFactor.coerceIn(0.1, 1.0)
        val newHi = ((rec.voltage * newCurrent * 60.0) / (newSpeed * 1000.0)) * efficiency
        val newHiR = (newHi * 100).roundToInt() / 100.0
        // In this simplified model t8/5 is inversely proportional to heat input.
        val newT85 = (rec.t85 * (rec.hi.coerceAtLeast(0.1) / newHiR.coerceAtLeast(0.1))).coerceIn(1.5, 50.0)
        val newWireFeed = rec.wireFeedSpeed * 0.85
        val newDeposition = rec.depositionRate * 0.85
        // This heuristic is not a validated probability model; do not claim risk reduction from this scenario.
        val newRisk = rec.risk

        return rec.copy(
            current = newCurrent,
            travelSpeed = newSpeed,
            hi = newHiR,
            t85 = (newT85 * 10).roundToInt() / 10.0,
            wireFeedSpeed = (newWireFeed * 10).roundToInt() / 10.0,
            depositionRate = (newDeposition * 100).roundToInt() / 100.0,
            risk = newRisk,
            insights = rec.insights + "Условный сценарий: ток ↓15%, скорость ↑15%; это не подтверждённый способ снизить риск и не замена WPS."
        )
    }

    fun diagnose(input: String): String {
        val q = input.lowercase().trim()
        return when {
            q.contains("tpa20") || q.contains("red_t1_ov_cp") ->
                "TPA20 / \$RED_T1_OV_CP: не меняйте \$CUSTOM.DAT по одной этой подсказке. В KSS 5.5/5.6 переменная \$RED_T1_OV_CP выбирает способ ограничения CP-скорости в T1: TRUE использует \$RED_T1, FALSE — \$VEL_CP_T1. Это описание переменной, а не подтверждённое универсальное исправление TPA20. Сверьте полный текст сообщения, версию KSS и машинные данные с документацией именно вашего KR C2; изменение параметров скорости поручайте ответственному наладчику."
            q.contains("custom.dat") ->
                "CUSTOM.DAT: не редактируйте системный файл только по упоминанию его имени. Сначала установите полный текст KSS-сообщения, причину запроса, версию ПО и применимость параметра к машине; сохраните проверенный архив и используйте документацию/сервисную процедуру KUKA."
            q.contains("1355") || q.contains("deadman") || q.contains("согласия") ->
                "1355 — DEADMAN SWITCH REQUIRED: в режиме T1/T2 разрешающий выключатель KCP должен быть нажат одновременно с Start или клавишей перемещения. Удерживайте его только в штатном среднем положении. Не фиксируйте выключатель и не обходите цепь безопасности."
            q.contains("1376") || q.contains("заблокирован") ->
                "1376 — ACTIVE COMMANDS INHIBITED: это может быть следствием другого активного сообщения, а не первопричиной. Найдите исходное сообщение по времени и источнику, устраните именно его причину и только затем подтвердите сообщения. Не используйте общий сброс как замену диагностике."
            q.contains("220") || q.contains("промежуточн") ->
                "220 — DRIVES CONTACTOR OFF, INTERMEDIATE CIRCUIT LOADED: контактор приводов отключился, но промежуточная цепь ещё заряжена; в руководстве KUKA указано время разряда около 2 минут. Это не разрешение касаться шкафа после ожидания: перед работами применяют утверждённую процедуру изоляции/блокировки и проверку отсутствия напряжения квалифицированным персоналом. Затем диагностируют цепь приводов."
            q.contains("284") || q.contains("аккумулятор") || q.contains("батаре") ->
                "284 — ACCU-VOLTAGE BELOW LIMIT DURING LAST BUFFERING: напряжение аккумулятора было недостаточным при последнем выключении/сохранении данных. Возможны потеря референции (mastering) и необходимость холодного запуска. Проверьте конкретный KPS/PM, напряжение и состояние батареи по документации данной модификации; тип батареи и порядок её замены нельзя универсально выводить как 2×12 В. Работы выполняет квалифицированный сервис по процедуре KUKA."
            q.contains("justage") || q.contains("режим пуска") || q.contains("пуска в эксплуатацию") ->
                "Justage / режим пуска: сначала установите точный текст сообщения, активную процедуру, версию KSS и конфигурацию робота. Не выполняйте холодный старт или изменение machine data по общей подсказке. До вмешательства сохраните проверенный архив и действуйте по руководству для конкретной модели; работы в зоне робота — только по процедуре предприятия."
            q.contains("106") || q.contains("юстир") || q.contains("mastering") ->
                "106 — PERFORM MASTERING: после включения фактическое положение оси/робота не согласуется с сохранёнными данными; контроллер требует юстировку. Выполняйте только штатную процедуру mastering для точной модели робота, датчика/измерительного инструмента и соответствующей оси. Не применяйте универсальное правило всегда к нулю/от плюс к минусу без инструкции конкретного робота."
            q.contains("1356") || q.contains("start key required") ->
                "1356 — START KEY REQUIRED: команда START введена текстом/программно, но для её выполнения требуется физическая клавиша Start на KCP. Это отдельное сообщение от 1355 (разрешающий выключатель)."
            q.contains("1058") ->
                "1058 — SAK TRAVEL WITH START-PLUS REQUIRED: для этого сообщения руководство указывает SAK-перемещение клавишей Start (+), а не обратным Start (−). Уточните выбранный режим и направление и следуйте штатной процедуре BCO/SAK; не обходите enabling, защитные цепи или блокировки."
            q.contains("1350") ->
                "1350 — BCO REACHED: контроллер сообщает о достижении точки BCO после подхода к первой позиции программы или повторного позиционирования. Это статус этапа запуска/позиционирования, а не сообщение о достижении HOME. Убедитесь, что робот и рабочая зона находятся в ожидаемом состоянии."
            q.contains("1351") ->
                "1351 — DRIFT COMPENSATION ABORTED: процедура компенсации дрейфа была прервана Stop или сообщением, вызвавшим останов. Сначала выясните и устраните причину остановки; повторяйте процедуру только по инструкции для конкретного робота."
            q.contains("1353") ->
                "1353 — KEY COMBINATION INADMISSIBLE: KCP зарегистрировал одновременное нажатие нескольких клавиш. Отпустите клавиши и повторите одну команду; проверьте, не зажата ли физически кнопка."
            q.contains("sak") ->
                "SAK/BCO зависит от версии KSS и состояния программы. Сверьте точный номер и полный текст сообщения; не отождествляйте SAK с BCO или достижением HOME."
            q.contains("1421") || q.contains("sasha1") ->
                "1421: по одному номеру нельзя надёжно назначить универсальную причину для всех конфигураций. Сохраните полный текст сообщения, источник (Src.), время и имя программы/блока; проверяйте указанную KRL-программу и журнал по документации соответствующей версии KSS."
            q.contains("wago") || q.contains("interbus") || q.contains("750-334") || q.contains("оптоволок") ->
                "WAGO 750-334 / INTERBUS: на лицевой панели есть READY, BA, RC, RD, I/O RUN и I/O ERR. Один цвет RD не доказывает ни норму, ни отказ: его состояние трактуется по конкретной схеме кольца, варианту связи и руководству 750-334. Зафиксируйте все LED и коды мигания, проверьте диагностику мастера INTERBUS и соответствие фактической топологии проекту; сброс драйвера/I/O-реконфигурацию выполняйте только по утверждённой процедуре после резервирования."
            q.contains("проволок") || q.contains("feed") || q.contains("q8p") ->
                "Нет подачи проволоки на SKS Q8p: если ваш пост использует эту карту I/O, проверьте последовательность LIN P3, OUT 25/27, GASPREFLOW, PROG-TIMER и WIREFEED1 в P1/P2. Числа 0,2 с и номера OUT — только пример локальной конфигурации: сверьте их с электрической схемой и версией Q8p. Не принуждайте выходы вручную при работающей ячейке."
            q.contains("газ") || q.contains("gas") || q.contains("corgon") || q.contains("co2") ->
                "Газ / SKS Q8p: OUT 26, SHIELDGAS и WIRE-DIMENSION — обозначения из локального примера, а не универсальные номера/значения. Сверьте карту I/O, установленную смесь и расход по документации источника и квалифицированной WPS. Проверку газового клапана выполняйте только по безопасной процедуре поста."
            q.contains("прожог") || q.contains("дырк") || q.contains("burn through") || q.contains("arcoff") ->
                "Прожог при остановке: проверьте технологию ArcOff/останов дуги и последовательность сигналов источника. \$PRO_ACT — системный признак активности процесса/программной обработки, а не safety-сигнал и не гарантированный сигнал фактической дуги. Пример сброса \$OUT[25] в SPS.SUB может быть только вспомогательной логикой после проверки KRL/interrupt/trigger; он не заменяет ArcOff, E-STOP, interlock или safety-rated цепи."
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
                "KUKA KR C2: запишите полный текст активных сообщений, их номер, источник (Src.) и время. Проверьте режим и состояние цепей безопасности по документации контроллера. Сигналы InterBus input 25 и OUT 25 относятся к локальной карте I/O и применимы только если это подтверждено электрической схемой ячейки."
            q.isBlank() -> "Введите код ошибки (например: TPA20, 1355, 1376, 220, 284, 106, WAGO, Q8p, прожог) или дефект шва."
            else -> "Проверьте журнал сообщений на KCP2, связь WAGO 750-334 (ввод 25 welding ready), настройки P1/P2 на Q8p и скорость LIN P3."
        }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "В T1/T2 разрешающий выключатель KCP удерживается в штатном среднем положении одновременно с Start/Jog. Не фиксируйте его и не обходите safety-цепь.",
            "\$RED_T1_OV_CP выбирает способ ограничения CP-скорости именно в T1; изменение этой переменной — не универсальное исправление ошибок.",
            "\$PRO_ACT отражает активность процесса/программной обработки, но не является safety-сигналом или подтверждением фактического состояния дуги.",
            "При сообщении 220 промежуточная цепь может оставаться заряженной около 2 минут; перед работой применяют процедуру изоляции и проверку отсутствия напряжения.",
            "Для WAGO 750-334 фиксируйте READY/BA/RC/RD/I/O RUN/I/O ERR вместе с топологией: цвет одного LED не даёт универсального диагноза.",
            "Сообщение 106 требует mastering. Используйте процедуру и измерительный инструмент, предписанные для точной модели робота.",
            "Времена GASPREFLOW/PROG-TIMER и номера OUT на SKS Q8p относятся к конфигурации конкретного поста — проверьте схему и версию источника."
        )
        return tips[(LocalDateTime.now().dayOfYear % tips.size)]
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "krc2-power-setup" -> listOf("power-on", "kss-archive", "machine-rdc")
            "kss-archive" -> listOf("machine-rdc", "krc2-errors-kcp2", "power-on")
            "machine-rdc" -> listOf("kss-archive", "emt-axes", "krc2-errors-kcp2")
            "load-data" -> listOf("tool-calib", "base-calib", "machine-rdc")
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


}
