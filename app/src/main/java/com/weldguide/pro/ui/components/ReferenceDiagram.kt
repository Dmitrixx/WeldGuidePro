package com.weldguide.pro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.weldguide.pro.ui.theme.BgCard
import com.weldguide.pro.ui.theme.BgElevated
import com.weldguide.pro.ui.theme.Border
import com.weldguide.pro.ui.theme.Danger
import com.weldguide.pro.ui.theme.Info
import com.weldguide.pro.ui.theme.KukaOrange
import com.weldguide.pro.ui.theme.Success
import com.weldguide.pro.ui.theme.TextMuted
import com.weldguide.pro.ui.theme.TextPrimary
import com.weldguide.pro.ui.theme.TextSecondary
import com.weldguide.pro.ui.theme.Warning

private data class DiagramItem(
    val title: String,
    val description: String,
    val accent: Color = KukaOrange
)

@Composable
fun ReferenceDiagram(type: String) {
    val title = when (type) {
        "kcp-enabling" -> "Трёхпозиционный переключатель согласия"
        "interbus-path" -> "Путь обмена INTERBUS"
        "wago-leds" -> "Контроль светодиодов WAGO 750-334"
        "archive-flow" -> "Архив KSS 5.5"
        "weld-cycle" -> "Логическая последовательность сварочного цикла"
        "q8p-controls" -> "Функции панели SKS Q8p"
        "tcp-base" -> "Связь TOOL, TCP и BASE"
        "io-handshake" -> "Обмен сигналами KRC2 ↔ Q8p"
        "archive-types" -> "Что входит в архив KSS"
        "load-payload" -> "Три составляющие данных нагрузки"
        "kss-diagnostics" -> "Порядок анализа сообщения KSS"
        "cable-groups" -> "Группы кабелей KRC2"
        "x11-role" -> "Назначение внешнего интерфейса X11"
        "power-sequence" -> "Безопасная последовательность включения"
        else -> return
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BgCard,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                "ТЕХНИЧЕСКАЯ СХЕМА",
                color = KukaOrange,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            when (type) {
                "kcp-enabling" -> DiagramFlow(
                    listOf(
                        DiagramItem("Отпущено", "Разрешение движения отсутствует.", TextSecondary),
                        DiagramItem("Среднее положение", "В T1/T2 удерживать для разрешённого ручного перемещения.", Success),
                        DiagramItem("Нажато до упора", "Паническое положение: движение блокируется, срабатывает защитная остановка.", Danger)
                    )
                )
                "interbus-path" -> DiagramFlow(
                    listOf(
                        DiagramItem("KRC2 · InterBus PCI", "Мастер шины в контроллере робота.", Info),
                        DiagramItem("Оптоволоконный канал", "IN/OUT по фактической схеме кольца.", KukaOrange),
                        DiagramItem("WAGO 750-334", "Полевой интерфейс и связь с локальными I/O-модулями.", Success),
                        DiagramItem("Модули WAGO I/O", "Формируют сигналы ввода/вывода поста.", Info),
                        DiagramItem("Интерфейс SKS Q8p", "Сигналы готовности, аварии, выбора задания и команд сварки.", Warning)
                    )
                )
                "wago-leds" -> Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    LedRow("READY", "Готовность/питание узла", Success, "Ожидается зелёный")
                    LedRow("BA", "Bus Active", Success, "Ожидается зелёный при активном обмене")
                    LedRow("RC", "Remote Bus Check", Success, "Проверить оптический тракт при погасшем")
                    LedRow("RD", "Remote Bus Disable", Danger, "Красный на последнем узле возможен по схеме этого поста")
                    LedRow("I/O RUN", "Локальная шина модулей", Success, "Ожидается зелёный")
                    LedRow("I/O ERR", "Ошибка модулей I/O", Danger, "В нормальном состоянии выключен")
                    Text(
                        "Оценивать индикаторы нужно вместе с топологией кольца и журналом KRC2. Один светодиод сам по себе не доказывает исправность всей цепи.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
                "cable-groups" -> DiagramFlow(
                    listOf(
                        DiagramItem("Моторные кабели", "Силовые линии от контроллера к серводвигателям осей.", Danger),
                        DiagramItem("Resolver / feedback", "Измерительные линии обратной связи положения осей; не путать с силовыми.", Info),
                        DiagramItem("KCP", "Кабель пульта и соединитель/опция hot-plug.", KukaOrange),
                        DiagramItem("X11 / Safety", "Внешние сигналы безопасности по утверждённой схеме ячейки.", Warning),
                        DiagramItem("INTERBUS / Data", "Полевой обмен, включая оптоволоконный сегмент при такой конфигурации.", Success),
                        DiagramItem("PE / equipotential", "Защитное заземление и уравнивание потенциалов по проекту шкафа.", Info)
                    )
                )
                "x11-role" -> DiagramFlow(
                    listOf(
                        DiagramItem("Контроллер и safety interface", "X11 используется в конфигурации поста для внешних цепей безопасности.", Info),
                        DiagramItem("E-STOP", "Внешние аварийные устройства должны быть включены в рассчитанную safety-цепь.", Danger),
                        DiagramItem("Защитные ограждения", "Двери/блокировки — только в соответствии с проектом и оценкой риска.", Warning),
                        DiagramItem("Проверка", "Функциональный тест выполняют по процедуре производителя и протоколу проверки safety.", Success)
                    )
                )
                "power-sequence" -> DiagramFlow(
                    listOf(
                        DiagramItem("До включения", "Проверить крепление, кабели, PE, ограждение и готовность внешней safety-цепи.", Info),
                        DiagramItem("Питание шкафа", "Включение только после проверки электрических соединений ответственным специалистом.", Warning),
                        DiagramItem("Старт KSS", "Дождаться загрузки интерфейса и проверить сообщения контроллера.", KukaOrange),
                        DiagramItem("Проверка данных", "Тип робота, machine data, состояние приводов и I/O.", Danger),
                        DiagramItem("Первый тест", "Без движения людей в зоне; только утверждённый сухой прогон по процедуре.", Success)
                    )
                )
                "archive-flow" -> DiagramFlow(
                    listOf(
                        DiagramItem("Подготовка", "Остановить программу, зафиксировать версию KSS и выбрать согласованный носитель/сетевой путь.", Info),
                        DiagramItem("File → Archive → All", "Создаёт полный архив данных для восстановления системы. Существующий архив может быть перезаписан.", KukaOrange),
                        DiagramItem("Проверка архива", "Проверить дату, имя робота, размер и наличие копии вне контроллера.", Success),
                        DiagramItem("Восстановление", "Использовать только архив совместимой версии KSS и утверждённую процедуру восстановления.", Danger)
                    )
                )
                "archive-types" -> DiagramFlow(
                    listOf(
                        DiagramItem("All", "Полный архив системы, когда требуется восстановление конфигурации контроллера.", KukaOrange),
                        DiagramItem("Applications", "Программы и прикладные файлы пользователя.", Info),
                        DiagramItem("Machine data", "Данные конкретного робота — только подтверждённый комплект.", Danger),
                        DiagramItem("Configuration / Drivers", "Конфигурация драйверов, включая интерфейсы ввода/вывода.", Warning),
                        DiagramItem("I/O longtexts", "Текстовые описания сигналов ввода и вывода.", Info),
                        DiagramItem("TechPack / Log data", "Технологические пакеты и журналы — если нужны для задачи.", Success)
                    )
                )
                "load-payload" -> DiagramFlow(
                    listOf(
                        DiagramItem("MASS", "Масса инструмента и навесного оборудования.", Info),
                        DiagramItem("CENTER OF GRAVITY", "Положение центра тяжести относительно фланца робота: X, Y, Z.", KukaOrange),
                        DiagramItem("INERTIA", "Моменты инерции, необходимые для корректной динамики манипулятора.", Warning),
                        DiagramItem("Проверка комплекта", "Сверить номер TOOL и фактическую оснастку; изменения нагрузки требуют новой проверки.", Danger)
                    )
                )
                "kss-diagnostics" -> DiagramFlow(
                    listOf(
                        DiagramItem("Сохранить сообщение", "Номер, полный текст, время, режим и состояние S/I/O/R.", Info),
                        DiagramItem("Найти первое событие", "Не ограничиваться последней ошибкой: она может быть следствием предыдущей.", KukaOrange),
                        DiagramItem("Проверить условия", "Режим, enabling, приводы, безопасность ячейки, I/O и периферию.", Warning),
                        DiagramItem("Устранить причину", "Использовать руководство KSS и документацию оборудования; не обходить блокировки.", Danger),
                        DiagramItem("Квитирование и тест", "Подтвердить сообщение только после устранения причины; проверять в безопасном режиме.", Success)
                    )
                )
                "weld-cycle" -> DiagramFlow(
                    listOf(
                        DiagramItem("Проверка готовности", "Режим, безопасность ячейки, TCP/Base, входы Q8p и отсутствие активных ошибок.", Info),
                        DiagramItem("Подход", "Движение к начальной точке по проверенной траектории.", KukaOrange),
                        DiagramItem("Пуск процесса", "Выбор G/T и команда welding on; выдержки согласовать с временными параметрами Q8p.", Warning),
                        DiagramItem("Рабочий участок", "LIN/CIRC с заданными точками и скоростью из подтверждённого WPS.", Success),
                        DiagramItem("Окончание", "Снять welding on, выдержать требуемое время окончания процесса и выполнить отход.", KukaOrange),
                        DiagramItem("Состояние после остановки", "Проверить, что выход сварки сброшен и источник находится в ожидаемом состоянии.", Danger)
                    )
                )
                "q8p-controls" -> Q8pPanelSchematic()
                "tcp-base" -> DiagramFlow(
                    listOf(
                        DiagramItem("FLANGE", "Механический фланец робота — исходная система для определения инструмента.", Info),
                        DiagramItem("TOOL / TCP", "XYZ задаёт положение рабочего центра; ABC — ориентацию системы инструмента.", KukaOrange),
                        DiagramItem("BASE", "Система координат оснастки/детали; 3-point задаёт начало и направления осей.", Success),
                        DiagramItem("Проверка", "Проверять известную контрольную точку на малой скорости в T1 после калибровки.", Warning)
                    )
                )
                "io-handshake" -> DiagramFlow(
                    listOf(
                        DiagramItem("Q8p → KRC2 · входы", "25 welding ready · 26 release · 27 allarm · 28 kontakt.", Info),
                        DiagramItem("KRC2 → Q8p · выбор задания", "OUT 17–21: биты T1/T2/…; OUT 22–23: группа G — по карте этого поста.", KukaOrange),
                        DiagramItem("KRC2 → Q8p · команды", "OUT 25 welding on · 26 gas test · 27/28 feed forward/reverse.", Success),
                        DiagramItem("Проверка", "Сопоставить номер сигнала, имя, электрическое состояние и индикацию на Q8p.", Warning)
                    )
                )
            }

            Text(
                "Схема справочная. Фактическую распиновку, полярность, назначение и логику safety проверяйте по электрической документации конкретной ячейки.",
                color = TextMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun DiagramFlow(items: List<DiagramItem>) {
    items.forEachIndexed { index, item ->
        Row(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BgElevated)
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                (index + 1).toString(),
                color = item.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 10.dp)
            )
            Column {
                Text(item.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(item.description, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
        if (index < items.lastIndex) {
            Text(
                "↓",
                modifier = Modifier.fillMaxWidth(),
                color = KukaOrange,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LedRow(name: String, meaning: String, color: Color, expected: String) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(7.dp))
            .background(BgElevated)
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(
            modifier = Modifier.size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp).weight(0.7f))
        Column(Modifier.weight(1.3f)) {
            Text(meaning, color = TextSecondary, fontSize = 10.sp)
            Text(expected, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Q8pPanelSchematic() {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgElevated)
            .padding(10.dp)
    ) {
        Text("MULTIPROCESS · Q8p", color = KukaOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            color = Color(0xFF111820),
            shape = RoundedCornerShape(6.dp)
        ) {
            Column(Modifier.padding(10.dp)) {
                Text("DISPLAY / STATUS", color = Success, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Process · Job G/T · P1/P2 · Values · Alarm", color = TextPrimary, fontSize = 10.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("P1", "P2", "P3", "P4").forEach { PanelKey(it, Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(5.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("P5", "P6", "P7", "END").forEach { PanelKey(it, Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(5.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("DISPLAY", "SELECT", "PAR", "CURSOR").forEach { PanelKey(it, Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            "Функциональная схема, не фотография и не точная копия раскладки клавиш. Названия и расположение элементов сверяйте с исполнением панели на вашем посту.",
            color = TextSecondary,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun PanelKey(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(32.dp).border(1.dp, Border, RoundedCornerShape(5.dp)),
        color = BgCard,
        shape = RoundedCornerShape(5.dp)
    ) {
        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}
