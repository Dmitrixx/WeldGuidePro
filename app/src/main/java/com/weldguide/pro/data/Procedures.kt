package com.weldguide.pro.data

import androidx.annotation.DrawableRes
import com.weldguide.pro.R

data class LegendItem(val num: String, val title: String, val desc: String)
data class Hotspot(val num: String, val x: Float, val y: Float)
data class ReferenceIllustration(@DrawableRes val imageRes: Int, val caption: String)
data class Step(
    val title: String,
    val text: String,
    @DrawableRes val imageRes: Int? = null,
    val caption: String? = null,
    val msgType: String? = null,
    val msgText: String? = null,
    val legend: List<LegendItem> = emptyList(),
    val checks: List<String> = emptyList(),
    val hotspots: List<Hotspot> = emptyList(),
    val diagram: String? = null,
    val additionalImages: List<ReferenceIllustration> = emptyList()
)
data class Procedure(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val category: String = "interface",
    val steps: List<Step>
)

val allProcedures = listOf(
    Procedure(
        id = "kcp-overview",
        title = "Обзор пульта KCP",
        subtitle = "Проверка меню и конфигурации ArcTech на KR C2; диагностика TPA20 без универсального редактирования CUSTOM.DAT",
        icon = "📱",
        category = "interface",
        steps = listOf(
            Step(
                title = "Вид спереди — общий обзор",
                text = "KCP (KUKA Control Panel) — пульт управления. Все функции управления, отображения и программирования промышленного робота.",
                imageRes = R.drawable.ref_kcp_front,
                caption = "Рис. 4-1 • Вид спереди KCP • KSS 5.5 SI",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.photo_kcp_front_full, "Фотография передней панели KCP2")
                ),
                msgType = "info",
                msgText = "Изображение из руководства KUKA System Software 5.5",
                legend = listOf(
                    LegendItem("1", "Переключатель режимов", "T1 / T2 / AUT / AUT EXT (с ключом)"),
                    LegendItem("2", "Диск / SSB GUI", "Drives OFF, панель безопасности RoboTeam"),
                    LegendItem("3", "Drives ON / OFF", "Включение и выключение приводов"),
                    LegendItem("4", "АВАРИЙНЫЙ ОСТАНОВ", "Красная грибовидная кнопка, блокируется"),
                    LegendItem("5", "Space Mouse", "6D-мышь для ручного перемещения"),
                    LegendItem("6", "Правые Status keys", "Динамические функции робота"),
                    LegendItem("7", "Enter", "Закрыть окно / сохранить изменения"),
                    LegendItem("8", "Стрелки", "Навигация по элементам UI"),
                    LegendItem("9", "Клавиатура", "Ввод текста (NUM, ALT, SHIFT, SYM)"),
                    LegendItem("10", "Цифровая клавиатура", "Числа и режим управления"),
                    LegendItem("11", "Softkeys", "Контекстные клавиши внизу экрана"),
                    LegendItem("12", "Start Back", "Запуск программы назад (пошагово)"),
                    LegendItem("13", "Start", "Запуск программы вперёд"),
                    LegendItem("14", "STOP", "Остановка выполняемой программы"),
                    LegendItem("15", "Выбор окна", "Главное / опции / сообщения"),
                    LegendItem("16", "ESC", "Отмена действия в интерфейсе"),
                    LegendItem("17", "Левые Status keys", "Динамические функции"),
                    LegendItem("18", "Клавиши меню", "Открытие меню активного окна")
                ),
                hotspots = listOf(
                    Hotspot("1", 0.12f, 0.18f),
                    Hotspot("4", 0.88f, 0.12f),
                    Hotspot("5", 0.92f, 0.45f),
                    Hotspot("13", 0.15f, 0.72f),
                    Hotspot("14", 0.22f, 0.72f),
                    Hotspot("16", 0.08f, 0.55f)
                ),
                checks = listOf("Нашёл E-STOP", "Понимаю Space Mouse", "Вижу переключатель режимов")
            ),
            Step(
                title = "Задний вид и Enabling",
                text = "На обратной стороне — разрешающие выключатели (enabling) и дополнительный Start.",
                imageRes = R.drawable.ref_kcp_rear,
                caption = "Рис. 4-4 • Задний вид KCP",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.photo_kcp_rear_full, "Фотография задней панели KCP2")
                ),
                diagram = "kcp-enabling",
                msgType = "danger",
                msgText = "В T1/T2 enabling должен быть в ЦЕНТРАЛЬНОМ положении. Три позиции: не нажат → центр → паника.",
                legend = listOf(
                    LegendItem("1", "Рейтинговая пластина", "Паспортные данные KCP"),
                    LegendItem("2", "Start (сзади)", "Дублирующий ключ запуска"),
                    LegendItem("3–5", "Enabling switches", "3 позиции: отпущено / центр / паника")
                ),
                checks = listOf("Знаю 3 позиции enabling", "Понимаю: в AUT enabling не работает")
            ),
            Step(
                title = "Пример: безопасный ручной ход",
                text = "Типовая последовательность для перемещения робота вручную в цехе.",
                msgType = "warning",
                msgText = "Всегда проверяйте зону перед движением. Рука на enabling, взгляд на робота.",
                legend = listOf(
                    LegendItem("1", "Режим", "Поставить T1"),
                    LegendItem("2", "Drives ON", "Включить приводы"),
                    LegendItem("3", "Enabling", "Среднее положение"),
                    LegendItem("4", "Space Mouse / Jog", "Двигать на малой скорости"),
                    LegendItem("5", "STOP / E-STOP", "При любой опасности")
                ),
                checks = listOf("Отработал последовательность в уме")
            )
        )
    ),
    Procedure(
        id = "keypad-numpad",
        title = "Клавиатура и NumPad",
        subtitle = "NUM • SHIFT • SYM • управление курсором",
        icon = "⌨️",
        category = "interface",
        steps = listOf(
            Step(
                title = "Буквенная клавиатура",
                text = "Клавиши-модификаторы работают на одно нажатие (не нужно удерживать), кроме постоянного CAPS через SYM+SHIFT.",
                imageRes = R.drawable.kcp_keypad,
                caption = "Фото клавиатуры KCP2",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_keypad, "Схема клавиатуры в руководстве KSS 5.5")
                ),
                legend = listOf(
                    LegendItem("NUM", "NUM", "Переключение NumPad: цифры ↔ управление"),
                    LegendItem("ALT", "ALT", "Ярлыки; активен на одно нажатие"),
                    LegendItem("SHIFT", "SHIFT", "Верхний регистр на одну букву"),
                    LegendItem("SYM+SHIFT", "CAPS", "Постоянный верхний регистр"),
                    LegendItem("SYM", "SYM", "Вторичные символы (# на E и т.п.)")
                ),
                checks = listOf("Понимаю NUM / SHIFT / SYM")
            ),
            Step(
                title = "Цифровая клавиатура (режим управления)",
                text = "Когда NUM в режиме управления, цифры становятся командами редактирования.",
                imageRes = R.drawable.kcp_numpad,
                caption = "Фото цифровой клавиатуры KCP2",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_numpad, "Схема назначений NumPad в руководстве KSS 5.5")
                ),
                msgType = "info",
                msgText = "Статус NUM отображается в строке состояния (иконка слева).",
                legend = listOf(
                    LegendItem("0", "INS", "Вставка / замена"),
                    LegendItem(".", "DEL", "Удалить справа от курсора"),
                    LegendItem("←", "Backspace", "Удалить слева"),
                    LegendItem("1", "END", "В конец строки"),
                    LegendItem("2", "CTRL", "Комбинации"),
                    LegendItem("3", "PG DN", "Страница вниз"),
                    LegendItem("5", "UNDO", "Отмена (может не поддерживаться)"),
                    LegendItem("6", "TAB", "Следующий элемент UI"),
                    LegendItem("7", "HOME", "В начало строки"),
                    LegendItem("8", "LDEL", "Удалить строку"),
                    LegendItem("9", "PG UP", "Страница вверх")
                ),
                checks = listOf("Знаю INS, DEL, HOME, END, TAB")
            ),
            Step(
                title = "Пример: правка имени программы",
                text = "Откройте Navigator и выделите нужный файл. До изменения проверьте имя и каталог. Вызовите команду переименования через доступное меню, установите курсор в поле имени и используйте NUM в режиме ввода текста, а не управления. ALT/SHIFT/SYM применяйте по подсказкам клавиатуры. Подтвердите Enter и проверьте, что изменился только нужный файл. Не переименовывайте системные файлы KSS и технологические файлы без согласования.",
                legend = listOf(
                    LegendItem("1", "Стрелки / TAB", "Дойти до поля имени"),
                    LegendItem("2", "NUM→упр.", "При необходимости режим управления"),
                    LegendItem("3", "Ввод", "Исправить текст"),
                    LegendItem("4", "Enter", "Сохранить и закрыть форму")
                ),
                checks = listOf("Могу переименовать программу на пульте")
            )
        )
    ),
    Procedure(
        id = "mode-switch",
        title = "Переключатель режимов",
        subtitle = "T1 • T2 • AUT • AUT EXT",
        icon = "🔄",
        category = "interface",
        steps = listOf(
            Step(
                title = "Режимы работы",
                text = "Режим выбирается ключом на переключателе KCP. Ключ можно вынуть — переключатель блокируется.",
                imageRes = R.drawable.kcp_modes,
                caption = "Переключатель режимов KCP2",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_modes, "Описание режимов работы из руководства KSS 5.5"),
                    ReferenceIllustration(R.drawable.photo_modes_page, "Иллюстрация панели режимов")
                ),
                msgType = "danger",
                msgText = "Смена режима при выполняемой программе вызывает останов. T1/T2 — режимы наладки с удержанием enabling; AUT — автономный автоматический режим; AUT EXT — внешний запуск от PLC/ячейки. Конкретные ограничения скорости и функции зависят от конфигурации безопасности робота. Не используйте смену режима как способ сброса ошибки.",
                legend = listOf(
                    LegendItem("T1", "Test 1", "Ручной, пониженная скорость, нужен enabling"),
                    LegendItem("T2", "Test 2", "Ручной/тест, выше скорость, enabling"),
                    LegendItem("AUT", "Automatic", "Автомат с пульта, enabling не нужен"),
                    LegendItem("EXT", "AUT EXT", "Автомат от PLC / внешней системы")
                ),
                checks = listOf("Знаю разницу T1 и AUT", "Понимаю роль ключа")
            ),
            Step(
                title = "Пример: подготовка к AUT",
                text = "До выбора AUT программа должна быть проверена в T1 без дуги, затем с технологическим процессом по утверждённой процедуре. Подтвердите правильный Tool/Base, стартовую точку, положение кабелей, отсутствие препятствий и готовность источника. Убедитесь, что все ограждения и защитные устройства восстановлены и проверены. Выберите AUT только по правилам вашей ячейки; первый автоматический цикл контролируйте с безопасного места. Для AUT EXT отдельно проверьте handshake с PLC и межблокировки.",
                legend = listOf(
                    LegendItem("1", "Стоп", "Остановить программу"),
                    LegendItem("2", "Ключ", "Вставить и выбрать AUT"),
                    LegendItem("3", "Drives", "Приводы ON"),
                    LegendItem("4", "Старт", "Start с пульта"),
                    LegendItem("5", "Наблюдение", "Контроль первого цикла")
                ),
                checks = listOf("Знаю чек-лист перед AUT")
            )
        )
    ),
    Procedure(
        id = "hmi-keys",
        title = "Клавиши KUKA.HMI",
        subtitle = "Status keys • Softkeys • Окна",
        icon = "🖥️",
        category = "interface",
        steps = listOf(
            Step(
                title = "Status keys и Softkeys",
                text = "Иконки меняются динамически. Status keys — в основном робот и значения; Menu keys — меню активного окна; Softkeys — контекст снизу.",
                imageRes = R.drawable.kcp_hmi_keys,
                caption = "Клавиши Status, Menu и Softkeys",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_hmi_keys, "Схема обозначений клавиш из руководства KSS 5.5"),
                    ReferenceIllustration(R.drawable.photo_hmi_softkeys, "Пример экрана KUKA.HMI")
                ),
                legend = listOf(
                    LegendItem("1–2", "Левые Status", "Функции + иконки"),
                    LegendItem("3–4", "Menu keys", "Меню активного окна"),
                    LegendItem("5–6", "Правые Status", "Функции + иконки"),
                    LegendItem("7–8", "Softkeys", "Контекстные действия")
                ),
                checks = listOf("Отличаю Status, Menu и Softkeys")
            ),
            Step(
                title = "Окна интерфейса",
                text = "До 3 окон одновременно. Клавиша выбора окна переключает; активное — с синим фоном.",
                imageRes = R.drawable.kcp_hmi_windows,
                caption = "Окна KUKA.HMI",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_hmi_windows, "Схема расположения окон в руководстве"),
                    ReferenceIllustration(R.drawable.photo_hmi_windows, "Пример окон HMI")
                ),
                legend = listOf(
                    LegendItem("1", "Главное", "Navigator или программа"),
                    LegendItem("2", "Сообщения", "Ошибки, система, диалоги"),
                    LegendItem("3", "Опции", "Временные окна функций (не больше одного)")
                ),
                checks = listOf("Умею переключать окна")
            ),
            Step(
                title = "Пример: прочитать сообщение и открыть программу",
                text = "Откройте окно сообщений, прочитайте полный текст, номер и источник сообщения. Сначала устраните первопричину: проверьте режим, enabling, приводы, периферию и I/O. Только после устранения причины подтвердите сообщение (Acknowledge). Затем вернитесь в Navigator, выберите требуемую программу и откройте её для просмотра. Перед запуском проверьте имя, путь, Tool/Base и активную строку; не запускайте программу только потому, что сообщение удалось квитировать.",
                legend = listOf(
                    LegendItem("1", "Окно сообщений", "Прочитать и Acknowledge"),
                    LegendItem("2", "Выбор окна", "Вернуться в главное"),
                    LegendItem("3", "Navigator", "Выбрать программу"),
                    LegendItem("4", "Select / Open", "Открыть для просмотра или запуска")
                ),
                checks = listOf("Могу сбросить сообщение и открыть программу")
            )
        )
    ),
    Procedure(
        id = "statusbar",
        title = "Строка состояния",
        subtitle = "S / I/O / R • режим • override",
        icon = "📊",
        category = "interface",
        steps = listOf(
            Step(
                title = "Элементы status bar",
                text = "Нижняя строка всегда показывает состояние интерпретатора, приводов, программы и режима.",
                imageRes = R.drawable.kcp_statusbar,
                caption = "Строка состояния KUKA.HMI",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_statusbar, "Схема индикаторов Status bar"),
                    ReferenceIllustration(R.drawable.photo_status_bar, "Пример строки состояния на экране KCP")
                ),
                legend = listOf(
                    LegendItem("1", "NUM", "Режим цифровой клавиатуры"),
                    LegendItem("2", "Aa", "Верхний / нижний регистр"),
                    LegendItem("3", "S", "Интерпретатор: серый/красный/зелёный"),
                    LegendItem("3", "I/O", "Приводы: зелёный = готовы, красный = нет"),
                    LegendItem("3", "R", "Программа: не выбрана / идёт / стоп / конец"),
                    LegendItem("4–5", "Имя и блок", "Текущая программа и номер строки"),
                    LegendItem("6", "Режим", "T1 / T2 / AUT / EXT"),
                    LegendItem("7", "Override", "Текущий % скорости"),
                    LegendItem("8", "Имя робота", "Системное имя"),
                    LegendItem("9", "Время", "Системные часы")
                ),
                checks = listOf("Читаю S, I/O, R по цветам", "Вижу текущий override")
            ),
            Step(
                title = "Диагностика: робот не выполняет движение",
                text = "Проверьте строку состояния в одном порядке: активен ли нужный режим; не остановлен ли интерпретатор; готовы ли приводы; выбрана ли программа и правильная ли строка активна; не установлен ли нулевой или ограниченный override. Затем откройте окно сообщений и найдите самое раннее необработанное сообщение — более поздние ошибки могут быть следствием первой. Не повышайте override и не квитируйте ошибку до понимания её причины.",
                msgType = "warning",
                msgText = "Если I/O красный — приводы не готовы. Если S красный — интерпретатор остановлен.",
                legend = listOf(
                    LegendItem("1", "I/O", "Зелёный? → иначе Drives ON / сброс"),
                    LegendItem("2", "S", "Зелёный при Run"),
                    LegendItem("3", "R", "Программа выбрана и на нужной строке"),
                    LegendItem("4", "Режим", "T1 + enabling для ручного"),
                    LegendItem("5", "Сообщения", "Проверить окно сообщений")
                ),
                checks = listOf("Могу объяснить «не едет» по status bar")
            )
        )
    ),
    Procedure(
        id = "cables",
        title = "Кабели и разъёмы",
        subtitle = "Моторные, данные, X11, питание",
        icon = "🔌",
        category = "wiring",
        steps = listOf(
            Step(
                title = "Основные группы кабелей",
                text = "Не путайте силовые моторные линии с линиями обратной связи, KCP, полевой шиной и цепями безопасности. Перед осмотром или отсоединением кабеля переведите ячейку в безопасное состояние и выполните требования LOTO/электробезопасности предприятия. Разъёмы и назначение линий сверяйте с электрической схемой именно этого шкафа; цвет или внешний вид кабеля не подтверждает назначение.",
                diagram = "cable-groups",
                legend = listOf(
                    LegendItem("M", "Моторные", "Питание серводвигателей осей"),
                    LegendItem("D", "Данные / Resolver", "Обратная связь энкодеров"),
                    LegendItem("X11", "Safety", "E-STOP, enabling, ограждения"),
                    LegendItem("PE", "Земля", "Эквипотенциальная связь робот↔шкаф")
                ),
                checks = listOf("Различаю мотор / данные / X11")
            ),
            Step(
                title = "Порядок подключения (пример)",
                text = "Ниже приведён обзор зависимостей, а не инструкция для самостоятельного электромонтажа. Монтаж выполняет квалифицированный персонал при снятом питании и подтверждённом отсутствии опасного напряжения. Последовательность, моменты затяжки, экраны, PE и проверка изоляции определяются схемой и инструкцией производителя шкафа. После подключения каждый разъём маркируют и проверяют перед подачей питания.",
                diagram = "power-sequence",
                msgType = "warning",
                msgText = "Питание шкафа — в конце, после проверки механики и X11.",
                legend = listOf(
                    LegendItem("1", "Механика", "Робот закреплён, зоны размечены"),
                    LegendItem("2", "Мотор + данные", "Кабели осей до шкафа"),
                    LegendItem("3", "X11", "Цепи безопасности"),
                    LegendItem("4", "KCP", "Пульт"),
                    LegendItem("5", "PE", "Земля"),
                    LegendItem("6", "Питание", "Главный выключатель")
                ),
                checks = listOf("Знаю порядок: безопасность до питания")
            ),
            Step(
                title = "Интерфейс X11",
                text = "X11 — интерфейс внешних цепей, который в этой конфигурации связан с E-STOP, защитными ограждениями и другими сигналами безопасности. Фактическое назначение контактов, перемычек и каналов зависит от версии шкафа, safety-модуля и проекта ячейки. Не используйте универсальную распиновку из стороннего примера. Перед вводом в эксплуатацию проверьте каждую safety-функцию по электрической схеме и протоколу валидации.",
                diagram = "x11-role",
                msgType = "danger",
                msgText = "При отсоединённом KCP его локальная кнопка E-STOP недоступна. Должен оставаться работоспособным внешний E-STOP/контур безопасности, предусмотренный проектом контроллера. Не обходите контакты, не ставьте временные перемычки и не запускайте робот, пока проверка safety не завершена.",
                legend = listOf(
                    LegendItem("E-STOP", "Внешний", "Грибок на ограждении / пульте линии"),
                    LegendItem("Door", "Ограждение", "Контакты дверей"),
                    LegendItem("Enabling", "Внешний", "При необходимости")
                ),
                checks = listOf("Понимаю роль X11")
            )
        )
    ),
    Procedure(
        id = "kcp-connect",
        title = "Подключение KCP (hot-plug)",
        subtitle = "Кнопка запроса • 60 с • LED",
        icon = "🔗",
        category = "wiring",
        steps = listOf(
            Step(
                title = "Соединитель и индикация",
                text = "Опция KR C2: можно снимать KCP на работающем контроллере. На стыке — красный Fault LED и зелёная кнопка Request.",
                imageRes = R.drawable.ref_kcp_connector,
                caption = "Рис. 4-5 • KCP connector LEDs",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.kcp_connector, "Вид соединителя KCP2")
                ),
                legend = listOf(
                    LegendItem("1", "Fault LED", "Красный — неисправность KCP"),
                    LegendItem("2", "Request", "Зелёная кнопка + LED запроса")
                ),
                checks = listOf("Нашёл кнопку запроса")
            ),
            Step(
                title = "Отключение KCP",
                text = "Перед снятием проверьте, что робот и ячейка находятся в безопасном состоянии. На разъёме KCP нажмите и удерживайте Request не менее 1 секунды. Дождитесь мигания зелёного индикатора и погасания экрана. Отсоедините пульт в пределах 60 секунд после запроса. Не тяните за кабель и не обходите блокировку разъёма.",
                imageRes = R.drawable.photo_kcp_hotplug,
                caption = "Иллюстрация процедуры снятия KCP из руководства KSS",
                additionalImages = listOf(ReferenceIllustration(R.drawable.ref_kcp_connector, "Обозначения кнопки Request и индикатора Fault")),
                msgType = "danger",
                msgText = "При снятии без Request контроллер может выполнить аварийный останов. После отсоединения E-STOP на самом KCP недоступен: внешний аварийный останов ячейки должен оставаться работоспособным. Не запускайте робот без проверенной внешней цепи E-STOP.",
                legend = listOf(
                    LegendItem("1", "Request ≥1 с", "Зелёный LED мигает, экран гаснет"),
                    LegendItem("2", "≤ 60 с", "Отсоединить разъём"),
                    LegendItem("3", "Убрать", "Хранить вне доступа операторов")
                ),
                checks = listOf("Знаю: Request → 60 с → убрать пульт")
            ),
            Step(
                title = "Подключение KCP",
                text = "Убедитесь, что тип пульта и режимный переключатель соответствуют контроллеру. Совместите разъём без перекоса, подключите его до штатной фиксации и дождитесь завершения индикации соединения. Проверьте, что HMI загрузился и отображает ожидаемое состояние. Только после этого переходите к проверке управления.",
                imageRes = R.drawable.photo_kcp_rear_full,
                caption = "Фотография задней стороны KCP",
                msgType = "warning",
                msgText = "Вариант (тип) KCP должен совпадать с отключённым.",
                legend = listOf(
                    LegendItem("1", "Режим", "Выставить тот же, что на контроллере"),
                    LegendItem("2", "Вставить", "Соединить разъём"),
                    LegendItem("3", "LED", "Быстрое мигание → постоянный зелёный + HMI")
                ),
                checks = listOf("Подключаю только после совпадения режима")
            )
        )
    ),
    Procedure(
        id = "optics",
        title = "Оптика и сварочный инструмент",
        subtitle = "Горелка • Лазер • Медиа-линии",
        icon = "🔥",
        category = "welding",
        steps = listOf(
            Step(
                title = "Подключение инструмента",
                text = "Механика фланца, медиа (газ, воздух, вода), сигналы и — при необходимости — Ethernet/fieldbus.",
                legend = listOf(
                    LegendItem("1", "Фланец", "Крепление и штифты ориентации"),
                    LegendItem("2", "Медиа", "Газ / охлаждение / воздух"),
                    LegendItem("3", "Сигналы", "Сенсоры, поджиг, полевая шина"),
                    LegendItem("4", "Защита", "Кабель-каналы, изгибы")
                ),
                checks = listOf("Проверил механику и медиа")
            ),
            Step(
                title = "После подключения",
                text = "Обновить Load data, перекалибровать TCP, проверить на малой скорости.",
                msgType = "warning",
                msgText = "Смена горелки без TCP = смещение шва.",
                legend = listOf(
                    LegendItem("1", "Load", "Масса и ЦМ"),
                    LegendItem("2", "TCP", "4-point или аналог"),
                    LegendItem("3", "Тест", "Подход к точке на T1")
                ),
                checks = listOf("Load и TCP обновлены")
            )
        )
    ),
    Procedure(
        id = "mastering",
        title = "Мастеринг осей",
        subtitle = "Когда нужен • EMT • позиция • сохранение",
        icon = "🎯",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Когда нужен мастеринг",
                text = "Без освоения нельзя надёжно идти в запрограммированные точки и в декартовой системе.",
                imageRes = R.drawable.ref_comm72,
                caption = "Рис. 5-2 • Пример mastering position",
                msgType = "info",
                msgText = "Позиция освоения похожа у типа, но точные значения могут отличаться даже у одинаковых роботов.",
                legend = listOf(
                    LegendItem("1", "Ввод в эксплуатацию", "Первый пуск"),
                    LegendItem("2", "Двигатель / RDC", "После замены"),
                    LegendItem("3", "Без контроллера", "Двигали вручную / release"),
                    LegendItem("4", "Редуктор", "После замены — сначала снять старый mastering"),
                    LegendItem("5", "Удар / столкновение", "Hard stop >250 мм/с или коллизия")
                ),
                checks = listOf("Знаю случаи, когда mastering обязателен")
            ),
            Step(
                title = "Виды операций",
                text = "First mastering, teach offset, check — разные цели.",
                legend = listOf(
                    LegendItem("1", "First mastering", "Первичное освоение без нагрузки"),
                    LegendItem("2", "Teach offset", "Смещение после установки инструмента"),
                    LegendItem("3", "Check", "Проверка текущего освоения"),
                    LegendItem("4", "Unmaster", "Снять данные оси вручную перед новым mastering после редуктора")
                ),
                checks = listOf("Отличаю first / offset / check")
            ),
            Step(
                title = "Мастеринг с EMT",
                text = "Электронный mastering tool в калибровочный картридж оси; сигнал — на X32.",
                msgType = "warning",
                msgText = "Сначала EMT, потом кабель. Снятие: сначала кабель, потом EMT.",
                legend = listOf(
                    LegendItem("1", "Без нагрузки", "Для первого освоения — без инструмента"),
                    LegendItem("2", "Картридж", "На ось"),
                    LegendItem("3", "EMT", "Вкрутить"),
                    LegendItem("4", "X32", "Сигнальный кабель"),
                    LegendItem("5", "HMI", "Выполнить mastering оси"),
                    LegendItem("6", "Снятие", "Кабель → EMT → крышки")
                ),
                checks = listOf("Соблюдаю порядок EMT ↔ кабель")
            ),
            Step(
                title = "Автосохранение и RDC flash",
                text = "В T1/T2 при срабатывании тормозов; в AUT — STOP, E-STOP или Drives OFF. Расхождение с backup → возможна неисправность flash RDC.",
                msgType = "warning",
                msgText = "Сообщение об ошибке flash RDC и \$RDC_FLASH_DEFECT в \$machine.dat — разбирать отдельно.",
                legend = listOf(
                    LegendItem("T1/T2", "Тормоза", "Сохранение при торможении осей"),
                    LegendItem("AUT", "STOP / E-STOP / Drives OFF", "Триггеры сохранения"),
                    LegendItem("Check", "Сверка", "С последней резервной копией")
                ),
                checks = listOf("Понимаю, когда mastering пишется автоматически")
            ),
            Step(
                title = "После мастеринга",
                text = "Все нужные оси Mastered → сохранить → снять EMT → при необходимости teach offset с нагрузкой.",
                legend = listOf(
                    LegendItem("1", "Статус", "Оси освоены"),
                    LegendItem("2", "Инструмент", "Навесить и Load data"),
                    LegendItem("3", "Offset", "Teach offset при необходимости"),
                    LegendItem("4", "TCP", "Калибровка инструмента")
                ),
                checks = listOf("Все рабочие оси в статусе Mastered")
            )
        )
    ),
    Procedure(
        id = "load-data",
        title = "Данные нагрузки (Load)",
        subtitle = "Масса • ЦМ • Инерция",
        icon = "⚖️",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Зачем Load data",
                text = "Контроллер использует модель нагрузки для расчёта динамики робота. Она описывает массу инструмента и оснастки, положение центра тяжести относительно фланца и инерционные характеристики. Если масса или центр тяжести указаны неверно, робот может хуже отслеживать траекторию, вибрировать, выдавать ошибки слежения или выйти за допустимые ограничения. Для каждого реально используемого инструмента должен быть выбран корректный номер TOOL и соответствующий набор нагрузки.",
                diagram = "load-payload",
                msgType = "info",
                msgText = "Не копируйте Load data от похожей горелки или другого робота. Не превышайте паспортную грузоподъёмность и допустимые моменты конкретной модели. Данные берите из чертежа/CAD, паспорта инструмента или утверждённой процедуры Load Determination.",
                legend = listOf(
                    LegendItem("M", "Масса", "кг"),
                    LegendItem("CM", "Центр масс", "X Y Z от фланца"),
                    LegendItem("J", "Инерция", "Моменты")
                ),
                checks = listOf("Знаю параметры Load")
            ),
            Step(
                title = "Ввод и проверка Load data",
                text = "Определите массу всей оснастки, установленной на фланце в рабочей конфигурации: горелка, кронштейн, датчики и кабельный пакет — в пределах методики производителя. Положение центра тяжести задавайте в системе координат фланца с правильными знаками X/Y/Z. Моменты инерции берите из достоверного CAD/измерений или штатного метода определения нагрузки. Сохраните данные в назначенный номер и свяжите его с нужным TOOL/программой. После ввода выполните контроль по процедуре интегратора.",
                legend = listOf(
                    LegendItem("1", "Источник данных", "Паспорт, чертёж или проверенный CAD"),
                    LegendItem("2", "Система координат", "Центр тяжести относительно фланца"),
                    LegendItem("3", "Инерция", "Проверить единицы и оси"),
                    LegendItem("4", "Номер Load/Tool", "Привязать к используемому инструменту"),
                    LegendItem("5", "Контроль", "Проверить по процедуре производителя/интегратора")
                ),
                checks = listOf("Load введён и проверен")
            )
        )
    ),
    Procedure(
        id = "tool-calib",
        title = "Калибровка инструмента",
        subtitle = "TCP • 4-point • XYZ+ABC",
        icon = "📐",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Калибровка TCP",
                text = "TCP (Tool Center Point) — рабочая точка инструмента, относительно которой KSS рассчитывает траекторию. Калибровка состоит из определения положения начала TOOL (XYZ) и ориентации осей инструмента (ABC). Для горелки часто применяют XYZ 4-point: одну и ту же неподвижную точку касаются кончиком проволоки/контрольным штифтом с четырёх различных ориентаций фланца. После этого отдельно задают ориентацию TOOL выбранным методом (например, ABC World или ABC 2-point). Название метода и доступные поля зависят от конфигурации KSS.",
                imageRes = R.drawable.ref_p085,
                caption = "KSS 5.5 — направление осей TOOL",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_emt_tool, "Схема измерительного инструмента")
                ),
                msgType = "warning",
                msgText = "Перед калибровкой зафиксируйте горелку и контрольный штифт. Не используйте деформированный или незакреплённый инструмент. После удара горелки, замены шейки/контактного наконечника или ремонта проверьте TCP заново. Числовой допуск берите из технологии и требований вашей ячейки, не из универсального примера.",
                legend = listOf(
                    LegendItem("4-point", "4 точки", "Типично для горелок"),
                    LegendItem("XYZ", "Линейные", "Смещение"),
                    LegendItem("ABC", "Углы", "Ориентация")
                ),
                checks = listOf("Знаю метод 4-point")
            ),
            Step(
                title = "Практика и проверка",
                text = "Выберите номер TOOL, который использует программа сварки. Задайте контрольную точку на жёсткой оснастке. Подводите инструмент с нескольких существенно различных ориентаций, не меняя саму контрольную точку. После расчёта сохраните результат в правильный номер TOOL, затем проверьте контрольную точку повторным подходом с разных сторон на малой скорости в T1. Если положение меняется при повороте фланца, остановитесь и повторите калибровку — не компенсируйте ошибку смещением Base.",
                legend = listOf(
                    LegendItem("1", "Штифт", "Жёсткий и острый"),
                    LegendItem("2", "Направления", "≥ 4 разных"),
                    LegendItem("3", "Ошибка", "RMS / max в HMI"),
                    LegendItem("4", "Save", "В номер Tool")
                ),
                checks = listOf("TCP проверен с нескольких сторон")
            ),
            Step(
                title = "Имена и номера TOOL / BASE",
                text = "После калибровки запишите назначение каждого номера: например, TOOL для горелки или измерительного инструмента, BASE для стола/кондуктора. Переименование выполняйте через штатный раздел настройки инструмента или базы, не меняя номер, который ожидает существующая программа. После переименования убедитесь, что в SRC/DAT используются правильные номера TOOL_DATA и BASE_DATA. Переименование не изменяет геометрию и само по себе не исправляет неверную калибровку.",
                imageRes = R.drawable.ref_p102,
                caption = "KSS 5.5 · меню переименования инструмента и базы",
                msgType = "warning",
                msgText = "Перед изменением номера или структуры Tool/Base сохраните архив и проверьте все программы, которые используют соответствующие данные.",
                legend = listOf(
                    LegendItem("TOOL", "Инструмент", "Назначение и номер должны совпадать с программой"),
                    LegendItem("BASE", "Оснастка", "Система координат конкретной детали/стола"),
                    LegendItem("SRC/DAT", "Ссылки", "Проверить используемые номера в программе")
                ),
                checks = listOf("Имена понятны оператору", "Номера совпадают с программой")
            )
        )
    ),
    Procedure(
        id = "power-on",
        title = "Включение шкафа и первый запуск",
        subtitle = "Главный выключатель • KSS • cold start",
        icon = "⚡",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Включение контроллера",
                text = "Включите главный переключатель шкафа. ОС и KSS стартуют автоматически. Если Startup отключён — StartKRC.exe в C:\\KRC\\BIN.",
                imageRes = R.drawable.ref_startup,
                caption = "Раздел 4.3 • Включение контроллера и запуск KSS",
                msgType = "info",
                msgText = "При подключении к сети запуск может занять дольше.",
                legend = listOf(
                    LegendItem("1", "Главный выключатель", "Подать питание на шкаф"),
                    LegendItem("2", "Автостарт", "ОС + KSS"),
                    LegendItem("3", "Вручную", "C:\\KRC\\BIN\\StartKRC.exe"),
                    LegendItem("4", "Сеть", "Дольше при сетевом старте")
                ),
                checks = listOf("KSS загрузился", "На KCP виден интерфейс")
            ),
            Step(
                title = "Перед первым движением",
                text = "По обзору ввода в эксплуатацию (глава 5): X11, кабели, KCP, земля, проверка безопасности.",
                imageRes = R.drawable.ref_comm68,
                caption = "Раздел 5.1 • Обзор ввода в эксплуатацию",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.photo_rating_plate, "Фото паспортной таблички для сверки типа и серийного номера")
                ),
                diagram = "power-sequence",
                msgType = "danger",
                msgText = "Без X11 робот не должен запускаться. Неверные machine data — не двигать робот.",
                legend = listOf(
                    LegendItem("1", "Кабели", "Мотор, данные, PE"),
                    LegendItem("2", "KCP", "Подключён"),
                    LegendItem("3", "X11", "E-STOP и ограждения"),
                    LegendItem("4", "Питание", "Только после X11"),
                    LegendItem("5", "Safety", "Проверка E-STOP / дверей"),
                    LegendItem("6", "T1", "Первые тесты только в T1")
                ),
                checks = listOf("X11 подключён", "Внешний E-STOP проверен")
            ),
            Step(
                title = "Пример: чек-лист после включения",
                text = "Типовая последовательность в цехе после подачи питания.",
                legend = listOf(
                    LegendItem("1", "Сообщения", "Прочитать и сбросить критические"),
                    LegendItem("2", "Режим", "T1, ключ на месте"),
                    LegendItem("3", "Status bar", "I/O, S, R — понять состояние"),
                    LegendItem("4", "Drives ON", "Приводы"),
                    LegendItem("5", "Enabling", "Центр, малое движение Space Mouse"),
                    LegendItem("6", "E-STOP тест", "Нажать и сбросить по процедуре")
                ),
                checks = listOf("Сделал безопасное тестовое движение в T1")
            ),
            Step(
                title = "Перезапуск KSS",
                text = "Файл > Выключить KRC → тип старта → Закрыть → Да. Только в T1/T2.",
                msgType = "warning",
                msgText = "Во время перезагрузки не трогать главный выключатель. При системной ошибке всегда cold start.",
                legend = listOf(
                    LegendItem("1", "T1/T2", "Обязательный режим"),
                    LegendItem("2", "Shutdown KRC", "Меню Файл"),
                    LegendItem("3", "Тип старта", "Выбрать"),
                    LegendItem("4", "Не трогать QF", "Главный выключатель не переключать")
                ),
                checks = listOf("Знаю, как перезапустить KSS без обесточивания шкафа")
            )
        )
    ),
    Procedure(
        id = "machine-rdc",
        title = "Machine data и RDC",
        subtitle = "Рейтинг-пластина • RDC ↔ HDD",
        icon = "💾",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Проверка machine data",
                text = "До первого движения откройте на KCP раздел данных робота и зафиксируйте тип, серийный номер и имя machine data. Сверьте их с паспортной табличкой именно этого манипулятора и с резервной документацией поста. Проверьте, что набор machine data предназначен для данного типа и исполнения робота, а версия соответствует установленной KSS. Не выбирайте файл только по похожему названию и не переносите machine data от другого робота.",
                imageRes = R.drawable.ref_comm70,
                caption = "Рис. 5-1 • Рейтинговая таблица",
                msgType = "danger",
                msgText = "Если тип, серийный номер или machine data не совпадают — НЕ включайте движение и не пытайтесь исправить это подбором похожего файла. Неверные данные могут вызвать непредсказуемую кинематику, травму и повреждение оборудования. Требуется проверка ответственным интегратором/KUKA.",
                legend = listOf(
                    LegendItem("1", "Тип робота", "Сверить KR 210 / KR 2210 и конкретное исполнение"),
                    LegendItem("2", "Серийный номер", "Сверить табличку манипулятора с документами поста"),
                    LegendItem("3", "Machine data", "Проверить имя набора в HMI и каталог MADA"),
                    LegendItem("4", "Версия KSS", "Использовать согласованный комплект данных той же версии ПО")
                ),
                checks = listOf("Machine data совпадает с табличкой")
            ),
            Step(
                title = "Предупреждение KSS 5.5 по машинным данным",
                text = "Руководство KSS требует загружать правильные machine data и сравнивать их с данными на рейтинговой табличке. Если набор данных неверен, робот не должен перемещаться: руководство прямо предупреждает о возможных тяжёлых травмах и значительном ущербе имуществу.",
                imageRes = R.drawable.ref_comm69,
                caption = "KSS 5.5 · раздел 5.2 «Проверка машинных данных»",
                msgType = "danger",
                msgText = "При несовпадении остановитесь. Не пробуйте «проверить на малой скорости» и не ищите похожие MADA-файлы — сначала подтвердите комплект данных у ответственного инженера.",
                checks = listOf("Тип робота подтверждён", "Серийный номер подтверждён", "Machine data соответствуют табличке и версии KSS")
            ),
            Step(
                title = "RDC → жёсткий диск (первый пуск)",
                text = "Сообщение о несогласованности RDC и жёсткого диска может возникнуть после первого пуска или замены компонентов. Сначала подтвердите, какой источник данных является правильным для этого робота, проверьте серийный номер и наличие актуального архива. Команду переноса RDC → HDD выполняйте только по сервисной процедуре для конкретной версии контроллера и с правами Expert. Не подтверждайте перенос, если происхождение данных неизвестно.",
                imageRes = R.drawable.ref_comm67,
                caption = "Окно Robot Data / softkey RDC",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.photo_rating_plate, "Иллюстрация для сверки паспортных данных робота")
                ),
                msgType = "warning",
                msgText = "Нужна группа пользователей Expert. Имя machine data с RDC не переносится.",
                legend = listOf(
                    LegendItem("1", "Expert", "Права пользователя"),
                    LegendItem("2", "Данные робота", "Меню Настройка"),
                    LegendItem("3", "Softkey RDC", "Перенос PID/MAM/серийник/наработка"),
                    LegendItem("4", "OK", "Подтвердить")
                ),
                checks = listOf("При необходимости выполнил RDC → HDD")
            ),
            Step(
                title = "HDD → RDC (после замены RDC)",
                text = "После замены RDC направление синхронизации может быть обратным: данные с жёсткого диска переносятся на RDC. Убедитесь, что HDD содержит подтверждённую конфигурацию именно этого робота. Сверьте серийный номер и имя machine data, затем выполните операцию только по руководству KSS 5.5 и инструкции интегратора. Не используйте этот пункт как универсальную команду восстановления.",
                legend = listOf(
                    LegendItem("1", "Expert", "Права"),
                    LegendItem("2", "Данные робота", "Открыть"),
                    LegendItem("3", "Жесткий диск", "Softkey"),
                    LegendItem("4", "OK", "Подтвердить")
                ),
                checks = listOf("Понимаю разницу RDC→HDD и HDD→RDC")
            )
        )
    ),
    Procedure(
        id = "emt-axes",
        title = "EMT по осям A1–A6",
        subtitle = "Предмастеринг • цикл на ось • X32",
        icon = "🧲",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Метки и предмастерская позиция",
                text = "Перед EMT выставьте оси так, чтобы метки мастеринга совпали. Порядок: с A1 вверх.",
                imageRes = R.drawable.ref_master_marks,
                caption = "Рис. 5-4 • Метки освоения на роботе",
                msgType = "warning",
                msgText = "Для A4 и A6 следите за системой энергоподвода — не допустите оборот на 360°.",
                legend = listOf(
                    LegendItem("T1", "Режим", "Только T1"),
                    LegendItem("Jog", "Axis-specific", "Статус-клавиши +/− по осям"),
                    LegendItem("A1→A6", "Порядок", "С первой оси к шестой"),
                    LegendItem("Метки", "Совмещение", "Риски/риски на звеньях")
                ),
                checks = listOf("Все оси в предмастерской позиции", "Программа не выбрана")
            ),
            Step(
                title = "EMT — инструмент и кабель",
                text = "Калибровочный картридж на оси → вкрутить EMT → только потом сигнальный кабель → X32 на base frame.",
                imageRes = R.drawable.photo_emt,
                caption = "Фото/иллюстрация EMT и измерительного подключения",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.ref_emt_tool, "Схема Electronic Measuring Tool и соединения кабеля")
                ),
                msgType = "danger",
                msgText = "Соблюдайте именно порядок установки/снятия из руководства для используемого комплекта EMT. Перед перемещением кабеля исключите натяжение и зацепление. Не допускайте столкновения EMT с конструкцией или вращения оси за пределами разрешённой процедуры.",
                legend = listOf(
                    LegendItem("1", "Колпачок", "Снять с картриджа оси"),
                    LegendItem("2", "EMT", "Вкрутить без кабеля"),
                    LegendItem("3", "Кабель", "На EMT, затем в X32"),
                    LegendItem("4", "Снятие", "Кабель → EMT → крышка")
                ),
                checks = listOf("Запомнил порядок EMT ↔ кабель")
            ),
            Step(
                title = "Цикл на одну ось (First mastering)",
                text = "Выберите First mastering только для оси, подготовленной по инструкции производителя. Сверьте правильность оснастки, EMT-картриджа и измерительного кабеля. Перед запуском убедитесь, что на фланце нет инструмента, если это прямо требуется процедурой для данного робота. Запустите измерительный цикл по командам HMI, удерживайте enabling и Start так, как требует KSS. Не помогайте оси рукой и не пытайтесь обойти останов по усилию. После автоматической остановки проверьте результат в HMI и переходите к следующей оси только при корректном завершении.",
                legend = listOf(
                    LegendItem("1", "Меню", "Первое освоение"),
                    LegendItem("2", "Ось", "Выделена с наименьшим номером"),
                    LegendItem("3", "EMT+X32", "Установить на эту ось"),
                    LegendItem("4", "Master", "Нажать Master"),
                    LegendItem("5", "Enabling+Start", "Движение до дна канавки"),
                    LegendItem("6", "Стоп", "Автостоп, значения сохранены"),
                    LegendItem("7", "Следующая", "Повторить 2–6 для всех осей")
                ),
                checks = listOf("Понимаю цикл одной оси")
            ),
            Step(
                title = "Порядок осей A1–A6",
                text = "Идите от A1 к A6. Окно HMI само подсвечивает следующую. A4–A6 связаны: сброс A4 снимает A5/A6.",
                msgType = "warning",
                msgText = "При удалении mastering A4 также сбрасываются A5 и A6; при сбросе A5 — ещё и A6.",
                legend = listOf(
                    LegendItem("A1", "Основание", "Первой"),
                    LegendItem("A2", "Качание", "После A1"),
                    LegendItem("A3", "Рука", "После A2"),
                    LegendItem("A4", "Кисть 1", "Связана с A5/A6"),
                    LegendItem("A5", "Кисть 2", "Связана с A6"),
                    LegendItem("A6", "Фланец", "Последней")
                ),
                checks = listOf("Иду по осям по порядку", "Знаю связь A4–A6")
            ),
            Step(
                title = "Teach offset с нагрузкой",
                text = "После навески инструмента: Мастер > EMT > … > Смещение. Для разных масс — свой offset (с деталью и без).",
                legend = listOf(
                    LegendItem("1", "Tool №", "Ввести номер инструмента"),
                    LegendItem("2", "Те же условия", "Температура как при first"),
                    LegendItem("3", "Цикл оси", "Как first, кнопка «Учитель»"),
                    LegendItem("4", "Отклонение", "Показ в ° и инкрементах → OK")
                ),
                checks = listOf("Сделал или запланировал offset для рабочей нагрузки")
            )
        )
    ),
    Procedure(
        id = "base-calib",
        title = "Калибровка Base / Frame",
        subtitle = "База детали • 3-point • ABC",
        icon = "📦",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Зачем Base",
                text = "BASE (Base coordinate system) привязывает траекторию к столу, сварочному кондуктору или детали. Программа, записанная в Base, следует положению этой системы координат, а не просто мировым координатам робота. Поэтому после перемещения стола, смены оснастки или корректировки упоров нужно проверить, сохранилась ли привязка. TCP должен быть откалиброван до определения Base.",
                msgType = "info",
                msgText = "Делается после TCP. Для фиксированного инструмента — отдельно калибровка stationary tool / заготовки.",
                legend = listOf(
                    LegendItem("TCP", "Сначала", "Инструмент уже точен"),
                    LegendItem("Base", "Система детали", "X Y Z / A B C"),
                    LegendItem("3-point", "Метод", "Частый для плоскости стола")
                ),
                checks = listOf("TCP готов до калибровки Base")
            ),
            Step(
                title = "Метод 3-point: порядок трёх касаний",
                text = "Метод 3-point использует три физически различимые точки на оснастке. P1 задаёт начало координат Base. P2 определяет положительное направление оси X. P3 задаёт направление в плоскости XY и тем самым ориентацию осей. Точки должны быть расположены так, чтобы однозначно определить плоскость: не выбирайте три точки на одной прямой и не используйте нестабильные/подвижные поверхности. Повторите касание при сомнительной точности." ,
                imageRes = R.drawable.ref_p091,
                caption = "KSS 5.5 — определение Base методом трёх точек",
                additionalImages = listOf(ReferenceIllustration(R.drawable.ref_p085, "Ориентация осей TOOL как предварительное условие")),
                diagram = "tcp-base",
                legend = listOf(
                    LegendItem("P1", "Начало", "Начало координат Base"),
                    LegendItem("P2", "Ось X", "Направление X"),
                    LegendItem("P3", "Плоскость XY", "Точка в плоскости"),
                    LegendItem("Save", "Номер Base", "Записать в Base n")
                ),
                checks = listOf("Могу объяснить 3-point base")
            ),
            Step(
                title = "Проверка и повторная привязка",
                text = "Сохраните Base в заранее назначенный номер и проверьте его на независимой контрольной точке, не использованной при обучении. На малой скорости в T1 сопоставьте ожидаемую позицию TCP с фактическим положением относительно детали. Проверьте также ориентацию инструмента и подход с другой стороны. После смещения оснастки, ремонта стола или изменения точки базирования Base нужно проверить повторно.",
                msgType = "warning",
                msgText = "После перемещения стола/кондуктора — повторить Base или offset.",
                legend = listOf(
                    LegendItem("1", "Точка", "Репер на оснастке"),
                    LegendItem("2", "T1", "Медленный подъезд"),
                    LegendItem("3", "Коррекция", "Переучить Base при ошибке")
                ),
                checks = listOf("Проверил Base на репере")
            )
        )
    ),
    Procedure(
        id = "weld-prep-pendant",
        title = "Подготовка к сварке на пульте",
        subtitle = "Куда нажимать • программа • технология",
        icon = "🎛️",
        category = "welding",
        steps = listOf(
            Step(
                title = "Карта кнопок KCP для сварки",
                text = "Отладка шва почти всегда в T1: режим, приводы, enabling, выбор SRC, пошаговый Start, softkeys технологии.",
                imageRes = R.drawable.weld_pendant_map,
                caption = "Схема: куда жать на KCP при подготовке шва",
                msgType = "info",
                msgText = "В AUT/EXT запуск часто с линии; отладку траектории и inline делайте в T1.",
                legend = listOf(
                    LegendItem("1", "Режим T1", "Переключатель слева сверху"),
                    LegendItem("2", "Drives ON", "Приводы"),
                    LegendItem("3", "Enabling", "Центр, сзади пульта"),
                    LegendItem("4", "Program", "Navigator → SRC"),
                    LegendItem("5", "Start / Back", "Вперёд / назад по шагам"),
                    LegendItem("6", "STOP", "Останов"),
                    LegendItem("7", "Softkeys", "Параметры дуги / технологии"),
                    LegendItem("8", "Override", "Status keys — % скорости")
                ),
                hotspots = listOf(
                    Hotspot("1", 0.12f, 0.18f),
                    Hotspot("4", 0.88f, 0.12f),
                    Hotspot("5", 0.15f, 0.72f),
                    Hotspot("6", 0.22f, 0.72f)
                ),
                checks = listOf("Знаю T1 + enabling + Start", "Нашёл softkeys технологии")
            ),
            Step(
                title = "Фото пульта — ориентация",
                text = "Сверьте элементы на реальном KCP: E-STOP, Space Mouse, Start/STOP, softkeys под экраном.",
                imageRes = R.drawable.ref_kcp_front,
                caption = "Рис. 4-1 • Вид спереди KCP",
                legend = listOf(
                    LegendItem("4", "E-STOP", "Авария — всегда доступна"),
                    LegendItem("5", "Space Mouse", "Подвод к точке шва"),
                    LegendItem("11", "Softkeys", "Технология / inline"),
                    LegendItem("13–14", "Start / STOP", "Пуск и стоп программы")
                ),
                checks = listOf("Ориентируюсь на реальном пульте")
            ),
            Step(
                title = "Пример: открыть программу и встать на шов",
                text = "Типовая последовательность перед первым проходом.",
                legend = listOf(
                    LegendItem("1", "T1", "Ключ режима"),
                    LegendItem("2", "Navigator", "Выбрать Program.SRC"),
                    LegendItem("3", "Select", "Выделить программу"),
                    LegendItem("4", "Строка", "Курсор на LIN/CIRC шва"),
                    LegendItem("5", "Подвод", "Space Mouse / PTP к точке"),
                    LegendItem("6", "Override 10–30%", "Status key"),
                    LegendItem("7", "Start", "Пошагово с enabling")
                ),
                checks = listOf("Могу встать на первую точку шва в T1")
            ),
            Step(
                title = "HMI: окна и сообщения",
                text = "Следите за окном сообщений (ошибки дуги, газа) и status bar (S / I/O / R).",
                imageRes = R.drawable.ref_hmi_windows,
                caption = "Окна HMI — программа, опции, сообщения",
                legend = listOf(
                    LegendItem("1", "Главное", "Текст программы"),
                    LegendItem("2", "Сообщения", "Газ, дуга, коллизия"),
                    LegendItem("3", "Опции", "Технология, tool/base")
                ),
                checks = listOf("Смотрю сообщения перед стартом дуги")
            )
        )
    ),
    Procedure(
        id = "weld-arc",
        title = "Сварка по дуге / радиусу",
        subtitle = "CIRC на части окружности",
        icon = "⌒",
        category = "welding",
        steps = listOf(
            Step(
                title = "Схема дуги",
                text = "Три точки или две + радиус: плавный обход угла, окна, скругления.",
                imageRes = R.drawable.weld_arc,
                caption = "Схема: дуга P1 – Aux – P2",
                legend = listOf(
                    LegendItem("P1", "Вход", "Касание к прямой"),
                    LegendItem("Aux", "Середина дуги", "Высота радиуса"),
                    LegendItem("P2", "Выход", "Стык со следующим LIN")
                ),
                checks = listOf("Отличаю полную окружность и дугу")
            ),
            Step(
                title = "Пример: обход угла рамь",
                text = "LIN до угла → CIRC по радиусу → LIN дальше. Стыки сегментов без рывка TCP.",
                legend = listOf(
                    LegendItem("1", "LIN", "Подход"),
                    LegendItem("2", "CIRC", "Радиус угла"),
                    LegendItem("3", "LIN", "Уход"),
                    LegendItem("4", "Скорость", "Можно снизить на дуге")
                ),
                checks = listOf("Собрал цепочку LIN–CIRC–LIN")
            )
        )
    ),
    Procedure(
        id = "weld-weave",
        title = "Колебания (weave)",
        subtitle = "Зигзаг • амплитуда • заполнение",
                icon = "〰",
        category = "welding",
        steps = listOf(
            Step(
                title = "Схема колебаний",
                text = "Поверх LIN/CIRC накладывается поперечное движение: шире валик, лучше заполнение зазора.",
                imageRes = R.drawable.weld_weave,
                caption = "Схема: weave вдоль линии шва",
                legend = listOf(
                    LegendItem("A", "Амплитуда", "Ширина колебания"),
                    LegendItem("F", "Частота", "Кол-во циклов на мм"),
                    LegendItem("Pattern", "Тип", "Зигзаг / серп / и т.п. в технологии")
                ),
                checks = listOf("Знаю параметры амплитуды и частоты")
            ),
            Step(
                title = "Пример на широком стыке",
                text = "Включить weave в inline/технологии → пробный шов → подстроить амплитуду, чтобы края проваривались без подрезов.",
                msgType = "warning",
                msgText = "Слишком большая амплитуда + высокая скорость = пропуски по краям.",
                legend = listOf(
                    LegendItem("1", "Технология", "Weave on"),
                    LegendItem("2", "Проба", "Короткий шов"),
                    LegendItem("3", "Края", "Осмотр катета"),
                    LegendItem("4", "Правка", "A / F / V")
                ),
                checks = listOf("Настроил weave на образце")
            )
        )
    ),
    Procedure(
        id = "safety-estop",
        title = "E-STOP и безопасность",
        subtitle = "Локальный • внешний • enabling",
        icon = "🛑",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Кнопка E-STOP на KCP",
                text = "Локальное устройство аварийного останова. При нажатии блокируется до сброса.",
                imageRes = R.drawable.kcp_front,
                caption = "E-STOP — элемент 4 на виде спереди",
                msgType = "danger",
                msgText = "E-STOP не заменяет правильный режим и ограждения. После E-STOP — выяснить причину, затем сброс.",
                legend = listOf(
                    LegendItem("1", "Нажатие", "Немедленный останов"),
                    LegendItem("2", "Фиксация", "Кнопка остаётся нажатой"),
                    LegendItem("3", "Сброс", "Повернуть/потянуть по конструкции"),
                    LegendItem("4", "Сообщения", "Проверить HMI и X11")
                ),
                checks = listOf("Знаю, где E-STOP и как сбросить")
            ),
            Step(
                title = "Enabling в T1/T2",
                text = "На задней стороне KCP расположены трёхпозиционные переключатели согласия. В T1/T2 ручное перемещение разрешено только при удержании переключателя в центральном положении. При полном отпускании или сильном сжатии до аварийного положения разрешение снимается и выполняется защитная остановка. Для Jog используйте только штатную комбинацию режима, enabling и органа перемещения. Не фиксируйте переключатель механически и не заклеивайте его.",
                imageRes = R.drawable.photo_kcp_rear_full,
                caption = "Задняя сторона пульта KCP2 — расположение переключателей согласия",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.kcp_rear, "Общий вид задней стороны KCP2")
                ),
                diagram = "kcp-enabling",
                msgType = "danger",
                msgText = "Enabling KCP относится к ручным режимам T1/T2; он не является разрешением обходить ограждения или safety-цепи. Перед Jog убедитесь, что в опасной зоне никого нет и путь робота свободен. В AUT/AUT EXT действуют другие условия безопасности ячейки.",
                legend = listOf(
                    LegendItem("A", "Отпущено", "Движения запрещены"),
                    LegendItem("B", "Центр", "Разрешение движения"),
                    LegendItem("C", "Паника", "Стоп")
                ),
                checks = listOf("Отработал хват enabling")
            ),
            Step(
                title = "Пример: после срабатывания E-STOP",
                text = "Сначала установите причину останова: локальная кнопка E-STOP, внешний контур, enabling, защитная дверь или ошибка привода. Не сбрасывайте сообщение, пока причина не выяснена. Осмотрите зону, инструмент, кабели и оснастку; убедитесь, что никто не находится в ограждённой зоне. Сброс выполняйте только штатной процедурой вашей ячейки, после чего отдельно проверьте готовность приводов и режим работы.",
                legend = listOf(
                    LegendItem("1", "Причина", "Почему сработал"),
                    LegendItem("2", "Зона", "Никого в опасной зоне"),
                    LegendItem("3", "Сброс кнопки", "На KCP и внешних"),
                    LegendItem("4", "Сообщения", "Acknowledge в HMI"),
                    LegendItem("5", "Drives ON", "Приводы"),
                    LegendItem("6", "Тест", "Малое движение в T1")
                ),
                checks = listOf("Могу безопасно выйти из E-STOP")
            )
        )
    ),
    Procedure(
        id = "krc2-power-setup",
        title = "Питание KR C2, стабилизатор и АКБ",
        subtitle = "3×400 В • 13,5 кВА • АКБ 24 В • X11",
        icon = "🔋",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Требования к сети и стабилизатору",
                text = "При стабильной трёхфазной сети стабилизатор не обязателен. Штатный допуск KUKA KR C2: 3×400 В −10% … 415 В +10% (~360–456 В), 49–61 Гц.",
                msgType = "info",
                msgText = "Нейтраль N на разъёме X1 нужна только для опциональной сервисной розетки 230 В. Сам контроллер работает от 3P + PE.",
                legend = listOf(
                    LegendItem("Мощность", "До 13,5 кВА", "Для тяжёлых роботов серии KR 100–240"),
                    LegendItem("Стабилизатор", "От 15–20 кВА", "Электронный (тиристорный/инверторный), не релейный, с учётом рекуперации"),
                    LegendItem("Защита", "Минимум", "3-фазный автомат, реле контроля фаз/напряжения, заземление PE")
                ),
                checks = listOf("Напряжение в допуске 360–456 В", "Качественное заземление PE подключено")
            ),
            Step(
                title = "Первая проверка шкафа (до питания)",
                text = "Перед поворотом главного выключателя проверьте соединения и состояние буферных батарей.",
                msgType = "danger",
                msgText = "Разъём цепи безопасности X11 подключать и отключать ТОЛЬКО при полностью обесточенном контроллере.",
                legend = listOf(
                    LegendItem("X19", "Пульт KCP2", "Подключён и зафиксирован"),
                    LegendItem("X11", "Безопасность", "Внешний E-STOP/ограждение или тестовая заглушка"),
                    LegendItem("Внутри", "Платы и кулеры", "Материнская плата, DSE, KSD, KPS; датчики вентиляторов в цепи ESC"),
                    LegendItem("АКБ 24 В", "2×12 В", "При разряде: ошибка 284 и сброс юстировки после выключения")
                ),
                checks = listOf("X11 подключён до подачи питания", "Ключ на KCP2 переведён в T1")
            )
        )
    ),
    Procedure(
        id = "manual-mastering-kcp2",
        title = "Ручная юстировка осей (0 часы) на KCP2",
        subtitle = "Подход от + к − • деюстировка • поза KR2210",
        icon = "🧭",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Нулевая поза и метки на KR 210 / KR 2210",
                text = "Подвести ось к 0 означает физически совместить ось с заводской меткой (или дном V-образного паза гильзы), а не обнулить цифру на экране.",
                msgType = "warning",
                msgText = "Подход к нулю ВСЕГДА выполнять от + к − для выбора люфта редуктора. Если проскочили в −, откатитесь в + и зайдите заново.",
                legend = listOf(
                    LegendItem("A1", "≈ 0°", "Башня смотрит прямо вперёд (метка внизу на стыке тумбы)"),
                    LegendItem("A2", "≈ −90°", "Нижняя рука вертикально вверх (большой шарнир плеча)"),
                    LegendItem("A3", "≈ +90°", "Верхняя стрела горизонтально вперёд (локоть)"),
                    LegendItem("A4–A6", "≈ 0°", "Кисть вытянута прямо по линии стрелы, риски совмещены")
                ),
                checks = listOf("Режим T1, POV 10–30%", "Все оси предварительно подведены со стороны +")
            ),
            Step(
                title = "Пошаговая юстировка через «0 часы»",
                text = "В меню выберите «пр. устан → 1 юстировка → 0 часы». Перемещение по списку осей выполняется стрелками ↑ / ↓ справа внизу под жёлтой ↵.",
                legend = listOf(
                    LegendItem("1", "Закрыть лишнее", "Если сначала нужно просто подвигать оси к меткам — закройте окно юстировки и выберите осевую систему A1–A6"),
                    LegendItem("2", "Часовой индикатор", "Снять колпачок, вкрутить индикатор, идти от + к − до дна паза (максимум / разворот стрелки)"),
                    LegendItem("3", "По рискам (временно)", "В POV 1–10% совместить наружные метки на корпусе"),
                    LegendItem("4", "Сохранить", "Нажать программную клавишу «юстир.»")
                ),
                checks = listOf("Оси A1–A6 сохранены (сообщение «Робот юстирован»)")
            ),
            Step(
                title = "Переюстировка и блокировка Justage",
                text = "Если ось уже сохранена, но её нужно переделать заново — сначала сбросьте её статус через «пр. устан → 2 деюстировать».",
                msgType = "info",
                msgText = "Если появляется «Justage | Операция недопускается пока Режим пуска в эксплуатацию активно» — закройте окна (ESC/прерыв) и выполните холодный старт: конфиг → 8 варианты вкл/выкл → 0 Выполнить пуск в холодном состоянии, затем главный выключатель OFF → 15–30 с → ON.",
                legend = listOf(
                    LegendItem("1", "Сброс", "пр. устан → 2 деюстировать → выбрать ось → «деюстир.»"),
                    LegendItem("2", "Повтор", "Вернуться в «пр. устан → 1 юстировка → 0 часы»"),
                    LegendItem("3", "АКБ", "Если юстировка снова слетает — заменить 2×12 В батареи в шкафу")
                ),
                checks = listOf("Проверена работа после перезагрузки")
            )
        )
    ),
    Procedure(
        id = "interbus-wago-diag",
        title = "Шина INTERBUS и модуль WAGO 750-334",
        subtitle = "Светодиоды • Ibus.log • сброс драйвера",
        icon = "💡",
        category = "wiring",
        steps = listOf(
            Step(
                title = "Расшифровка индикаторов WAGO 750-334",
                text = "WAGO 750-334 — полевой интерфейс INTERBUS с оптоволоконным соединением. В этом проекте он связан с платой InterBus (PCI) контроллера KR C2 и локальными модулями 750. Перед диагностикой зафиксируйте, какие индикаторы горят постоянно, мигают или не горят, и сопоставьте их с топологией шины. Сначала проверяйте питание и целостность установленного тракта, затем состояние удалённого сегмента и внутренней шины модулей.",
                diagram = "wago-leds",
                msgType = "info",
                msgText = "В существующей конфигурации поста красный RD на последнем узле кольца отмечен как ожидаемое состояние. Это не универсальное правило для любой топологии: сверяйте RD с проектом INTERBUS и руководством именно к установленному модулю.",
                legend = listOf(
                    LegendItem("READY", "Зелёный", "Питание и готовность модуля в норме"),
                    LegendItem("BA", "Зелёный", "Bus Active — обмен данными по шине идёт"),
                    LegendItem("RC", "Зелёный", "Remote Bus Check — канал связи исправен"),
                    LegendItem("RD", "Красный", "Норма для последнего узла кольца"),
                    LegendItem("I/O RUN", "Зелёный", "Внутренняя шина модулей WAGO работает"),
                    LegendItem("I/O ERR", "Выключен", "Ошибок модулей нет")
                ),
                checks = listOf("BA и RC горят зелёным при вставленном оптическом кабеле")
            ),
            Step(
                title = "Проверка и восстановление связи (если BA и RC погасли)",
                diagram = "interbus-path",
                text = "Если BA/RC погасли или обмен прервался, не начинайте со сброса драйвера. Сначала сохраните снимок индикации и время отказа. По утверждённой процедуре проверьте питание, посадку и целостность оптических соединений, состояние всех узлов кольца и сообщения KRC2. Затем откройте журнал Ibus.log в режиме только чтения и найдите первое событие ошибки. Сопоставьте конфигурацию драйвера с фактическим количеством и порядком модулей. Перезапуск или реконфигурацию выполняйте только после резервирования текущих файлов и согласования с ответственным за ячейку.",
                legend = listOf(
                    LegendItem("1", "Путь меню", "конфиг → 1 вводы/выводы драйвер"),
                    LegendItem("2", "Проверка лога", "«Конфигурация драйвера-вх/вых.» → 0 Открыть ibspci1.ini / 1 Открыть Ibus.log с защитой записи"),
                    LegendItem("3", "Норма в логе", "FW 4.63, HW 22, 500k Baud; модули 0x100, 0x200–0x204 (MPM in/out); конец LAST_ENTRY"),
                    LegendItem("4", "Восстановление", "Только после сохранения архива конфигурации и проверки соответствия модулей: штатный сброс драйвера, затем реконфигурация по регламенту поста")
                ),
                checks = listOf("Конфигурация и лог сохранены до изменений", "READY/BA/RC/RD соответствуют проекту", "Нет новых ошибок в Ibus.log и KSS", "I/O проверены без запуска сварочного процесса")
            )
        )
    ),
    Procedure(
        id = "krc2-io-map",
        title = "Карта сигналов E/A: KRC2 ↔ SKS Q8p",
        subtitle = "Вводы 25–28 • Выводы 9–30 • тест в T1",
        icon = "🎛️",
        category = "wiring",
        steps = listOf(
            Step(
                title = "Цифровые ВВОДЫ (вкладка «вводы»)",
                text = "Входы показывают состояние, которое возвращает сварочный источник через интерфейс полевого ввода/вывода. На KCP откройте монитор цифровых входов и сначала проверьте имя сигнала, номер канала и фактическое состояние. Переключение между вкладками «вводы» и «выводы» в этой конфигурации выполняется клавишей Tab +. Не делайте вывод по одному цвету: сверяйте отображение TRUE/FALSE с логикой и электрической схемой поста.",
                msgType = "info",
                msgText = "Входы нельзя включать вручную — они показывают реальное состояние от сварочного источника.",
                legend = listOf(
                    LegendItem("25", "welding ready", "Готовность источника (при рабочей связи горит красным / TRUE)"),
                    LegendItem("26", "release", "Разрешение сварки от источника"),
                    LegendItem("27", "allarm", "Авария сварочного поста (в норме выключен)"),
                    LegendItem("28", "kontakt", "Контакт проволоки / датчик")
                ),
                checks = listOf("Ввод 25 (welding ready) = TRUE", "Ввод 27 (allarm) = FALSE")
            ),
            Step(
                title = "Цифровые ВЫВОДЫ (вкладка «выводы»)",
                text = "Выходы — это команды робота внешнему оборудованию: выбор задания, газ-тест, подача проволоки, включение сварки и периферийные устройства. Их ручной тест может вызвать физическое движение механизма, подачу проволоки, газ или включение источника. Любой тест допускается только по утверждённой процедуре наладки в T1, с удержанием enabling, свободной и ограждённой зоной, информированным персоналом и готовым E-STOP. Никогда не принуждайте safety-сигналы и не проверяйте выходы при людях в рабочей зоне.",
                diagram = "io-handshake",
                msgType = "warning",
                msgText = "Карта OUT 9–30 в этом приложении относится к конкретной конфигурации данного поста KRC2 ↔ Q8p. Перед использованием сравните канал, текстовое имя, назначение и полярность с электрической схемой вашей ячейки. Не переносите номера сигналов на другой контроллер без проверки.",
                legend = listOf(
                    LegendItem("9 / 10", "spray / clean torch", "Опрыскивание и очистка горелки"),
                    LegendItem("11 / 12", "torch lock / unlock", "Фиксация / расфиксация горелки"),
                    LegendItem("13 / 14", "clean up / down", "Движение станции очистки"),
                    LegendItem("17–21", "teil 1, 2, 4, 8, 16", "Двоичный выбор номера задания T на Q8p"),
                    LegendItem("22–23", "group 1, 2", "Выбор группы программ G на Q8p"),
                    LegendItem("25", "welding on", "Пуск / стоп сварки"),
                    LegendItem("26", "gas test", "Проверка / продувка газа"),
                    LegendItem("27 / 28", "feed fwd / rev", "Подача / отмотка проволоки"),
                    LegendItem("29 / 30", "p 1 / p 2", "Выбор программы P1 / P2 на Q8p")
                ),
                checks = listOf("Сверена карта каналов с электрической схемой", "Проверена логика входов без ручного изменения", "Для теста выходов оформлено разрешение на безопасную наладку", "Никто не находится в зоне робота и подачи проволоки")
            )
        )
    ),
    Procedure(
        id = "sks-q8p-setup",
        title = "Настройка источника SKS / Leipold Q8p",
        subtitle = "EDITMODE • CO2/Corgon18 • P1/P2 • проволока",
        icon = "⚡",
        category = "welding",
        steps = listOf(
            Step(
                title = "Главный экран и вход в редактирование",
                text = "На данном посту при управлении от KRC2 экран MULTIPROCESS-Q8p показывает внешний режим процесса (MIG/MAG Extern), текущую группу/задание и состояние выбранной программы. До изменения параметров зафиксируйте текущие значения P1/P2, активный режим OP-MODE и тип материала/проволоки. Проверьте, что источник действительно находится под внешним управлением, а не в локальном режиме редактирования. Названия меню могут отличаться в зависимости от версии контроллера SKS.",
                diagram = "q8p-controls",
                msgType = "warning",
                msgText = "Если на экране Reserve или нет ожидаемого задания — не запускайте процесс. Проверьте выбранные G/T и P1/P2, внешнее управление, разрешающие входы и наличие сохранённых параметров для данного задания.",
                legend = listOf(
                    LegendItem("PAR", "Вход в настройки", "Блок SELECT → EDITMODE (нажимать повторно для перехода между экранами)"),
                    LegendItem("↑ / ↓", "Выбор", "Навигация и изменение параметров"),
                    LegendItem("LCD", "Выход", "Обязательно выйти из EDITMODE перед запуском сварки")
                ),
                checks = listOf("OP-MODE: EXTERN", "Выполнен выход из EDITMODE кнопкой LCD")
            ),
            Step(
                title = "Газ, проволока и рабочие параметры P1 / P2",
                text = "Сверьте маркировку катушки, фактический диаметр проволоки, тип защитного газа и полярность с WPS/технологической картой. Проверьте правильность расходомера, редуктора, газового шланга и направление подачи проволоки. P1 и P2 могут содержать разные значения предварительного газа, стартовой подачи и рабочего режима. Перед редактированием перепишите исходные параметры; меняйте по одному параметру за раз и сохраняйте только утверждённые значения.",
                msgType = "danger",
                msgText = "В проектной настройке этого поста указаны GASPREFLOW 0.20 s и PROG-TIMER 0.2 s (суммарно 0.40 s). Это пример из конфигурации пользователя, а не универсальная настройка Q8p. Сверьте времена с версией SKS, фактическим циклом источника и утверждённой технологией. Длительность OUT 25 согласуйте с интегратором и проверяйте без дуги или в безопасном тестовом режиме.",
                legend = listOf(
                    LegendItem("Газ / диам.", "SHIELDGAS / WIRE", "100%CO2 (или Corgon18); сверить WIRE-DIMENSION (0.8 мм vs 1.2 мм)"),
                    LegendItem("P1 (пример поста)", "GASPREFLOW 0.20s", "В текущей записи проекта PROG-TIMER 0.2s; подтвердить по исходной конфигурации и режиму запуска"),
                    LegendItem("P2 (пример поста)", "Рабочая фаза", "Записанный пример: V_WELD 1.20 m/min, Uweld 17.4 V (−2.4 V), около 152 A; не переносить без WPS"),
                    LegendItem("Подача P2", "WIREFEED1", "Диапазоны старой карты поста: 0.8 мм 4.5–6.5 m/min; 1.0–1.2 мм 5.0–8.0 m/min — сверить с WPS")
                ),
                checks = listOf("Диаметр проволоки совпадает с катушкой", "Скорость подачи P1 снижена до 5–7 m/min")
            )
        )
    ),
    Procedure(
        id = "weld-src-out25",
        title = "WELD.SRC: OUT 25, скорости и защита от прожога",
        subtitle = "Без CONT • POV 100% • SPS.SUB",
        icon = "🛠️",
        category = "welding",
        steps = listOf(
            Step(
                title = "Рабочая структура WELD.SRC",
                text = "В KRL-программе сварочный цикл обычно разделяют на подход, проверку готовности, запуск процесса, рабочее перемещение, окончание сварки и отход. В этой карте используется цифровой выход OUT 25 как welding on. Перед правкой откройте и сохраните резервную копию SRC/DAT, подтвердите номер выхода по электрической схеме и проверьте назначение ArcTech/SKS. Команды OUT/WAIT вставляйте только в правильном контексте программы и проверяйте синтаксис в редакторе KSS.",
                diagram = "weld-cycle",
                msgType = "warning",
                msgText = "Наличие или отсутствие CONT и точный порядок команд должны соответствовать технологическому пакету и проверенной программе данного робота. Пример ниже относится к этой проектной карте, а не является готовой безопасной программой для любой ячейки. Любое изменение проверяйте без дуги в T1 на пониженном override и при свободной зоне.",
                legend = listOf(
                    LegendItem("P1", "PTP 30%", "Безопасный подход над началом шва (Tool[1]:torch)"),
                    LegendItem("P2", "LIN 0.1 м/с", "Точка начала шва, CONT пусто"),
                    LegendItem("Старт", "OUT 25 TRUE", "Затем WAIT Time= 0.3 sec (для проверки на точке без P3 — 2.0–3.0 sec)"),
                    LegendItem("P3", "LIN 0.008 м/с", "Рабочий проход шва, CONT пусто"),
                    LegendItem("Стоп", "OUT 25 FALSE", "Затем WAIT Time= 0.3 sec"),
                    LegendItem("P4", "LIN 0.2 м/с", "Прямой отход вверх от детали")
                ),
                checks = listOf("CONT убран с P2, P3 и OUT 25", "Статус-клавиша горелки слева без красного X")
            ),
            Step(
                title = "Скорость LIN P3 и override",
                text = "Линейная скорость, заданная в LIN, и override на KCP — разные величины: фактическая скорость зависит от режима, ограничений безопасности, конфигурации и заданного override. Для сухого прогона снизьте override до значения, установленного регламентом наладки, и проверьте всю траекторию без дуги. Значения скоростей из таблицы ниже — примеры прежней карты пользователя, а не универсальные режимы сварки. Для производства берите скорости из квалифицированного WPS и согласованной программы.",
                legend = listOf(
                    LegendItem("Сухой тест", "POV 10–30%", "Проверка зазоров без дуги"),
                    LegendItem("Пробная сварка", "POV 100%", "Чтобы LIN P3 шёл ровно на заданной скорости (при 30% вместо 0.02 будет 0.006 м/с → прожог!)"),
                    LegendItem("1,5–2 мм", "0.008–0.012 м/с", "8–12 мм/с"),
                    LegendItem("3–5 мм", "0.006–0.009 м/с", "6–9 мм/с"),
                    LegendItem("6–10 мм", "0.004–0.006 м/с", "4–6 мм/с")
                ),
                checks = listOf("Сначала выполнен сухой прогон в T1 без дуги")
            ),
            Step(
                title = "Защита от прожога при остановке на полшва",
                text = "При аварийном останове, потере разрешения или отказе оси необходимо обеспечить предсказуемое выключение сварочного процесса. Нельзя предполагать, что обычная команда OUT 25 сама по себе выполнит все функции завершения дуги. Проверьте, как выбранный пакет ArcTech/SKS обрабатывает STOP, HOLD, E-STOP и ошибки приводов, какие сигналы подтверждают прекращение дуги и как выполняются burn-back и post-gas.",
                msgType = "danger",
                msgText = "Пользовательская карта предлагает ArcOff или отдельную логику SPS.SUB для снятия welding on. Это не готовая safety-функция и не заменяет проверку штатных реакций пакета. Перед изменением SPS.SUB нужен архив, проверка цикла SPS и тест под контролем интегратора. Не редактируйте safety-программы и цепи аварийной остановки этим способом.",
                legend = listOf(
                    LegendItem("ArcOff", "ArcTech", "Заварка кратера, burn-back, постпродувка и автовыключение дуги при любом останове"),
                    LegendItem("SPS.SUB", "Без ArcTech", "Автоматически сбрасывает \$OUT[25] в FALSE, как только программа перестаёт идти"),
                    LegendItem("Вручную", "Авария", "Если встали на полшва — сразу выключите сварочник или сбросьте OUT 25 в FALSE")
                ),
                checks = listOf("Оператор знает, как экстренно сбросить OUT 25")
            )
        )
    ),
    Procedure(
        id = "krc2-errors-kcp2",
        title = "Реальные коды ошибок KUKA KR C2",
        subtitle = "TPA20 • Justage • 1355 • 1376 • 220 • 284 • 106",
        icon = "🚨",
        category = "diagnostics",
        steps = listOf(
            Step(
                title = "Блокировки сварки и юстировки",
                text = "При появлении сообщения сначала зафиксируйте номер, полный текст, режим робота, состояние приводов и последнее действие оператора. Не исправляйте несколько параметров одновременно. Отделяйте сообщение о требуемом действии (например, enabling) от причины, по которой контроллер запретил движение. Используйте соответствующую процедуру и руководство именно для KSS 5.5 и данного поста.",
                diagram = "kss-diagnostics",
                legend = listOf(
                    LegendItem("TPA20", "RED_T1_OV_CP", "Параметр выбирает ограничение CP-скорости в T1; его изменение не является универсальным исправлением TPA20. Сверьте полный текст сообщения, версию KSS и документацию конкретной ячейки."),
                    LegendItem("Justage", "Режим пуска активен", "Закрыть окна (ESC/прерыв) и выполнить холодный старт (конфиг → 8 → 0, затем OFF/ON глав. выключатель)."),
                    LegendItem("106", "Юстировка A1–A6", "Выполнить «пр. устан → 1 юстировка → 0 часы» строго от + к −."),
                    LegendItem("284", "АКБ 24 В / PM1", "Сели буферные батареи 2×12 В в шкафу — заменить, иначе слетит юстировка.")
                ),
                checks = listOf("Зафиксированы полный текст TPA20, версия KSS, источник (Src.) и конфигурация ячейки")
            ),
            Step(
                title = "Сообщения приводов, запуска и программ",
                text = "Проверьте, появляется ли сообщение сразу после включения, при включении приводов, при Jog, при запуске программы или только при работе сварочного источника. Эта привязка помогает разделить неисправность контроллера, цепи безопасности, привода, периферии и технологического процесса. Запишите последовательность сообщений до квитирования; первое сообщение часто информативнее последующих блокировок.",
                legend = listOf(
                    LegendItem("220 | KS", "Звено пост. тока", "Конденсаторы ещё заряжены после отключения приводов — подождать 5–10 с, «все квит»."),
                    LegendItem("1350", "SAK достигнут", "Норма: робот вышел на стартовую точку программы."),
                    LegendItem("1355", "Кнопка согласия", "Удерживать переключатель согласия на тыльной стороне KCP2 в среднем положении."),
                    LegendItem("1356/1058", "Запрос START-Plus", "Удерживать зелёную кнопку + до остановки на HOME, затем ещё раз +."),
                    LegendItem("1376", "Команды заблокированы", "Приводы выключены или есть ошибка выше — проверить зелёный I, «все квит», журнал."),
                    LegendItem("1421", "Ошибка анализа", "Синтаксическая ошибка в старой программе (например, SASHA1) — не мешает другим.")
                ),
                checks = listOf("Записаны номер и полный текст сообщения", "Определён момент появления ошибки", "Проверена первопричина, а не только последняя блокировка", "Сброс выполнен после устранения причины")
            )
        )
    ),
    Procedure(
        id = "weld-butt-straight",
        title = "Стыковой шов (прямой) + WELD_BUTT.SRC",
        subtitle = "1,5–10 мм • режимы Q8p • выбор G/T",
        icon = "➖",
        category = "welding",
        steps = listOf(
            Step(
                title = "Подготовка кромок и режимы для SKS Q8p",
                text = "Для стыкового шва в нижнем положении (PA) зазор и скорость LIN P3 подбираются по толщине металла. Все скорости LIN указаны для POV 100% в T1/T2.",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_line, "Схема прямолинейной траектории TCP"),
                    ReferenceIllustration(R.drawable.weld_arc, "Схема дуги и ориентации горелки")
                ),
                msgType = "warning",
                msgText = "Проверьте тип проволоки, фактический диаметр, газ, полярность и зажим массы по WPS и документации источника. CO2 и смеси Ar/CO2 дают разные характеристики дуги; нельзя заменять газ или проволоку только по этой справочной таблице. Значения ток/напряжение/подача/скорость ниже — примеры из данного проекта и должны быть подтверждены WPS и пробным швом.",
                legend = listOf(
                    LegendItem("1,5–2 мм", "0.8 мм • PA", "LIN P3: 0.008–0.012 м/с • WIREFEED1 P2: 4.5–6.0 m/min • 95–130 A • ~16–18 V"),
                    LegendItem("3–5 мм", "0.8–1.0 мм • PA", "LIN P3: 0.006–0.009 м/с • WIREFEED1 P2: 6.0–8.5 m/min • 140–190 A • ~18–22 V"),
                    LegendItem("6–10 мм", "1.2 мм • PA", "LIN P3: 0.004–0.006 м/с • WIREFEED1 P2: 7.0–10.0 m/min • 200–260 A • ~23–27 V"),
                    LegendItem("P1 старт", "Поджиг дуги", "GASPREFLOW 0.20s • PROG-TIMER 0.20s • WIREFEED1: 5.0–7.0 m/min (не 20.0!)")
                ),
                checks = listOf("Кромки зачищены, зазор равномерный", "Вылет проволоки 10–15 мм")
            ),
            Step(
                title = "Готовая программа WELD_BUTT.SRC",
                text = "Скопируйте структуру в KRC:\\R1\\PROGRAM\\WELD_BUTT.SRC (вставляйте OUT через верхнее меню «команды → 3 логика → OUT», поле CONT на P2, P3 и OUT 25 оставлять пустым).",
                msgType = "info",
                msgText = "Пример для толщины 3–4 мм, выбор задания T01 (OUT 17 = TRUE), группа G00 (OUT 22/23 = FALSE).",
                legend = listOf(
                    LegendItem("Строки 1–3", "Старт", "INI / PTP HOME Vel= 50 % DEFAULT"),
                    LegendItem("Строки 4–5", "Выбор Q8p", "OUT 22 'group 1' FALSE / OUT 23 'group 2' FALSE / OUT 17 'teil 1' TRUE / OUT 29 'p 1' TRUE"),
                    LegendItem("Строка 6", "Подход P1", "PTP P1 Vel= 35 % PDAT1 Tool[1]:torch Base[0]"),
                    LegendItem("Строка 7", "Начало P2", "LIN P2 Vel= 0.1 m/s CPDAT1 Tool[1]:torch Base[0]  ; CONT пусто"),
                    LegendItem("Строки 8–9", "Пуск дуги", "OUT 25 'welding on' State= TRUE / WAIT Time= 0.5 sec"),
                    LegendItem("Строка 10", "Шов P3", "LIN P3 Vel= 0.008 m/s CPDAT2 Tool[1]:torch Base[0]  ; CONT пусто"),
                    LegendItem("Строки 11–12", "Стоп дуги", "OUT 25 'welding on' State= FALSE / WAIT Time= 0.5 sec"),
                    LegendItem("Строки 13–14", "Отход / дом", "LIN P4 Vel= 0.2 m/s CPDAT3 Tool[1]:torch Base[0] / PTP HOME Vel= 50 % DEFAULT")
                ),
                checks = listOf("Сухой прогон без дуги выполнен в T1", "Начало/конец шва без CONT")
            )
        )
    ),
    Procedure(
        id = "weld-fillet-corner",
        title = "Угловой / тавровый шов (PB) + WELD_FILLET.SRC",
        subtitle = "Катет 3–8 мм • угол горелки 45° • режимы",
        icon = "📐",
        category = "welding",
        steps = listOf(
            Step(
                title = "Положение горелки и режимы по катету",
                text = "В угловом положении (PB) горелка ориентируется по биссектрисе угла (~45° к полкам) и с небольшим наклоном по ходу (10–15° углом вперёд).",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_weave, "Схема маятникового движения для заполнения углового шва"),
                    ReferenceIllustration(R.drawable.weld_line, "Прямой проход вдоль корня шва")
                ),
                msgType = "warning",
                msgText = "Диапазоны ток/напряжение/подача/скорость ниже сохранены как примеры из материалов данного поста. Они не заменяют WPS и не являются универсальным режимом PB. Не повышайте ток/подачу автоматически; контролируйте подрез, непровар корня, выпуклость и равномерность катета.",
                legend = listOf(
                    LegendItem("Катет 3 мм", "0.8 мм • PB", "LIN P3: 0.009–0.012 м/с • WIREFEED1 P2: 5.5–7.5 m/min • 125–155 A • ~18–20 V"),
                    LegendItem("Катет 4–5 мм", "1.0–1.2 мм • PB", "LIN P3: 0.007–0.009 м/с • WIREFEED1 P2: 7.0–9.0 m/min • 170–220 A • ~21–24 V"),
                    LegendItem("Катет 6–8 мм", "1.2 мм • PB", "LIN P3: 0.005–0.007 м/с • либо 2–3 прохода (см. многопроходную сварку)"),
                    LegendItem("Угол", "45° / 10–15°", "На вертикальной стенке при подрезе сместите точку чуть на нижнюю полку")
                ),
                checks = listOf("Проверено, что сопло не упирается в вертикальную полку")
            ),
            Step(
                title = "Готовая программа WELD_FILLET.SRC",
                text = "Отход P4 делайте под 45° от угла (не строго вверх), чтобы сопло не зацепило вертикальную пластину.",
                legend = listOf(
                    LegendItem("1", "Подход P1", "PTP P1 Vel= 35 % PDAT1 Tool[1]:torch Base[0]  ; 50–80 мм от угла"),
                    LegendItem("2", "Вход P2", "LIN P2 Vel= 0.08 m/s CPDAT1 Tool[1]:torch Base[0]  ; точно в корень угла"),
                    LegendItem("3", "Дуга ON", "OUT 25 'welding on' State= TRUE / WAIT Time= 0.4 sec"),
                    LegendItem("4", "Проход P3", "LIN P3 Vel= 0.008 m/s CPDAT2 Tool[1]:torch Base[0]"),
                    LegendItem("5", "Дуга OFF", "OUT 25 'welding on' State= FALSE / WAIT Time= 0.5 sec  ; заварка кратера"),
                    LegendItem("6", "Отход P4", "LIN P4 Vel= 0.2 m/s CPDAT3 Tool[1]:torch Base[0]  ; отвести под 45°")
                ),
                checks = listOf("Отход P4 не задевает стенку")
            )
        )
    ),
    Procedure(
        id = "weld-lap-thin",
        title = "Нахлёсточный и тонкий металл + WELD_LAP.SRC",
        subtitle = "1,0–2,0 мм • защита от прожога • проволока 0.8 мм",
        icon = "🛡️",
        category = "welding",
        steps = listOf(
            Step(
                title = "Как не прожечь тонкий металл",
                text = "Для металла 1–2 мм главные рычаги: проволока 0.8 мм, короткая дуга (коррекция Uweld −1.5…−3.0 V на Q8p) и повышенная линейная скорость.",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_line, "Схема линейной траектории вдоль нахлёста"),
                    ReferenceIllustration(R.drawable.weld_tack, "Схема размещения прихваток перед сваркой")
                ),
                msgType = "danger",
                msgText = "Диапазоны тока, подачи, скорости и коррекции Uweld в этой таблице — примеры из прежней конфигурации конкретного поста, не рекомендации для всех сталей 1–2 мм. Подтвердите параметры WPS и контрольным швом. Не полагайтесь на пользовательский сброс OUT 25 как на safety-функцию; реакцию источника при STOP/HOLD/E-STOP проверяйте с интегратором.",
                legend = listOf(
                    LegendItem("1,0–1,2 мм", "0.8 мм • CO2/Corgon", "LIN P3: 0.012–0.016 м/с • WIREFEED1: 3.5–4.8 m/min • ~75–100 A • Uweld −2.0…−3.0 V"),
                    LegendItem("1,5–2,0 мм", "0.8 мм • CO2/Corgon", "LIN P3: 0.010–0.013 м/с • WIREFEED1: 4.5–6.0 m/min • ~100–130 A • Uweld −1.5…−2.4 V"),
                    LegendItem("Нахлёст", "Прицел", "Сместите кончик проволоки на 0.5–1.0 мм в сторону НИЖНЕЙ пластины (меньше оплавит верхний край)"),
                    LegendItem("Газ", "Corgon18 лучше", "На тонком металле Corgon18 даёт более мягкую дугу и меньше брызг, чем 100% CO2")
                ),
                checks = listOf("Пластины плотно прижаты без щели", "Выбрана проволока 0.8 мм")
            ),
            Step(
                title = "Готовая программа WELD_LAP.SRC",
                text = "Короткая задержка на поджиге (0.45 s — чуть больше суммы 0.20 + 0.20 s на Q8p) и быстрый отрыв без перегрева.",
                legend = listOf(
                    LegendItem("1", "Подход", "PTP P1 Vel= 40 % PDAT1 Tool[1]:torch Base[0]"),
                    LegendItem("2", "Старт P2", "LIN P2 Vel= 0.1 m/s CPDAT1 Tool[1]:torch Base[0]"),
                    LegendItem("3", "Дуга ON", "OUT 25 'welding on' State= TRUE / WAIT Time= 0.45 sec"),
                    LegendItem("4", "Шов P3", "LIN P3 Vel= 0.012 m/s CPDAT2 Tool[1]:torch Base[0]"),
                    LegendItem("5", "Дуга OFF", "OUT 25 'welding on' State= FALSE / WAIT Time= 0.25 sec"),
                    LegendItem("6", "Отход P4", "LIN P4 Vel= 0.25 m/s CPDAT3 Tool[1]:torch Base[0]")
                ),
                checks = listOf("Пробный шов без прожога на обрезке")
            )
        )
    ),
    Procedure(
        id = "weld-tack-stitch",
        title = "Прихватки и прерывистый шов + KRL примеры",
        subtitle = "WELD_TACK.SRC • WELD_STITCH.SRC • учёт 0.40s Q8p",
        icon = "〰️",
        category = "welding",
        steps = listOf(
            Step(
                title = "Прихватки (WELD_TACK.SRC)",
                text = "Прихватка ставится в одной точке без линейного прохода. Обязательно учитывайте задержку SKS Q8p!",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_tack, "Иллюстрация последовательности точечных прихваток")
                ),
                msgType = "warning",
                msgText = "В пользовательской карте этого поста указаны GASPREFLOW 0,20 s и PROG-TIMER 0,20 s (сумма 0,40 s). Это локальный пример, не универсальная задержка. Проверьте логику start sequence и минимальную длительность импульса с руководством SKS и интегратором; не выводите WAIT из простой суммы без анализа handshake.",
                legend = listOf(
                    LegendItem("P1", "Подход", "PTP P1 Vel= 40 % PDAT1 Tool[1]:torch Base[0]"),
                    LegendItem("T1", "Точка 1", "LIN P2 Vel= 0.1 m/s CPDAT1 → OUT 25 TRUE → WAIT 0.9 sec → OUT 25 FALSE → WAIT 0.3 sec"),
                    LegendItem("Подъём", "Между точками", "LIN P3 Vel= 0.2 m/s → PTP P4 Vel= 40 %"),
                    LegendItem("T2", "Точка 2", "LIN P5 Vel= 0.1 m/s CPDAT1 → OUT 25 TRUE → WAIT 0.9 sec → OUT 25 FALSE → WAIT 0.3 sec"),
                    LegendItem("Отход", "Финиш", "LIN P6 Vel= 0.2 m/s → PTP HOME Vel= 50 %")
                ),
                checks = listOf("Время прихватки больше 0.7 s", "Деталь зафиксирована без смещения")
            ),
            Step(
                title = "Прерывистый шов (WELD_STITCH.SRC)",
                text = "Прерывистую схему применяют, когда она допускается WPS и конструкторской документацией. Разбивайте длину на участки, сохраняя заданные длину шва, шаг, перекрытие и порядок укладки. На длинной детали чередуйте участки в последовательности, которая ограничивает накопление тепла и коробление; точный порядок и паузы должны быть указаны технологом. Пример 30 мм шва и 50 мм пропуска — только иллюстрация, не стандарт для любой детали.",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_stitch, "Иллюстрация прерывистого шва с участками и пропусками")
                ),
                legend = listOf(
                    LegendItem("Участок 1", "30 мм шов", "LIN P2 (0.1 м/с) → OUT 25 TRUE → WAIT 0.4s → LIN P3 (0.008 м/с) → OUT 25 FALSE → WAIT 0.3s"),
                    LegendItem("Переход", "50 мм пропуск", "LIN P4 Vel= 0.2 m/s  ; поднять на 15–20 мм и перенести"),
                    LegendItem("Участок 2", "30 мм шов", "LIN P5 (0.1 м/с) → OUT 25 TRUE → WAIT 0.4s → LIN P6 (0.008 м/с) → OUT 25 FALSE → WAIT 0.3s"),
                    LegendItem("Отход", "Финиш", "LIN P7 Vel= 0.2 m/s → PTP HOME Vel= 50 %")
                ),
                checks = listOf("В паузах между швами OUT 25 = FALSE")
            )
        )
    ),
    Procedure(
        id = "weld-circ-pipe",
        title = "Круговой шов и дуга (CIRC) + WELD_CIRC.SRC",
        subtitle = "2 полудуги • перекрытие 5–10 мм • ориентация кисти",
        icon = "⭕",
        category = "welding",
        steps = listOf(
            Step(
                title = "Как строить круг двумя командами CIRC",
                text = "Полная окружность в KUKA записывается двумя полудугами (по 180°), каждая — через вспомогательную точку на дуге и конечную точку.",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_circle, "Схема круговой траектории TCP и вспомогательных точек"),
                    ReferenceIllustration(R.drawable.weld_arc, "Схема дуги и касательного направления горелки")
                ),
                msgType = "warning",
                msgText = "Разделение полного круга на две дуги относится к этому примеру KRL. Проверяйте синтаксис CIRC, порядок вспомогательной/конечной точки и ограничения ориентации в установленной версии KSS. Не допускайте натяжения или перекручивания кабелей; при неожиданном движении остановите сухой прогон.",
                legend = listOf(
                    LegendItem("P2", "Старт (0°)", "LIN P2 (0.1 м/с) — точка начала шва, CONT пусто"),
                    LegendItem("1-я дуга", "0° → 180°", "CIRC P_AUX1, P_MID Vel= 0.008 m/s  (P_AUX1 на 90°, P_MID на 180°, CONT можно на P_MID)"),
                    LegendItem("2-я дуга", "180° → 360°", "CIRC P_AUX2, P_END Vel= 0.008 m/s  (P_AUX2 на 270°, P_END = точка старта + 5–10 мм перекрытия)"),
                    LegendItem("Перекрытие", "5–10 мм", "Закрывает замок шва и убирает кратер на старте")
                ),
                checks = listOf("TCP и Base проверены на полном сухом круге", "Шланг горелки не натягивается", "Нет коллизий и непредусмотренной смены ориентации")
            ),
            Step(
                title = "Готовая программа WELD_CIRC.SRC",
                text = "Ниже показан шаблон команд, а не готовая программа. Координаты P3–P6, направление движения, перекрытие и скорость нужно обучить на реальной детали. Проверьте шов на всём круге, место замыкания, подход/отход и ориентацию инструмента. Перед включением источника выполните сухой цикл без дуги и без персонала в ограждённой зоне.",
                legend = listOf(
                    LegendItem("1", "Подход P1", "PTP P1 Vel= 35 % PDAT1 Tool[1]:torch Base[0]"),
                    LegendItem("2", "Старт P2", "LIN P2 Vel= 0.1 m/s CPDAT1 Tool[1]:torch Base[0]  ; 0°"),
                    LegendItem("3", "Дуга ON", "OUT 25 'welding on' State= TRUE / WAIT Time= 0.45 sec"),
                    LegendItem("4", "Полкруга 1", "CIRC P3, P4 Vel= 0.008 m/s CPDAT2  ; P3=90°, P4=180°"),
                    LegendItem("5", "Полкруга 2", "CIRC P5, P6 Vel= 0.008 m/s CPDAT3  ; P5=270°, P6=365° (перекрытие)"),
                    LegendItem("6", "Дуга OFF", "OUT 25 'welding on' State= FALSE / WAIT Time= 0.4 sec"),
                    LegendItem("7", "Отход P7", "LIN P7 Vel= 0.2 m/s CPDAT4 / PTP HOME Vel= 50 %")
                ),
                checks = listOf("Вспомогательные точки P3 и P5 стоят ровно на радиусе")
            )
        )
    ),
    Procedure(
        id = "weld-multipass-wide",
        title = "Многопроходная и маятниковая сварка + WELD_MULTI.SRC",
        subtitle = "Толщина > 6 мм • смещение проходов • зигзаг без опций",
        icon = "🧱",
        category = "welding",
        steps = listOf(
            Step(
                title = "Правила многопроходной сварки",
                text = "Многопроходную сварку применяют, когда толщина, разделка и требуемые свойства требуют нескольких валиков. Число проходов, порядок корня/заполнения/облицовки, размер каждого валика, межпроходная очистка и допустимая температура задаются WPS. Перед следующим проходом удалите шлак и брызги, проверьте предыдущий валик и отсутствие дефектов. Схемы ниже объясняют принцип смещения, но не задают универсальный маршрут.",
                additionalImages = listOf(
                    ReferenceIllustration(R.drawable.weld_multipass, "Схема расположения нескольких проходов в разделке"),
                    ReferenceIllustration(R.drawable.weld_weave, "Схема маятникового движения горелки")
                ),
                legend = listOf(
                    LegendItem("1 проход", "Корень", "Точка в самом корне разделки/угла; скорость задаётся WPS"),
                    LegendItem("Очистка", "Между слоями", "Удалить шлак/брызги; предельную межпроходную температуру взять из WPS, не использовать универсальное число"),
                    LegendItem("2 проход", "Нижняя полка", "Смещение TCP на 2–3 мм вниз/вправо относительно корня"),
                    LegendItem("3 проход", "Верхняя полка", "Смещение TCP на 2–3 мм вверх/влево, перекрытие 30–50% предыдущего валика")
                ),
                checks = listOf("Выбран правильный порядок перекрытия валиков")
            ),
            Step(
                title = "Пример смещения прохода в KRL (WELD_MULTI.SRC)",
                text = "Если в установленном контроллере нет технологической опции weave, маятниковую траекторию иногда реализуют набором обученных координат и линейных сегментов. Не рассчитывайте смещение только по схеме: задайте точки в правильном Tool/Base и проверьте доступ к стенкам разделки. Шаг зигзага, ширина, скорость и паузы должны быть квалифицированы под реальный процесс. Изменения программ выполняйте после полного архива и проверки без дуги.",
                msgType = "info",
                msgText = "Пары точек для каждого прохода — лишь пример программирования, а не готовый сварочный режим. Согласуйте смещения, очистку и температурный контроль с технологом; перед сваркой проверьте всю геометрию и коллизии на сухом прогоне.",
                legend = listOf(
                    LegendItem("Проход 1", "Корень", "LIN P2_1 → OUT 25 TRUE → WAIT 0.5s → LIN P3_1 (0.007 m/s) → OUT 25 FALSE → WAIT 0.5s"),
                    LegendItem("Отход/пауза", "Остывание", "LIN P4 (0.2 m/s) → WAIT Time= 5.0 sec  ; при необходимости вызов TORCH_CLEAN()"),
                    LegendItem("Проход 2", "Заполнение", "LIN P2_2 → OUT 25 TRUE → WAIT 0.5s → LIN P3_2 (0.006 m/s) → OUT 25 FALSE → WAIT 0.5s"),
                    LegendItem("Зигзаг (KRL)", "Без Weave", "Чередование LIN сдвигом ±2–3 мм по Y/Z через короткие отрезки шагом 4–6 мм")
                ),
                checks = listOf("Проверено отсутствие столкновения сопла на 2-м проходе")
            )
        )
    ),
    Procedure(
        id = "weld-torch-service",
        title = "Обслуживание горелки + TORCH_CLEAN.SRC",
        subtitle = "Станция очистки: OUT 9, 10, 13, 14",
        icon = "🧽",
        category = "welding",
        steps = listOf(
            Step(
                title = "Выходы станции очистки на вашем роботе",
                text = "По вашей карте E/A уже подключена станция очистки и опрыскивания горелки. Вы можете вызывать её как отдельную подпрограмму TORCH_CLEAN() каждые 5–10 циклов.",
                legend = listOf(
                    LegendItem("OUT 9", "spray", "Впрыск антипригарного спрея в сопло"),
                    LegendItem("OUT 10", "clean torch", "Включение фрезы очистки сопла"),
                    LegendItem("OUT 13 / 14", "clean up / down", "Подъём и опускание механизма очистки"),
                    LegendItem("OUT 11 / 12", "torch lock / unlock", "Фиксация / расфиксация горелки (если используется)")
                ),
                checks = listOf("Фреза вращается свободно, спрей заправлен")
            ),
            Step(
                title = "Готовая подпрограмма TORCH_CLEAN.SRC",
                text = "Перед первым запуском обязательно проверьте позиции P_CLEAN_UP и P_CLEAN_IN вручную в T1 на скорости 10–20%!",
                legend = listOf(
                    LegendItem("1", "Подход", "PTP P_CLEAN_UP Vel= 35 %  ; соосно над фрезой"),
                    LegendItem("2", "Опускание", "LIN P_CLEAN_IN Vel= 0.1 m/s  ; сопло надето на фрезу"),
                    LegendItem("3", "Очистка", "OUT 10 TRUE → WAIT Time= 2.0 sec → OUT 10 FALSE"),
                    LegendItem("4", "Подъём", "LIN P_CLEAN_UP Vel= 0.15 m/s"),
                    LegendItem("5", "Спрей", "PTP P_SPRAY Vel= 30 % → OUT 9 TRUE → WAIT 0.5 sec → OUT 9 FALSE → WAIT 0.3 sec"),
                    LegendItem("6", "Выход", "PTP HOME Vel= 50 %")
                ),
                checks = listOf("Центровка сопла над фрезой проверена в T1")
            )
        )
    ),
    Procedure(
        id = "weld-sps-safety",
        title = "Логика OUT 25 и таблица G/T",
        subtitle = "Пользовательская SPS.SUB • выбор задания Q8p OUT 17–23",
        icon = "🛡️",
        category = "welding",
        steps = listOf(
            Step(
                title = "Пример логики снятия OUT 25 в SPS.SUB",
                text = "В материалах данного поста приведён пример дополнительной логики в SPS.SUB, которая при определённых условиях снимает команду welding on (OUT 25). Это только логика управления процессом сварки. Она не является safety-функцией, не заменяет штатную реакцию контроллера и источника на STOP/HOLD/E-STOP, не заменяет защитные цепи и не гарантирует прекращение дуги при любом отказе. Поведение зависит от версии KSS, SPS-цикла, конфигурации SKS и логики ячейки.",
                msgType = "danger",
                msgText = "Не переносите этот фрагмент в реальную систему как готовую защиту. Перед любыми изменениями SPS.SUB сделайте и проверьте полный архив, получите схему и анализ реакции на STOP/HOLD/E-STOP/аварию привода, согласуйте изменение с интегратором. Не редактируйте safety-программы, цепи E-STOP или защитные блокировки этим способом.",
                legend = listOf(
                    LegendItem("Код", "Пример из проекта", "IF NOT \$PRO_ACT THEN  \$OUT[25] = FALSE  ENDIF"),
                    LegendItem("Назначение", "Сброс команды", "Снимает программный запрос OUT 25 при выполнении условия; фактическую реакцию нужно измерить и проверить"),
                    LegendItem("Ограничение", "Не safety", "Не гарантирует снятие дуги и не заменяет ArcOff/защитные цепи/проверку источника")
                ),
                checks = listOf("Пользовательская логика не названа safety-функцией", "Поведение STOP/HOLD/E-STOP проверено интегратором", "Сделан и проверен полный архив перед изменениями")
            ),
            Step(
                title = "Двоичная таблица выбора задания Q8p (OUT 17–23)",
                text = "Номер задания T на SKS Q8p формируется сложением битов OUT 17–21 (teil 1, 2, 4, 8, 16), группа G — выходами OUT 22–23 (group 1, 2).",
                legend = listOf(
                    LegendItem("T 01", "OUT 17", "1 = TRUE (остальные 18–21 FALSE)"),
                    LegendItem("T 02", "OUT 18", "2 = TRUE"),
                    LegendItem("T 03", "OUT 17 + 18", "1 + 2 = 3"),
                    LegendItem("T 04", "OUT 19", "4 = TRUE"),
                    LegendItem("T 05", "OUT 17 + 19", "1 + 4 = 5"),
                    LegendItem("G 00..G 03", "OUT 22 / 23", "00=оба FALSE • 01=OUT 22 • 02=OUT 23 • 03=оба TRUE")
                ),
                checks = listOf("После переключения OUT 17–23 номер G/T обновился на экране Q8p")
            )
        )
    ),
    Procedure(
        id = "kss-archive",
        title = "Резервное копирование KSS 5.5",
        subtitle = "File → Archive • All • Applications • Machine data",
        icon = "💾",
        category = "commissioning",
        steps = listOf(
            Step(
                title = "Подготовка к архивированию",
                text = "Перед созданием архива остановите автоматический цикл штатным способом и убедитесь, что робот находится в безопасном состоянии. Запишите версию KSS, имя контроллера/робота, дату и причину резервирования. Сначала определите точную модификацию шкафа: руководство KSS 5.5 различает доступные носители для KR C2 и KR C2 edition2005. Для KR C2 базовые варианты — дискета или заранее настроенный сетевой путь; writable USB описан для KR C2 edition2005 и должен быть разрешён конфигурацией KRC Configurator. Для USB используйте только носитель, разрешённый KUKA для этой конфигурации. Проверьте, что архив сохраняется именно от этой ячейки. Не извлекайте носитель во время записи.",
                msgType = "warning",
                msgText = "Архив — резервная копия системы, а не универсальный файл для любого KR C2. Содержимое и применимость проверяйте по конкретной версии ПО и конфигурации.",
                legend = listOf(
                    LegendItem("1", "Останов", "Программа не выполняет движение"),
                    LegendItem("2", "Идентификация", "Робот, серийный номер, версия KSS"),
                    LegendItem("3", "Носитель", "Сверить поддержку: KR C2 / edition2005; сетевой путь или допустимый носитель"),
                    LegendItem("4", "Путь", "Сетевой/USB путь предварительно настроить в KRC Configurator; имя с датой и роботом")
                ),
                checks = listOf("Цикл остановлен безопасно", "Версия KSS и робот записаны", "Выбран правильный носитель/каталог")
            ),
            Step(
                title = "Полный архив системы — Archive All",
                text = "В KSS 5.5 откройте меню File → Archive и выберите All (полный архив). Дождитесь сообщения о завершении. Руководство указывает, что All архивирует данные, необходимые для восстановления существующей системы; если выполнять Archive All повторно, существующий архив будет перезаписан. Каждый новый архив поэтому сохраняйте под отдельным именем или предварительно переносите старую копию. После завершения не отключайте USB, пока индикатор носителя не погаснет.",
                msgType = "info",
                msgText = "Полный архив создавайте до изменения machine data, конфигурации драйверов, системных файлов и SPS.SUB. Не используйте старую копию как единственную резервную.",
                diagram = "archive-flow",
                legend = listOf(
                    LegendItem("Menu", "File", "Открыть меню файловых операций"),
                    LegendItem("Archive", "Архив", "Открыть список типов архива"),
                    LegendItem("All", "Полный", "Сохранить полный комплект"),
                    LegendItem("Finish", "Проверка", "Убедиться, что запись завершилась без ошибки")
                ),
                checks = listOf("Archive All завершён без ошибки", "Создан новый файл архива", "Предыдущая копия не перезаписана")
            ),
            Step(
                title = "Выборочные архивы и назначение",
                text = "В KSS доступны выборочные категории архивации. Applications сохраняет пользовательские KRL-модули и относящиеся к ним системные файлы; Machine data — данные конкретного робота; Configuration/Drivers — I/O-драйверы; I/O Longtexts — текстовые имена сигналов; KUKA TechPack — конфигурацию установленных технологических пакетов; Log Data — журналы. Часть пунктов Configuration недоступна группе User и требует соответствующих прав. Выборочный архив не заменяет полный All перед серьёзным изменением системы.",
                diagram = "archive-types",
                legend = listOf(
                    LegendItem("Applications", "Программы", "SRC/DAT и прикладные данные пользователя"),
                    LegendItem("Machine data", "Данные робота", "Подбирать строго под тип и серийный номер манипулятора"),
                    LegendItem("Configuration / Drivers", "Драйверы", "Включая конфигурацию полевого ввода/вывода"),
                    LegendItem("I/O Longtexts", "Описания I/O", "Текстовые имена/описания сигналов"),
                    LegendItem("TechPack / Log data", "Технологии и журналы", "По необходимости и требованиям диагностики")
                ),
                checks = listOf("Выбранные категории соответствуют задаче", "Полный архив сохранён до выборочных изменений")
            ),
            Step(
                title = "Проверка архива и хранение",
                text = "После записи проверьте имя файла, дату, размер и отсутствие ошибки в журнале. Скопируйте архив с контроллера на отдельный защищённый носитель или сервер предприятия. Храните минимум одну предыдущую рабочую копию отдельно. Подпишите архив версией KSS, типом робота, серийным номером и причиной создания. Не изменяйте содержимое архива вручную.",
                msgType = "warning",
                msgText = "Архив, который не проверен и хранится только на том же диске контроллера, нельзя считать полноценной резервной копией.",
                checks = listOf("Архив скопирован вне контроллера", "Имя/дата/версия записаны", "Предыдущая копия сохранена")
            ),
            Step(
                title = "Восстановление — только совместимый архив",
                text = "Восстановление выполняйте только по сервисной процедуре для установленной версии KSS. Руководство KSS 5.5 отдельно предупреждает: архив KSS 5.5 следует восстанавливать в KSS 5.5; архив другой версии может привести к неработоспособности контроллера. Перед восстановлением подтвердите, что архив принадлежит именно этому роботу, и проверьте тип/серийный номер и machine data. Если происхождение архива или совместимость неизвестны — остановитесь и передайте задачу ответственному интегратору/KUKA.",
                msgType = "danger",
                msgText = "Не восстанавливайте архив от другого робота, другой версии KSS или другой конфигурации безопасности. Ошибка выбора может сделать контроллер неработоспособным и создать риск травмы или повреждения оборудования.",
                checks = listOf("Версия архива совпадает с версией KSS", "Архив принадлежит этому роботу", "Machine data подтверждены", "Есть согласованная процедура восстановления")
            )
        )
    ),
    Procedure(
        id = "kcp2-real-photos-guide",
        title = "Пошаговый фото-разбор экранов KCP2",
        subtitle = "12 реальных фото вашего пульта с пояснениями",
        icon = "📸",
        category = "interface",
        steps = listOf(
            Step(
                title = "Меню юстировки (пр. устан → 1 юстировка)",
                text = "Здесь выбирается метод юстировки: «0 часы» (ручная / с часовым индикатором) или «1 EMT» (электронный датчик). «2 деюстировать» — только для сброса уже сохранённых осей.",
                imageRes = R.drawable.kcp2_master_menu,
                caption = "Фото: меню «пр. устан → 1 юстировка»",
                checks = listOf("Понимаю, где «0 часы» и «2 деюстировать»")
            ),
            Step(
                title = "Меню сервиса (пр. устан → 4 сервис)",
                text = "В вашей версии KSS 5.5 здесь нет отдельного пункта «Режим пуска в эксплуатацию» — при зависании Justage нужен холодный старт.",
                imageRes = R.drawable.kcp2_service_menu,
                caption = "Фото: подменю «4 сервис» (DSE-RDW, нагрузка, AxisConf)",
                checks = listOf("Знаю, что режим пуска сбрасывается холодным стартом")
            ),
            Step(
                title = "Холодный старт (конфиг → 8 варианты вкл/выкл)",
                text = "Нажмите «0 Выполнить пуск в холодном состоянии» — программы и машинные данные НЕ удаляются.",
                imageRes = R.drawable.kcp2_cold_start,
                caption = "Фото: пункт «0 Выполнить пуск в холодном состоянии»",
                checks = listOf("Не нажимать без необходимости во время сварки")
            ),
            Step(
                title = "Подтверждение флага холодного старта",
                text = "После выбора пункта внизу появится строка «При следующей загрузке форсируется холодный старт.» — теперь выключите главный выключатель (OFF → 15–30 с → ON).",
                imageRes = R.drawable.kcp2_cold_start_flag,
                caption = "Фото: флаг форсированного холодного старта",
                checks = listOf("После появления флага выполнить OFF → ON шкафа")
            ),
            Step(
                title = "Окно деюстировки и выбор оси",
                text = "Выбор нужной оси в списке делается стрелками ↑ / ↓ справа внизу пульта под жёлтой клавишей ↵. Подтверждение сброса — кнопка «деюстир.» внизу.",
                imageRes = R.drawable.kcp2_unmaster_menu,
                caption = "Фото: окно «деюстировка», сообщение «Робот юстирован»",
                checks = listOf("Знаю кнопки ↑ / ↓ для выбора оси")
            ),
            Step(
                title = "Кнопки ручного перемещения (Jog)",
                text = "Оси двигаются белыми овальными кнопками − / + справа от экрана, ТОЛЬКО при удержании кнопки согласия на тыльной стороне KCP2 в среднем положении.",
                imageRes = R.drawable.kcp2_jog_buttons,
                caption = "Фото: правые кнопки − / + и скорость 30%",
                checks = listOf("Снижать скорость до 10–30% перед подходом к метке")
            ),
            Step(
                title = "Навигатор и выбор WELD.SRC",
                text = "Если открыта старая программа (например, SASHA2), сначала нажмите крайнюю левую кнопку «аннулир.», потом выберите нужный файл.",
                imageRes = R.drawable.kcp2_navigator_weld,
                caption = "Фото: Навигатор с файлами WELD, sasha2, regim",
                checks = listOf("Умею сбросить выбор старой программы через «аннулир.»")
            ),
            Step(
                title = "Пустая заготовка WELD.SRC и статус горелки",
                text = "Обратите внимание на иконку горелки слева: красный крестик означает, что сварка заблокирована. Внизу доступны кнопки «перемещ.», «логика», «Touch Up».",
                imageRes = R.drawable.kcp2_weld_empty,
                caption = "Фото: пустой WELD.SRC (горелка перечёркнута красным X)",
                checks = listOf("Проверяю иконку горелки перед сваркой")
            ),
            Step(
                title = "Меню «команды» и вставка OUT",
                text = "Если нажимать нижнюю кнопку «логика», подставляется последняя команда (например, WAIT). Для вставки OUT используйте верхнее меню «команды → 3 логика → OUT».",
                imageRes = R.drawable.kcp2_commands_menu,
                caption = "Фото: верхнее меню «команды» на KCP2",
                checks = listOf("Знаю, где искать OUT")
            ),
            Step(
                title = "Inline-форма PTP / LIN и команда OUT 25",
                text = "В форме OUT 25 ОБЯЗАТЕЛЬНО уберите CONT (оставьте поле пустым), иначе дуга включится раньше P2 или погаснет до P3.",
                imageRes = R.drawable.kcp2_out25_cont,
                caption = "Фото: форма OUT 25 State=TRUE CONT — CONT нужно убрать!",
                checks = listOf("CONT убран с OUT 25 TRUE и OUT 25 FALSE")
            ),
            Step(
                title = "Тест подачи проволоки OUT 27 (feed fwd)",
                text = "В режиме T1 выделите строку 27 и нажмите кнопку включения. Если появляется сообщение «переключатель согласия», слегка зажмите кнопку согласия сзади.",
                imageRes = R.drawable.kcp2_out27_on,
                caption = "Фото: включённый OUT 27 (feed fwd) красным",
                checks = listOf("После теста сразу выключить OUT 27 обратно")
            ),
            Step(
                title = "Вход в группу «Эксперт»",
                text = "Нажмите программную клавишу «эксперт» внизу слева (левее «Адми-тратор») и введите пароль по умолчанию kuka.",
                imageRes = R.drawable.kcp2_user_group,
                caption = "Фото: окно «Группа Пользователя»",
                checks = listOf("Могу переключиться в группу Эксперт для правки файлов")
            ),
            Step(
                title = "Подтверждение SAK и старт цикла",
                text = "При первом старте контроллер просит SAK перемещение: в T1 удерживайте кнопку согласия и зелёную кнопку + до остановки на HOME, затем ещё раз +.",
                imageRes = R.drawable.kcp2_sak_prompt,
                caption = "Фото: сообщение «Требуется SAK перемещение: нажать START-Plus.»",
                checks = listOf("Понимаю последовательность двойного старта")
            ),
            Step(
                title = "Потеря юстировки оси A6",
                text = "Если в окне сообщений висит «106 Произвести юстировку A6 !» и «Робот не юстирован» — программа не запустится, пока ось не будет заново отъюстирована.",
                imageRes = R.drawable.kcp2_weld_a6_error,
                caption = "Фото: сообщение 106 на экране KCP2",
                checks = listOf("Все 6 осей A1–A6 в статусе «Робот юстирован»")
            ),
            Step(
                title = "Поведение кнопки «логика» и форма PTP P1",
                text = "Кнопка «логика» внизу подставляет последнюю команду (WAIT Time= 1 sec). А при записи P1 снижайте скорость с 100% до 30–50%.",
                imageRes = R.drawable.kcp2_wait_default,
                caption = "Фото: нижняя кнопка «логика» подставила WAIT Time= 1 sec",
                checks = listOf("Нажимаю «прер. ком.», если подставился не тот блок")
            )
        )
    ),
    Procedure(
        id = "visual-welding-atlas",
        title = "Атлас сварки: фото, углы, дефекты и режимы",
        category = "welding",
        subtitle = "Наглядный разбор сварочной ячейки KUKA, угла горелки, оценки валиков шва, подачи проволоки, газа и типовых соединений.",
        icon = "📸",
        steps = listOf(
            Step(
                title = "Общий вид сварочной ячейки KR2210",
                text = "Перед запуском программы проверьте жёсткость фиксации детали в кондукторе, надёжность зажима массы на изделии и свободную зону хода всех 6 осей A1–A6 без натяжения шлангового пакета.",
                imageRes = R.drawable.photo_kuka_welding_cell,
                caption = "Фото: роботизированная сварка таврового узла на столе с оснасткой",
                checks = listOf(
                    "Деталь зажата без люфта, зажим массы закреплён на чистом металле",
                    "Кабель-пакет не задевает струбцины и элементы ограждения"
                )
            ),
            Step(
                title = "Положение горелки, дуга и сварочная ванна",
                text = "Держите горелку «углом вперёд» 10–15° к направлению движения и вылет проволоки (Stick-out) 10–14 мм. Для углового/таврового шва держите наклон 45° по биссектрисе угла и следите за равномерным плавлением обеих кромок.",
                imageRes = R.drawable.photo_mig_torch_closeup,
                caption = "Фото: крупный план медного сопла, дуги и чешуйчатого валика",
                checks = listOf(
                    "Вылет проволоки стабильно 10–14 мм",
                    "Горелка ведётся углом вперёд 10–15° без рывков"
                )
            ),
            Step(
                title = "Типы соединений и стартовые режимы SKS Q8p",
                text = "Для стали и проволоки 0.8 мм используйте стартовые ориентиры: стыковой — 5.5–6.5 м/мин (V=0.015–0.02 м/с), угловой — 6.0–7.5 м/мин (0.012–0.018 м/с), внахлёст/тонкий металл — 4.0–5.5 м/мин (0.02–0.025 м/с), кольцевой — строго двумя полукругами CIRC.",
                imageRes = R.drawable.diag_joint_types_krl,
                caption = "Схема: стыковой, угловой, внахлёст и кольцевой (2×CIRC) швы",
                checks = listOf(
                    "Кольцевой шов разбит на 2 дуги по 180° с перекрытием 3–5 мм",
                    "На тонком металле горелка смещена на 1–2 мм к нижней пластине"
                )
            ),
            Step(
                title = "Сравнение валиков: норма, брызги и поры (фото)",
                text = "Верхний валик — эталон: ровная чешуя, плавный переход в основной металл, минимум брызг. Средний — бугристый с избытком брызг (завышена подача или занижено напряжение). Нижний — тёмный с порами и подрезами (нехватка защитного газа, сквозняк или грязь).",
                imageRes = R.drawable.photo_weld_beads_compare,
                caption = "Фото: сравнение качественного (верх), неровного (центр) и пористого (низ) швов",
                checks = listOf(
                    "Край валика без подрезов, пор и крупных брызг"
                )
            ),
            Step(
                title = "Визуальная диагностика дефектов и правка Q8p",
                text = "Если валик бугристый — уменьшите WIREFEED на 1–2 м/мин или добавьте +1.0…+1.5 В. При непроваре снизьте V_WELD до 0.012–0.015 м/с. При порах проверьте газ через OUT 26 (12–16 л/мин). При прожоге тонкой стали снизьте ток/подачу и введите прихватки.",
                imageRes = R.drawable.diag_weld_defects_guide,
                caption = "Схема: поперечное сечение дефектов MIG/MAG и быстрые правки",
                checks = listOf(
                    "Изменения в P1/P2 делаются по одному параметру с тестовым прогоном"
                )
            ),
            Step(
                title = "Катушка проволоки, ролики и редуктор газа",
                text = "Проверяйте прижим 4-роликового подающего механизма (проволока не должна проскальзывать или плющиться), наличие медного слоя без ржавчины и стабильный расход газа по ротаметру: 12–16 л/мин для CO₂ или Corgon18 (проверка через OUT 26 «gas test»).",
                imageRes = R.drawable.photo_wire_feeder_gas,
                caption = "Фото: катушка омеднённой проволоки, 4-роликовый механизм и ротаметр газа",
                checks = listOf(
                    "Расход газа на выходе горелки 12–16 л/мин",
                    "Канал горелки и ролики соответствуют диаметру проволоки (0.8 / 1.2 мм)"
                )
            )
        )
    ),
    Procedure(
        id = "visual-cell-commissioning",
        title = "Схемы ячейки: подключение, I/O, режимы, TCP и сервис",
        category = "commissioning",
        subtitle = "Полный набор блок-схем и фото для наладки питания, INTERBUS/WAGO, карты сигналов Q8p, режимов KCP2, калибровки TCP и станции очистки.",
        icon = "🗺️",
        steps = listOf(
            Step(
                title = "Общая блок-схема подключения ячейки",
                text = "Сеть 3×400 В (допуск 360–456 В, 49–61 Гц) → стабилизатор 15–20 кВА (электронный/инверторный с допуском рекуперации) → шкаф KUKA KR C2 (KSS 5.5, батареи 2×12 В) → оптоволокно INTERBUS → WAGO 750-334 → источник SKS Q8p и станция очистки.",
                imageRes = R.drawable.diag_krc2_wiring_overview,
                caption = "Схема: полная цепочка питания, шины INTERBUS и управления сваркой",
                checks = listOf(
                    "Зафиксированы READY, BA, RC, RD, I/O RUN и I/O ERR; состояния сверены с топологией установленной шины и руководством WAGO",
                    "Сброс шины при сбое: конфиг → 1 → 1, затем 2"
                )
            ),
            Step(
                title = "Карта дискретных сигналов KRC2 ↔ SKS Q8p",
                text = "Вводы (от Q8p к роботу): IN 25 welding ready, IN 26 release, IN 27 allarm, IN 28 kontakt. Выводы (от робота к Q8p/станции): OUT 9 spray, OUT 10 clean torch, OUT 11/12 lock/unlock, OUT 13/14 clean up/down, OUT 17–21 teil, OUT 22–23 group, OUT 25 welding on, OUT 26 gas test, OUT 27/28 feed fwd/rev, OUT 29/30 p1/p2.",
                imageRes = R.drawable.diag_sks_io_map,
                caption = "Схема: карта всех рабочих входов и выходов KRCListMonitor",
                checks = listOf(
                    "Ручное переключение выходов выполняется только в T1 с кнопкой согласия"
                )
            ),
            Step(
                title = "Режимы KCP2, кнопка согласия и словарь ошибок",
                text = "Используйте T1 (≤ 250 мм/с) для наладки и ручных тестов OUT, T2 — для проверки скорости без дуги, AUT — для рабочего цикла. Кнопка согласия на тыльной стороне KCP2 имеет 3 положения: отпущена (стоп/1355), середина (работа), нажата до упора (аварийный стоп).",
                imageRes = R.drawable.diag_krc2_safety_modes,
                caption = "Схема: режимы T1/T2/AUT/AUT EXT, кнопка согласия и коды 1350/1355/220/TPA20/284/106",
                checks = listOf(
                    "При TPA20 зафиксировать полный текст сообщения, версию KSS, источник (Src.) и имя программы; не менять CUSTOM.DAT по общей подсказке"
                )
            ),
            Step(
                title = "Калибровка TCP горелки на калибровочной игле",
                text = "После любого удара, замены гусака или токосъёмного наконечника подведите кончик проволоки с постоянным вылетом (10–14 мм) к острию жёстко закреплённой иглы из 4 разных ориентаций (метод XYZ 4-Point). Ошибка смещения не должна превышать 0.5–1.0 мм.",
                imageRes = R.drawable.photo_tcp_spike_calib,
                caption = "Фото: точное касание кончика проволоки вершины калибровочной иглы (TCP)",
                checks = listOf(
                    "Вылет проволоки одинаков во всех 4 точках замера",
                    "Погрешность калибровки инструмента ≤ 1.0 мм"
                )
            ),
            Step(
                title = "Автоматическая станция очистки горелки",
                text = "Перед сваркой и каждые 10–15 минут работы отправляйте робота на станцию: подъём/опускание (OUT 13/14), обрезка оплавленного конца проволоки, фрезеровка нагара внутри сопла (OUT 10) и распыление антипригарного спрея (OUT 9).",
                imageRes = R.drawable.photo_torch_clean_station,
                caption = "Фото: станция очистки сопла (фреза, отрезчик проволоки и форсунка спрея)",
                checks = listOf(
                    "Фреза строго соосна с соплом горелки перед включением OUT 10",
                    "Спрей не заливает токосъёмник и газовый диффузор"
                )
            ),
            Step(
                title = "Геометрия сопла и регламент обслуживания",
                text = "Держите Stick-out в пределах 10–14 мм от торца газового сопла до детали. Меняйте токосъёмный наконечник при овальном износе отверстия. Не считайте OUT 25 или логику SPS.SUB гарантией прекращения дуги: проверяйте штатную реакцию ArcOff/источника на STOP, HOLD и E-STOP по документации и с интегратором.",
                imageRes = R.drawable.diag_torch_maintenance,
                caption = "Схема: разрез узла горелки, размер Stick-out и регламент ТО",
                checks = listOf(
                    "Перед сменой проверены газ (OUT 26), масса и чистота сопла",
                    "Дуга гарантированно гаснет при остановке программы"
                )
            )
        )
    ),
    Procedure(
        id = "arctech-setup-krc2",
        title = "ArcTech на KR C2: проверка, активация, сигналы и TPA20",
        category = "commissioning",
        subtitle = "Как проверить установленный пакет ArcTech на KUKA KR C2 (KSS 5.5), устранить ошибку TPA20 в \$CUSTOM.DAT и привязать сигналы SKS Q8p.",
        icon = "⚡",
        steps = listOf(
            Step(
                title = "Что такое ArcTech и как понять, что он стоит",
                text = "TPA20 и значение RED_T1_OV_CP сами по себе не доказывают наличие пакета ArcTech. Проверьте список установленных опций и пунктов меню по документации конкретной версии KSS и комплектации контроллера",
                imageRes = R.drawable.diag_arctech_tpa20_setup,
                caption = "Схема: проверка установленного пакета ArcTech и конфигурации",
                checks = listOf(
                    "В меню «технология» проверено наличие пункта ArcTech",
                    "В режиме правки видно команды ArcOn / ArcSwi / ArcOff"
                )
            ),
            Step(
                title = "TPA20: сбор диагностических данных и проверка конфигурации",
                text = "Не редактируйте \$CUSTOM.DAT и не меняйте \$RED_T1_OV_CP по универсальной инструкции из этой статьи. Сохраните полный текст TPA20, номер сообщения, источник (Src.), версию KSS, имя программы и параметры конфигурации. Сверьте их с руководством именно этой версии KSS и документацией установленной ячейки; изменение машинных параметров или холодный запуск допускаются только по утверждённой сервисной процедуре квалифицированным специалистом.",
                imageRes = R.drawable.kcp2_tpa20_error,
                caption = "Фото: сообщение TPA20 на экране KCP2",
                checks = listOf(
                    "Файл открывался именно кнопкой «Открыть»",
                    "Проверена причина TPA20 по полному тексту сообщения, версии KSS и документации конкретной ячейки"
                )
            ),
            Step(
                title = "Полный цикл сварки ArcTech против ручного OUT 25",
                text = "ArcTech выполняет последовательность, заданную установленной версией пакета и конфигурацией источника: стартовая последовательность, подтверждения готовности/поджига, сварочный участок и завершение. Предгаз, заварка кратера, burn-back и post-gas выполняются только если эти функции поддерживаются и настроены в данной версии ArcTech/SKS. Реакцию на STOP, HOLD, E-STOP и ошибки источника проверяйте по руководствам и утверждённому safety-проекту; сама команда ArcTech не заменяет защитные цепи. Номера IN/OUT не являются универсальными.",
                imageRes = R.drawable.diag_arctech_cycle,
                caption = "Схема: сравнение встроенного цикла ArcTech и ручного OUT 25",
                checks = listOf(
                    "Понимаю разницу между ArcOn/ArcOff и ручным OUT 25"
                )
            ),
            Step(
                title = "Привязка входов и выходов SKS Q8p",
                text = "В конфигурации ArcTech проверьте назначение каждого сигнала по электрической схеме именно этой ячейки и фактической карте WAGO 750-334. В проектных материалах приведены примеры IN/OUT для SKS Q8p, но адреса, полярность, назначение ready/release/alarm, program number и gas test зависят от проекта, версии источника и разводки INTERBUS. Сверьте текстовые имена и состояния в KRCListMonitor; не вводите номера из чужой таблицы как универсальные.",
                imageRes = R.drawable.diag_sks_io_map,
                caption = "Схема: карта дискретных сигналов KRC2 ↔ SKS Q8p",
                checks = listOf(
                    "Все входы IN 25–27 и выход OUT 25 совпадают с KRCListMonitor"
                )
            ),
            Step(
                title = "Параметры Inline-форм ArcOn / ArcSwi / ArcOff",
                text = "В штатных формах ARC ON / ARC SWITCH / ARC OFF выбирайте только поля, которые доступны в установленной версии пакета. Проверьте выбранный Tool/Base и набор данных источника. ARC SWITCH применяйте для предусмотренного конфигурацией промежуточного участка или смены данных. В ARC OFF задайте конечные параметры и функции кратера, burn-back или post-gas только в том случае, если они поддерживаются источником и действительно настроены; универсальных значений времени нет.",
                imageRes = R.drawable.diag_arctech_inline_forms,
                caption = "Схема: поля Inline-форм ArcOn, ArcSwi и ArcOff на KCP2",
                checks = listOf(
                    "Перед боевой сваркой выполнен сухой прогон в T1"
                )
            ),
            Step(
                title = "Сухой тест без дуги перед первой сваркой",
                text = "Выключите сварку на источнике SKS Q8p (или отключите силовую часть / газ), выберите скорость 10–30% в T1 и прогоните программу с ArcOn → LIN → ArcOff. Убедитесь, что траектория чистая и OUT 25 гаснет в точке ArcOff.",
                imageRes = R.drawable.photo_arctech_seam_weld,
                caption = "Фото: длинный прямой шов в кондукторе (цикл ArcOn → LIN → ArcOff)",
                checks = listOf(
                    "Робот проходит всю траекторию без задевания оснастки",
                    "После остановки программы OUT 25 сброшен в FALSE"
                )
            )
        )
    ),
    Procedure(
        id = "arctech-welding-programs",
        title = "ArcTech сварка: ArcOn/ArcSwi/ArcOff, колебания Weave и KRL",
        category = "welding",
        subtitle = "Подробное руководство по настройке колебаний горелки (Triangle, Trapezoid, Spiral, Sine), заварке кратера и готовые шаблоны KRL-программ.",
        icon = "〰️",
        steps = listOf(
            Step(
                title = "Типы колебаний ArcTech Weave и выбор под шов",
                text = "В ArcTech Analog Amplitude (A) задаёт отклонение от средней линии до одного пика, поэтому полная ширина колебания равна 2 × A. Weave Length (L) задаёт продольный шаг одного цикла. Выбирайте форму колебаний (например Triangle, Trapezoid, Spiral или Sine) и значения A/L по WPS, геометрии разделки и контрольному образцу; не используйте фиксированные миллиметры как универсальный режим.",
                imageRes = R.drawable.diag_arctech_weave_patterns,
                caption = "Схема: 4 основных шаблона колебаний ArcTech Weave",
                checks = listOf(
                    "Выбран подходящий тип колебаний под толщину металла и зазор"
                )
            ),
            Step(
                title = "Пример результата сварки с колебаниями (фото)",
                text = "При правильно настроенном шаблоне, амплитуде, длине цикла, угле и плоскости колебаний можно получить равномерный валик. Качество подтверждается только контрольным образцом по WPS: проверьте сплавление обеих кромок, подрезы, форму валика и отсутствие дефектов. В ArcTech Analog полная ширина колебания равна 2 × Amplitude.",
                imageRes = R.drawable.photo_arctech_weave_bead,
                caption = "Фото: широкий угловой шов с ритмичным рисунком колебаний Weave",
                checks = listOf(
                    "Обе кромки сплавлены равномерно, подрезы отсутствуют"
                )
            ),
            Step(
                title = "Шаблон KRL: прямой шов ArcOn → LIN → ArcOff",
                text = "Принципиальная последовательность (это карта действий, не буквальный синтаксис для вставки): PTP P_APPROACH → штатная Inline Form ARC ON с обучением P_START → при необходимости ARC SWITCH для промежуточного сегмента → штатная Inline Form ARC OFF с обучением P_END → P_RETRACT → P_HOME. Откройте Commands и вставьте формы, которые фактически доступны в вашей версии ArcTech; заполните поля в Inline Form и подтвердите Cmd OK. Не печатайте придуманный вариант ARC ON как обычную KRL-строку: контроллер должен сгенерировать команду и DAT-параметры своей версией пакета.",
                imageRes = R.drawable.photo_arctech_seam_weld,
                caption = "Фото: проход длинного прямого шва по программе ArcOn → LIN → ArcOff",
                checks = listOf(
                    "Подход к P2 и отвод к P6 выполняются на безопасной высоте"
                )
            ),
            Step(
                title = "Смена режима на ходу командой ArcSwi",
                text = "Если между участками действительно меняются разрешённые наборы данных сварки или тип движения, вставьте штатную ARC SWITCH в поддерживаемой форме и выберите заранее настроенный набор. Возможность переключить номер задания Q8p, скорость или параметры Weave без гашения дуги зависит от установленного пакета, обмена данными и конфигурации источника. Сверьте это с руководством и испытайте на образце; не считайте любую смену P1/P2 автоматически допустимой.",
                imageRes = R.drawable.diag_arctech_inline_forms,
                caption = "Схема: поля команды ArcSwi для смены режима без прерывания дуги",
                checks = listOf(
                    "Параметры до и после ArcSwi проверены на пробной пластине"
                )
            ),
            Step(
                title = "Заварка кратера и отжиг проволоки (ArcOff)",
                text = "ARC OFF может выполнять завершение кратера, burn-back и post-flow, если эти функции доступны и настроены в установленной версии ArcTech и сварочном источнике. Установите конечные параметры по утверждённой WPS и руководству SKS для вашей версии; универсальных Crater Time, снижения тока и PostFlow для всех швов нет. На пробном образце проверьте кратер и обрыв проволоки.",
                imageRes = R.drawable.diag_arctech_cycle,
                caption = "Схема: фаза завершения ArcOff (кратер, отжиг, постгаз)",
                checks = listOf(
                    "После завершения шва в конце нет кратера и проволока не влипла"
                )
            ),
            Step(
                title = "Если на вашем роботе удобнее ручной режим OUT 25",
                text = "Если часть старых программ написана через OUT 25 (как в WELD.SRC), ArcTech можно использовать параллельно для новых деталей. Главное — не смешивать внутри одного шва ручной OUT 25 и команды ArcOn/ArcOff.",
                imageRes = R.drawable.photo_weld_beads_compare,
                caption = "Фото: контрольное сравнение качества шва на тестовой пластине",
                checks = listOf(
                    "Внутри одной программы используется либо ArcTech, либо OUT 25"
                )
            )
        )
    ),
    Procedure(
        id = "aut-ext-no-pendant",
        title = "Управление без пульта: AUT EXT, заглушка X19 и VNC",
        category = "commissioning",
        subtitle = "Как запускать готовые программы сварки без пульта KCP2 в руках: режим AUT EXT через WAGO 750-334, разъём X19, монитор/мышь и доступ по сети.",
        icon = "🎛️",
        steps = listOf(
            Step(
                title = "Почему нельзя просто выдернуть пульт KCP2",
                text = "В разъём X19 на шкафу KR C2 заведены кнопка аварийного останова (E-Stop), ключ режимов (T1/T2/AUT/AUT EXT) и кнопка согласия. Если отключить пульт без специальной заглушки (dummy plug с внешним E-Stop), контроллер заблокирует включение приводов.",
                imageRes = R.drawable.diag_aut_ext_x19,
                caption = "Схема: варианты работы без пульта — AUT EXT, заглушка X19 и удалённый ПК",
                checks = listOf(
                    "Понимаю, что для ручного Jog в T1/T2 пульт KCP2 обязателен"
                )
            ),
            Step(
                title = "Запуск кнопкой «ПУСК» в режиме AUT EXT",
                text = "Для серийной сварки оставьте KCP2 подключённым на шкафу в режиме AUT EXT, а на свободные входы WAGO 750-334 заведите сигналы Auto External: \$MOVE_ENABLE (всегда 1), \$DRIVES_ON (импульс), \$CONF_MESS (сброс ошибок) и \$EXT_START (старт). Выбор программы делается через PGNO и файл CELL.SRC.",
                imageRes = R.drawable.diag_sks_io_map,
                caption = "Схема: текущая карта дискретных сигналов KRC2 ↔ WAGO 750-334",
                checks = listOf(
                    "Свободные входы WAGO проверены в KRCListMonitor"
                )
            ),
            Step(
                title = "Большой монитор, мышь и удалённый доступ (VNC)",
                text = "Внутри KR C2 работает промышленный ПК. Можно подключить внешний VGA-монитор, клавиатуру и мышь (либо настроить VNC/RDP по сети) для удобного редактирования WELD.SRC, \$CUSTOM.DAT и диагностики. Ручное движение осей при этом остаётся заблокированным из соображений безопасности.",
                imageRes = R.drawable.diag_krc2_safety_modes,
                caption = "Схема: режимы работы KCP2 и требования безопасности",
                checks = listOf(
                    "Все изменения в системных файлах делаются с резервной копией (см. «Архив KSS»)"
                )
            )
        )
    ),
    Procedure(
        id = "krl-frames-tcp-base",
        title = "Системы координат KR C2: World, Base и Tool (TCP)",
        category = "welding",
        subtitle = "Понятный урок по настройке TCP горелки (XYZ 4-Point) и базы стола (Base 3-Point), чтобы программы не «уезжали» при перестановке оснастки.",
        icon = "🧭",
        steps = listOf(
            Step(
                title = "Зачем нужны три системы координат",
                text = "World — неподвижная система основания робота. Tool[1] (TCP) — кончик сварочной проволоки (при вылете 10–14 мм). Base[1] — система координат кондуктора/стола. Если сдвинули стол, обновите только Base[1] — все точки швов сместятся вместе с деталью!",
                imageRes = R.drawable.diag_frames_tcp_base,
                caption = "Схема: World, Base[1] и Tool[1] (TCP)",
                checks = listOf(
                    "В программе указаны правильные Tool[1] и Base[0]/Base[1]"
                )
            ),
            Step(
                title = "Калибровка TCP методом XYZ 4-Point на игле",
                text = "Установите постоянный вылет проволоки 10–14 мм. Подведите кончик проволоки к острию закреплённой иглы из 4 сильно отличающихся ориентаций. Чем точнее совпадение, тем ниже погрешность (норма ≤ 1.0 мм).",
                imageRes = R.drawable.photo_tcp_spike_calib,
                caption = "Фото: точное касание кончика проволоки вершины калибровочной иглы",
                checks = listOf(
                    "Погрешность калибровки TCP не превышает 1.0 мм"
                )
            ),
            Step(
                title = "Проверка ориентации горелки на детали",
                text = "После калибровки выберите Tool[1] в системе координат инструмента и попробуйте вращать горелку вокруг осей A/B/C: кончик проволоки должен оставаться на одной точке, не «гуляя» по воздуху.",
                imageRes = R.drawable.photo_mig_torch_closeup,
                caption = "Фото: рабочий вылет и наклон горелки над сварочной ванной",
                checks = listOf(
                    "При вращении вокруг TCP кончик проволоки не смещается"
                )
            )
        )
    ),
    Procedure(
        id = "krc2-daily-troubleshooting",
        title = "Экспресс-чек-лист сменщика и поиск неисправностей KR C2",
        category = "diagnostics",
        subtitle = "Быстрый алгоритм действий, если робот не едет, не зажигает дугу, гонит брак по шву или потерял юстировку.",
        icon = "🧰",
        steps = listOf(
            Step(
                title = "Если робот не едет (1355 / 220 KS / 106 / TPA20)",
                text = "1355 — проверьте, что enabling-переключатель находится в штатном среднем положении, не фиксируйте его и не обходите safety-цепи. 220 — промежуточная цепь может оставаться заряженной около 2 минут; ожидание не заменяет изоляцию и проверку отсутствия напряжения. 106 — применяйте процедуру mastering для точной модели и измерительного инструмента. TPA20 — сохраните полный текст, Src. и версию KSS; не меняйте \$CUSTOM.DAT или \$RED_T1_OV_CP по общей подсказке",
                imageRes = R.drawable.diag_krc2_safety_modes,
                caption = "Схема: кнопка согласия и словарь частых сообщений KCP2",
                checks = listOf(
                    "Приводы включаются, статус S/I/R горит зелёным"
                )
            ),
            Step(
                title = "Если робот едет, но нет дуги или проволоки",
                text = "Откройте KRCListMonitor и запишите фактические состояния входов/выходов, подтверждённые электрической схемой конкретной ячейки. Номера IN/OUT, их назначение и диагностические последовательности зависят от проекта и конфигурации; не применяйте универсальный сброс драйвера или реконфигурацию без процедуры для установленной версии KSS/INTERBUS.",
                imageRes = R.drawable.diag_krc2_wiring_overview,
                caption = "Схема: цепочка управления KR C2 → INTERBUS → WAGO 750-334 → SKS Q8p",
                checks = listOf(
                    "IN 25 = TRUE, IN 27 = FALSE, OUT 26 даёт газ 12–16 л/мин"
                )
            ),
            Step(
                title = "Если шов с порами, брызгами или непроваром",
                text = "Сверьте валик по фото: поры — ищите сквозняк или нехватку газа (12–16 л/мин), брызги и бугры — снизьте WIREFEED на 1–2 м/мин или добавьте +1.0…+1.5 В, непровар — снизьте скорость V_WELD. И не забывайте раз в 10–15 мин запускать станцию очистки сопла.",
                imageRes = R.drawable.diag_weld_defects_guide,
                caption = "Схема: быстрая диагностика дефектов MIG/MAG и правки Q8p",
                checks = listOf(
                    "После правки выполнен контрольный шов на пробной пластине"
                )
            )
        )
    ),
    Procedure(
        id = "krc2-batteries-and-backup",
        title = "Буферные батареи 2×12 В (ошибка 284) и резервная копия",
        subtitle = "Безопасная замена аккумуляторов шкафа KR C2 без потери юстировки • Архивация KSS",
        icon = "🔋",
        category = "diagnostics",
        steps = listOf(
            Step(
                title = "Признаки разряда буферных батарей (ошибка 284)",
                text = "В нижней части шкафа KUKA KR C2 установлены два свинцовых аккумулятора 12 В (вместе 24 В). Они питают ПК контроллера во время корректного выключения, чтобы KSS сохранил актуальные данные юстировки осей A1–A6 и состояние файловой системы. При ошибке «284» или мгновенном выключении шкафа при сбросе автомата батареи нужно заменить.",
                imageRes = R.drawable.diag_krc2_safety_modes,
                caption = "Схема: словарь частых кодов KR C2 (включая 284, 106, 220 KS)",
                checks = listOf(
                    "Напряжение пары батарей измерено мультиметром под нагрузкой",
                    "Перед заменой проверен статус «Робот юстирован» по всем осям"
                )
            ),
            Step(
                title = "Сначала сделайте свежий архив KSS",
                text = "Перед любыми работами с питанием и батареями сохраните полный архив контроллера (см. инструкцию «Архив KSS»): в архиве останутся все программы WELD.SRC, \$CUSTOM.DAT, \$CONFIG.DAT, настройки WAGO и I/O.",
                imageRes = R.drawable.kcp2_boot_ok,
                caption = "Фото: нормальный рабочий экран KCP2 перед обслуживанием",
                checks = listOf(
                    "Архив KSS сохранён на внешний носитель / сетевую папку"
                )
            ),
            Step(
                title = "Безопасная замена батарей и контроль холодного старта",
                text = "Выполните корректное завершение работы KSS через меню «конфиг» (холодный старт / выключение), дождитесь полного погашения экрана и разряда промежуточной цепи, отключите главный рубильник. Меняйте обе батареи 12 В парой, соблюдая полярность (+ к +, − к −). После включения проверьте отсутствие ошибок 284 и 106.",
                imageRes = R.drawable.kcp2_cold_start,
                caption = "Фото: меню конфиг для корректного выключения / холодного старта",
                checks = listOf(
                    "Обе батареи заменены парой с проверкой полярности",
                    "После запуска нет ошибок 284 и 106"
                )
            )
        )
    ),
    Procedure(
        id = "q8p-wire-gas-change",
        title = "Замена проволоки 0.8/1.2 мм, роликов и газа CO₂/Corgon18",
        subtitle = "Перенастройка подающего механизма • Ротаметр газа • Проверка Q8p и KRCListMonitor",
        icon = "🧵",
        category = "welding",
        steps = listOf(
            Step(
                title = "Подбор роликов, канала и токосъёмного наконечника",
                text = "При переходе между проволокой 0.8 мм и 1.2 мм обязательно замените три вещи: приводные ролики (канавка под диаметр), направляющий канал в шланговом пакете и медный токосъёмный наконечник. Несовпадение диаметра даёт рывки дуги, проскальзывание и «птичье гнездо».",
                imageRes = R.drawable.photo_wire_feeder_gas,
                caption = "Фото: катушка омеднённой проволоки, 4-роликовый механизм и ротаметр газа",
                checks = listOf(
                    "Ролики, канал и наконечник соответствуют диаметру проволоки",
                    "Прижим выставлен без заминания и без проскальзывания"
                )
            ),
            Step(
                title = "Протяжка проволоки кнопкой OUT 27 (feed fwd)",
                text = "В режиме T1 откройте Монитор → Цифровой E/A → Выводы. Слегка зажмите кнопку согласия на тыльной стороне KCP2, выберите OUT 27 (feed fwd) и протяните проволоку до выхода из наконечника на 10–14 мм. После протяжки обязательно выключите OUT 27!",
                imageRes = R.drawable.kcp2_out27_on,
                caption = "Фото: включённый выход OUT 27 (feed fwd) для протяжки проволоки",
                checks = listOf(
                    "Проволока ровно выходит из сопла на 10–14 мм",
                    "После теста OUT 27 выключен (кружок белый)"
                )
            ),
            Step(
                title = "Проверка расхода газа (OUT 26) и переключение Q8p",
                text = "Включите OUT 26 (gas test) в режиме T1 и проверьте по ротаметру расход 12–16 л/мин (для CO₂ или Corgon18). Затем переключите материал/газ и диаметр проволоки на экране SKS Q8p и выполните контрольный валик длиной 50–80 мм на пробной пластине.",
                imageRes = R.drawable.photo_weld_beads_compare,
                caption = "Фото: контроль качества первого шва после смены проволоки или газа",
                checks = listOf(
                    "Расход газа 12–16 л/мин стабилен, нет пор в валике",
                    "На SKS Q8p выбраны верные газ (CO₂ / Corgon18) и диаметр (0.8 / 1.2 мм)"
                )
            )
        )
    ),

    Procedure(
        id = "welding-practical-masterclass",
        title = "Практический урок: программирование всех типов швов",
        subtitle = "KCP2 • обучение точек кнопками • ArcTech и обычная KRL • примеры программ и ожидаемый результат",
        icon = "🎓",
        category = "welding",
        steps = listOf(
            Step(
                title = "1. Выберите правильный вариант сварочной программы",
                text = """В WeldGuide Pro рассматриваются два способа управления сваркой на KUKA KR C2.

ВАРИАНТ A — ArcTech. В установленной версии пакета используйте штатные Inline Forms ARC ON, ARC SWITCH и ARC OFF. В ArcTech Analog ARC ON задаёт начало сварочного цикла, ARC SWITCH — переход между участками/наборами данных, ARC OFF — окончание шва. Точные поля зависят от версии пакета и интерфейса со сварочником.

ВАРИАНТ B — обычная KRL. Программа строится из PTP/LIN/CIRC, а включение и выключение источника выполняется назначенными в этой ячейке цифровыми сигналами. В проектной карте встречается OUT 25 как Welding On, но использовать его можно только после проверки электрической схемы и экрана E/A именно вашего шкафа.

Как определить вариант: проверьте список установленных опций и меню на KCP. Для ArcTech Analog в руководстве эксплуатации используется клавиша меню Technology → ArcTech Analog; там выбирают ARC ON, ARC SWITCH или ARC OFF и тип движения. Обычные PTP/LIN и логика OUT вставляются через Commands → Motion / Logic. Для ArcTech Digital или другой версии названия меню могут отличаться — используйте руководство именно установленного пакета. Если ArcTech не установлен, не вводите ARC ON вручную и не редактируйте системные файлы для появления команд — используйте подтверждённый KRL/I/O вариант.

Один сварочный участок выполняется либо ArcTech, либо обычной KRL-схемой. Не смешивайте в одном участке команды ARC ON/OFF и отдельный ручной OUT Welding On.""",
                imageRes = R.drawable.diag_arctech_cycle,
                caption = "Схема: две альтернативные архитектуры управления сварочным процессом",
                msgType = "warning",
                msgText = "Наличие ArcTech, Analog/Digital, MultiLayer и Mechanical Weaving — разные вопросы. Сначала проверьте установленные опции и документацию конкретной версии KSS/TechPack.",
                checks = listOf(
                    "Определён установленный вариант ArcTech или работа без него",
                    "Проверено назначение Welding On в реальной карте E/A",
                    "В одной программе не смешаны два способа включения дуги"
                )
            ),
            Step(
                title = "2. Подготовьте робот, горелку и деталь",
                text = """До обучения точек остановите производство штатным способом. Уберите людей из опасной зоны, убедитесь в исправности ограждения, E-STOP и enabling. Ручное перемещение выполняйте только в разрешённом режиме и по процедуре предприятия.

1. Закрепите пробную деталь и оснастку. Положение детали должно повторять будущее производственное базирование.
2. Проверьте горелку, сопло, контактный наконечник, вылет проволоки, шланговый пакет и заземление по карте обслуживания.
3. Проверьте Tool/TCP. Кончик проволоки должен соответствовать откалиброванному TCP. Если менялась горелка, сопло или геометрия, повторите утверждённую калибровку.
4. Проверьте Base. Выберите систему координат именно той оснастки, на которой закреплена деталь. Не обучайте часть точек в Base детали, а часть в World без обоснованного перехода.
5. Сверьте материал, толщину, подготовку кромок, зазор, положение сварки, проволоку, газ и полярность с чертежом и WPS.
6. До изменения программ сохраните архив контроллера и копию SRC/DAT.

В примерах могут встречаться Tool[1]:torch и Base[0]. Это имена из проектной карты, а не универсальные номера: используйте их только если на вашем контроллере под ними действительно настроены нужные инструмент и база.""",
                imageRes = R.drawable.weld_pendant_map,
                caption = "Пульт KCP2 и основные органы управления",
                msgType = "danger",
                msgText = "Не перемещайте робота и не обучайте точки, если люди находятся внутри ограждения. Не обходите E-STOP, блокировки дверей, enabling или другие safety-функции.",
                checks = listOf(
                    "Деталь и оснастка закреплены",
                    "TCP, Tool и Base проверены",
                    "Сохранён архив KSS и копия исходной программы",
                    "WPS и карта ячейки доступны оператору"
                )
            ),
            Step(
                title = "3. Создайте новую программу на KCP2",
                text = """Типовая последовательность для KSS 5.5:

1. На KCP откройте Navigator.
2. Выберите каталог R1 → Program (либо утверждённую папку предприятия).
3. Нажмите New. Если создаёте программу именно для ArcTech Analog и в списке есть ArcTech template, выберите его; для обычной KRL выберите стандартный шаблон. Введите имя, например DEMO_BUTT.SRC, и подтвердите.
4. Откройте созданную программу и поставьте курсор на строку после которой нужно добавить команду.
5. Для обычной KRL откройте Commands → Motion → PTP, подведите TCP к безопасной позиции подхода и заполните форму.
6. Для обычной KRL откройте Commands → Motion → LIN, подведите TCP к началу или концу прямой линии и заполните форму.
7. Для ArcTech Analog используйте клавишу меню Technology → ArcTech Analog, выберите нужную ARC-команду и тип движения; не ищите эти команды в обычном меню Commands.
8. После каждой формы нажмите Cmd OK и сохраните SRC/DAT.

Названия шаблонов и пункты меню могут отличаться в других редакциях ArcTech/Digital. Если шаблона ArcTech нет, не создавайте его вручную — проверьте установленную опцию и руководство. Не создавайте новую программу поверх производственного оригинала.""",
                imageRes = R.drawable.weld_debug_steps,
                caption = "Последовательность создания и редактирования программы",
                checks = listOf(
                    "Создана отдельная учебная SRC программа",
                    "Исходная производственная программа не перезаписана",
                    "Первая точка подхода сохранена как PTP"
                )
            ),
            Step(
                title = "4. Как физически обучить точку: кнопка Touch Up",
                text = """Для PTP или LIN используйте один и тот же принцип: сначала физически подведите TCP в нужную позицию, затем сохраните её в строке программы.

1. Выберите штатный режим ручного обучения, разрешённый на вашем посту. Удерживайте enabling в рабочем среднем положении.
2. Выберите систему координат и Tool, которыми будет выполняться программа.
3. Space Mouse / Jog переместите кончик проволоки к требуемому месту. Приближайтесь к детали медленно, следя за всеми осями и кабелем.
4. На экране откройте нужную строку движения или вставьте новую команду PTP/LIN через Commands → Motion.
5. Для уже существующей точки поставьте курсор на нужную строку, нажмите Change → Touch Up.
6. На запрос подтверждения выберите Yes и нажмите Cmd OK. Проверьте, что координаты и ориентация обновились.
7. Сохраните программу и повторно проверьте Tool/Base в строке.

Для CIRC нужно обучить две точки после начальной: подведите TCP к точке на дуге и выберите Teach Aux; затем подведите его к концу дуги и выберите Teach End. Началом CIRC является текущая конечная точка предыдущего движения. После двух точек подтвердите Cmd OK.

Имена кнопок Touch Up / Teach Aux / Teach End относятся к интерфейсу KSS; расположение softkey может отличаться. Не нажимайте Touch Up, если курсор стоит не на той строке.""",
                imageRes = R.drawable.weld_pendant_map,
                caption = "KCP2: физический подвод TCP и сохранение обученной позиции",
                legend = listOf(
                    LegendItem("PTP", "Подход", "Обучить безопасную точку перед началом шва"),
                    LegendItem("LIN", "Прямая", "Подвести TCP к линии шва и сохранить Touch Up"),
                    LegendItem("CIRC Aux", "Вспомогательная", "Первая точка на окружности/радиусе"),
                    LegendItem("CIRC End", "Конечная", "Конец дугового участка")
                ),
                checks = listOf(
                    "Курсор стоит на нужной строке перед Touch Up",
                    "Нажаты Yes и Cmd OK",
                    "Для CIRC обучены и Aux, и End",
                    "Точки сохранены после проверки Tool/Base"
                )
            ),
            Step(
                title = "5. Общая карта точек для любого шва",
                text = """Перед обучением конкретного типа шва разложите траекторию на понятные позиции.

P_HOME — проверенная домашняя/исходная позиция.
P_APPROACH — безопасный подвод перед началом шва.
P_START — начало сварочного участка.
P_AUX — вспомогательная точка CIRC, если на детали есть дуга.
P_MID — конец первого сегмента или точка перехода между участками.
P_END — конец сварочного участка.
P_RETRACT — безопасный отвод после выключения дуги.

Порядок обучения:
1. Подведите TCP в P_APPROACH и сохраните PTP.
2. Подведите проволоку в точку начала шва, выставьте рабочую ориентацию горелки и сохраните P_START.
3. Пройдите всю линию будущего шва без дуги. Сохраните каждую необходимую промежуточную точку и P_END.
4. Для окружности/радиуса обучите P_AUX и P_END каждого отдельного CIRC.
5. В конце обучите P_RETRACT по свободному от детали пути.

Расстояния подхода и отвода, углы наклона и ориентация выбираются по геометрии детали, WPS, длине горелки, оснастке и кинематике робота. Универсального отступа в миллиметрах для всех сварочных ячеек нет.""",
                imageRes = R.drawable.weld_line,
                caption = "Схема: подвод → начало → рабочая траектория → конец → отвод",
                legend = listOf(
                    LegendItem("P_APPROACH", "Подход", "PTP, до начала сварки"),
                    LegendItem("P_START", "Начало", "Точка первого сварочного участка"),
                    LegendItem("P_AUX", "Вспомогательная", "Точка на дуге для CIRC"),
                    LegendItem("P_END", "Конец", "Последняя точка сварочного участка"),
                    LegendItem("P_RETRACT", "Отвод", "Отход от детали после завершения дуги")
                ),
                checks = listOf(
                    "Вся траектория от подхода до отвода проверена без дуги",
                    "Нет касаний детали, зажимов и кабельного пакета"
                )
            ),
            Step(
                title = "6. Прямой стыковой шов — ARC TECH и обычная KRL",
                text = """Пример: две пластины соединены прямым стыком, один проход.

ARC TECH:
1. Обучите P_APPROACH командой PTP.
2. Откройте штатную Inline Form ARC ON. Выберите подготовленный набор сварочных данных, правильный Tool/Base и настройки источника по WPS. Подведите TCP к началу стыка и сохраните точку поджига Touch Up в форме.
3. Вставьте ARC OFF с типом прямолинейного участка LIN. Подведите TCP вдоль стыка к P_END, сохраните конечную точку и заполните end/crater data так, как настроено для этого источника.
4. После ARC OFF добавьте P_RETRACT и P_HOME. Для простого прямого шва ARC SWITCH не требуется.

ОБЫЧНАЯ KRL:
1. Обучите P_APPROACH как PTP и P_START как LIN.
2. Через штатную форму Logic вставьте проверенный выход Welding On. В проектной карте это может быть OUT 25, но только после проверки схемы и монитора E/A.
3. Вставьте согласованное ожидание разрешения/поджига источника, используя фактический вход и условие этой ячейки.
4. Обучите LIN P_END с рабочей скоростью из WPS. После конца выключите Welding On и дождитесь подтверждения завершения процесса.
5. Обучите P_RETRACT и P_HOME.

Ожидаемый результат: один ровный валик от P_START до P_END, поджиг в начале и штатное завершение в конце. Параметры сварки, кратера, газа и отжига должны соответствовать WPS и конфигурации Q8p.""",
                imageRes = R.drawable.weld_line,
                caption = "Прямой стыковой шов: обученные точки начала и конца",
                msgType = "warning",
                msgText = "Не переносите готовые амперы, напряжение, подачу, скорость или WAIT из чужой программы. Подбор выполняется по утверждённой WPS и контрольному образцу.",
                legend = listOf(
                    LegendItem("ArcTech", "ARC ON → LIN → ARC OFF", "Поджиг, прямой проход и завершение штатными формами"),
                    LegendItem("KRL", "LIN + Welding On/OFF", "Движения LIN и подтверждённые сигналы источника")
                ),
                checks = listOf(
                    "P_START и P_END лежат точно на линии стыка",
                    "Горелка сохраняет ориентацию по всей длине",
                    "Дуга завершается до отвода робота"
                )
            ),
            Step(
                title = "7. Угловой или тавровый шов — ARC TECH и обычная KRL",
                text = """Пример: две детали образуют угол, валик проходит вдоль корня соединения.

ARC TECH:
1. Создайте P_APPROACH перед началом угла.
2. В форме ARC ON подведите TCP к корню стыка. Настройте ориентацию горелки по WPS: проволока должна быть направлена в требуемую зону корня, а не просто стоять под условными 45°.
3. Сохраните точку ARC ON через Touch Up.
4. В ARC OFF выберите LIN, проведите TCP по корню до P_END и сохраните конец шва. После завершения добавьте отвод.
5. ARC SWITCH используйте только в том месте, где действительно меняется участок или согласованный набор данных.

ОБЫЧНАЯ KRL:
1. Обучите P_APPROACH как PTP.
2. Подведите TCP в корень угла и сохраните LIN P_START. Проверьте также ориентацию A/B/C.
3. Включите подтверждённый Welding On и дождитесь разрешения/поджига.
4. Обучите LIN P_END вдоль корня. Выключите сварку, дождитесь конца цикла источника и отведите горелку.

Ожидаемый результат: непрерывный валик вдоль корня углового соединения с равномерным сплавлением обеих полок. Положение горелки, катет, количество проходов и режим определяются WPS и пробной деталью.""",
                imageRes = R.drawable.weld_line,
                caption = "Угловое соединение: TCP должен следовать корню между двумя полками",
                checks = listOf(
                    "TCP направлен в корень соединения",
                    "Сохранена правильная ориентация Tool на P_START и P_END",
                    "После пробной сварки проверены катет и сплавление обеих полок"
                )
            ),
            Step(
                title = "8. Нахлёсточный шов — ARC TECH и обычная KRL",
                text = """Пример: верхняя пластина перекрывает нижнюю, валик идёт вдоль заданной кромки.

ARC TECH:
1. Закрепите пластины с перекрытием по чертежу.
2. Создайте P_APPROACH.
3. Откройте ARC ON, подведите TCP к началу линии нахлёста. Установите положение проволоки относительно кромок по WPS и сохраните точку.
4. В ARC OFF выберите LIN, обучите P_END вдоль кромки и заполните согласованные данные завершения.
5. Добавьте безопасный отвод, не задевая выступающую пластину и зажимы.

ОБЫЧНАЯ KRL:
1. Сохраните PTP P_APPROACH и LIN P_START.
2. Включите подтверждённый выход Welding On и выполните handshake по фактической карте E/A.
3. Обучите LIN P_END по линии нахлёста.
4. Выключите сварочный запрос, подтвердите остановку процесса и отведите горелку.

Ожидаемый результат: валик ровно проходит по назначенной кромке нахлёста, верхний лист не прожжён, обе кромки сплавлены согласно WPS. Не используйте универсальное боковое смещение проволоки для всех толщин.""",
                imageRes = R.drawable.weld_line,
                caption = "Нахлёсточное соединение: шов вдоль линии перекрытия",
                checks = listOf(
                    "P_START и P_END обучены вдоль нужной кромки",
                    "Горелка не касается выступающей пластины",
                    "На пробном образце нет прожога и несплавления"
                )
            ),
            Step(
                title = "9. Прихватки — ARC TECH и обычная KRL",
                text = """Пример: на детали нужно выполнить несколько отдельных коротких прихваток.

ARC TECH:
1. Для первой прихватки обучите P_APPROACH_1.
2. Вставьте ARC ON и Touch Up на P_TACK1_START.
3. В ARC OFF выберите допустимый короткий линейный/точечный участок до P_TACK1_END и завершите прихватку по технологическому набору.
4. После завершения отведите горелку. Для второй прихватки создайте отдельный подход, ARC ON и ARC OFF. Повторите для остальных мест.

ОБЫЧНАЯ KRL:
1. Создайте подход P_APPROACH_1 и точку начала P_TACK1_START.
2. Включите Welding On, дождитесь готовности/поджига и выполните короткий LIN или технологически утверждённую точечную последовательность.
3. Выключите сварку и дождитесь подтверждения.
4. Отведите горелку к следующей точке с выключенной дугой. Повторите отдельный цикл для TACK2, TACK3 и т.д.

Ожидаемый результат: каждая прихватка является отдельным циклом включения и выключения. Между прихватками дуга выключена, робот перемещается по заранее проверенному безопасному пути. Длительность импульса, длина и порядок прихваток задаются сборочным чертежом/WPS, а не универсальным WAIT.""",
                imageRes = R.drawable.weld_tack,
                caption = "Несколько отдельных прихваток на детали",
                checks = listOf(
                    "Для каждой прихватки предусмотрен собственный старт и конец",
                    "Между разнесёнными точками дуга выключена",
                    "Длина и расположение соответствуют документации сборки"
                )
            ),
            Step(
                title = "10. Прерывистый шов — ARC TECH и обычная KRL",
                text = """Пример: сварка выполняется отдельными отрезками с промежутками без шва.

ARC TECH:
1. Обучите P_APPROACH_1.
2. Создайте ARC ON на P_START_1 и ARC OFF на P_END_1.
3. После ARC OFF переместитесь с выключенной дугой к P_START_2.
4. Создайте новую пару ARC ON → ARC OFF для второго участка. Повторите для всех сегментов. Не оставляйте один непрерывный ARC ON на время перемещения через пропуски.

ОБЫЧНАЯ KRL:
1. Обучите начало/конец первого отрезка.
2. Включите Welding On, выполните LIN до конца первого отрезка, выключите сигнал и дождитесь завершения.
3. Переместитесь с выключенной дугой к началу следующего отрезка.
4. Повторите цикл для всех участков, после последнего сегмента отведите горелку.

Ожидаемый результат: цепочка отдельных валиков с длиной и шагом, заданными чертежом. Паузы и порядок укладки должны учитывать тепловложение и деформацию. Не делайте пропуски простым удержанием робота на месте с включённой дугой.""",
                imageRes = R.drawable.weld_stitch,
                caption = "Отдельные сварные участки и промежутки без дуги",
                checks = listOf(
                    "Каждый сварной отрезок имеет отдельные начало и конец",
                    "Между отрезками сварочный сигнал выключен",
                    "Длина и шаг сегментов соответствуют чертежу"
                )
            ),
            Step(
                title = "11. Круговой шов — ARC TECH и обычная KRL",
                text = """Пример: кольцевой шов вокруг трубы или цилиндрической детали.

ARC TECH:
1. Проверьте Base детали, доступ горелки и положение позиционера.
2. Создайте P_APPROACH и откройте ARC ON на P_START.
3. В следующей форме выберите CIRC, если установленная версия ArcTech разрешает такую траекторию. Подведите TCP к точке на окружности и сохраните Teach Aux, затем подведите к концу первой дуги и сохраните Teach End.
4. Для полного кольца постройте следующий дуговой сегмент со своими Aux/End. Используйте ARC SWITCH при переходе на следующий участок, если он предусмотрен этой конфигурацией. Последнюю дугу завершите ARC OFF.
5. Сохраните P_RETRACT.

ОБЫЧНАЯ KRL:
1. Обучите P_APPROACH и P_START.
2. Включите Welding On и подтвердите поджиг.
3. В первой CIRC обучите вспомогательную точку на дуге (Teach Aux), затем конец первой дуги (Teach End).
4. Для следующей CIRC снова обучите Aux и End. Полный круг разбивайте на однозначные дуги, например две полуокружности, только если такой путь подтверждён сухим прогоном.
5. После последней дуги выключите Welding On, дождитесь завершения и отведите горелку.

Ожидаемый результат: круговой валик без излома и ступеньки в месте соединения дуг. Проверьте замыкание начала/конца и ориентацию горелки по всей окружности. Не создавайте полный круг одной CIRC с совпадающими точками без проверки геометрии.""",
                imageRes = R.drawable.weld_circle,
                caption = "Круговая траектория с обучением вспомогательных точек CIRC",
                checks = listOf(
                    "Каждая CIRC имеет собственные Aux и End",
                    "Полный круг разделён на однозначные дуговые сегменты",
                    "Кабель и горелка не задевают трубу/позиционер"
                )
            ),
            Step(
                title = "12. Радиус или дуга на детали — ARC TECH и обычная KRL",
                text = """Пример: сначала прямой участок, затем закругление, затем снова прямая.

ARC TECH:
1. Обучите ARC ON на начале P_START.
2. Для прямого участка используйте линейную секцию до P_TANGENT.
3. Вставьте ARC SWITCH для нового сегмента и выберите CIRC, если так поддерживает установленный пакет.
4. Обучите P_AUX на середине радиуса и P_ARC_END в конце дуги.
5. Если за радиусом идёт ещё одна прямая, добавьте следующий ARC SWITCH; если это конец шва, завершите ARC OFF на P_END.

ОБЫЧНАЯ KRL:
1. PTP P_APPROACH, затем LIN P_START.
2. Включите Welding On и подтвердите поджиг.
3. Выполните LIN до точки касания P_TANGENT.
4. Обучите CIRC: Teach Aux на радиусе, затем Teach End.
5. Если шов продолжается, добавьте LIN P_END. После последнего участка выключите сварку и отведите горелку.

Ожидаемый результат: плавная траектория LIN → CIRC → LIN без скачка направления на стыках. Проверьте точки касания и ориентацию TCP. Аппроксимацию CONT задавайте только после проверки фактической линии шва.""",
                imageRes = R.drawable.weld_arc,
                caption = "Прямая, радиус и выходная прямая в одной траектории",
                checks = listOf(
                    "Для CIRC обучены Aux и End",
                    "Переход LIN/CIRC совпадает с геометрией детали",
                    "Шов заканчивается только после последнего рабочего сегмента"
                )
            ),
            Step(
                title = "13. Многопроходный шов — ARC TECH и обычная KRL",
                text = """Пример: соединение с разделкой, где нужны корневой, заполняющие и облицовочный проходы.

ARC TECH:
1. По WPS определите число проходов, последовательность и набор данных для каждого слоя.
2. Обучите отдельную траекторию ROOT: ARC ON на P_ROOT_START и ARC OFF на P_ROOT_END.
3. Отдельно создайте траекторию FILL1, затем FILL2 и CAP, если они требуются. Не используйте одну и ту же конечную точку для всех слоёв, если геометрия валика меняется.
4. ARC SWITCH используйте для смены участка/набора только там, где это разрешено конфигурацией.
5. Между слоями предусмотрите останов процесса, очистку и контроль межслойной температуры. Если есть ArcTech MultiLayer, сначала убедитесь, что опция действительно установлена и применяйте её отдельное руководство.

ОБЫЧНАЯ KRL:
1. Создайте отдельные подпрограммы или отдельные диапазоны точек ROOT, FILL1, FILL2, CAP.
2. Для каждого слоя сохраните собственные P_APPROACH, P_START, P_END и P_RETRACT.
3. Каждый проход выполняйте полным циклом: Welding On → LIN/CIRC → Welding Off → подтверждение завершения → отвод.
4. Следующий слой запускайте только после межпроходной очистки и проверки, предусмотренных WPS.

Ожидаемый результат: все слои заполняют разделку в утверждённой последовательности, корень и облицовка не подменяют друг друга, между слоями выполнена требуемая очистка. Не используйте универсальное смещение в миллиметрах или температуру вместо WPS.""",
                imageRes = R.drawable.weld_multipass,
                caption = "Пример расположения корневого, заполняющих и облицовочного проходов",
                msgType = "warning",
                msgText = "ArcTech MultiLayer — отдельная опция, а не автоматическая часть каждого ArcTech. Смещения, число проходов и межслойная температура задаются WPS.",
                checks = listOf(
                    "Каждый слой имеет отдельные обученные точки",
                    "Межпроходная очистка и температура контролируются по WPS",
                    "Весь маршрут проверен на зазор с уже нанесёнными слоями"
                )
            ),
            Step(
                title = "14. Маятниковая сварка Weave — ARC TECH и обычная KRL",
                text = """ARC TECH:
1. Сначала обучите прямую ось шва P_START → P_END.
2. Проверьте, что версия пакета поддерживает Mechanical Weaving. Для ArcTech Analog Tool должен быть откалиброван в 6D, а направление +X инструмента должно соответствовать направлению выхода проволоки.
3. В наборе сварки откройте раздел Mechanical Weaving и выберите реально доступный шаблон (например Triangle или Trapezoid).
4. Настройте Amplitude, Weave Length, plane/angle и задержки только по WPS и пробному образцу. В ArcTech Analog Amplitude — отклонение от средней линии до одного пика; полная ширина колебания равна 2 × Amplitude.
5. Сохраните ARC OFF в конце рабочего шва. Проверьте, что обе кромки сплавляются, а колебание не выходит за границы разделки.

ОБЫЧНАЯ KRL:
1. Если встроенного Weave нет, можно создать демонстрационную ломаную траекторию LIN: P_LEFT1 → P_RIGHT1 → P_LEFT2 → P_RIGHT2 и так далее вдоль шва.
2. Обучите каждую точку относительно одной и той же Base и одного Tool.
3. Включите сварку перед первым рабочим сегментом и выключите после последней точки.
4. Проверьте углы, остановки и аппроксимацию на сухом прогоне. Слишком сильная аппроксимация может срезать боковое движение.

Ожидаемый результат: повторяемые поперечные колебания по оси шва и одинаковое заполнение обеих сторон. Ручная ломаная KRL не эквивалентна специализированному Weave и должна отдельно проверяться на образце.""",
                imageRes = R.drawable.diag_arctech_weave_patterns,
                caption = "Шаблоны Triangle, Trapezoid и другие варианты Weave",
                msgType = "warning",
                msgText = "В ArcTech Analog Amplitude указывается от осевой линии до пика. Суммарная ширина хода составляет 2 × Amplitude. Не принимайте A за полную ширину.",
                checks = listOf(
                    "Проверено наличие Mechanical Weaving и калибровка Tool 6D",
                    "Плоскость колебаний направлена поперёк оси шва",
                    "На образце проверены оба края и отсутствие подрезов"
                )
            ),
            Step(
                title = "15. Что именно настраивается в ARC ON, ARC SWITCH и ARC OFF",
                text = """ТОЧНЫЙ ПУТЬ ДЛЯ ARC TECH ANALOG (сверьте подпись меню с версией пакета):
1. Поставьте курсор на строку, после которой должна появиться команда.
2. Нажмите клавишу меню Technology → выберите ArcTech Analog → выберите ARC ON → выберите тип движения PTP, LIN или CIRC. Откроется Inline Form.
3. Заполните только те поля, которые доступны в вашей форме: набор старта, режим, Tool/Base, параметры движения и другие поля конфигурации. Подведите TCP к точке поджига Space Mouse/Jog и нажмите Touch Up или Cmd OK, если форма сама принимает текущие координаты при подтверждении.
4. Для следующего прямого участка выберите Technology → ArcTech Analog → ARC SWITCH → LIN. Для дугового сегмента выберите ARC SWITCH → CIRC.
5. Для завершения последнего участка выберите Technology → ArcTech Analog → ARC OFF → LIN или CIRC. Подведите TCP к конечной точке и сохраните её через Touch Up/Cmd OK.
6. Если движение CIRC, подведите TCP сначала к вспомогательной точке и нажмите Teach Aux; подтвердите Touchup really? → Yes. Затем подведите TCP к концу сегмента и нажмите Teach End либо Cmd OK, как предусмотрено формой.
7. Просмотрите созданные SRC/DAT строки и сохраните программу.

ARC ON — старт и точка поджига. В ArcTech Analog точка поджига не аппроксимируется: робот должен остановиться точно в начале шва.
ARC SWITCH — промежуточные секции между ARC ON и ARC OFF; используйте LIN/CIRC по геометрии и назначению секции.
ARC OFF — последняя секция и конечная последовательность. В Analog-примере прямая линия может завершаться ARC OFF → LIN, а дуга — ARC OFF → CIRC.

Это меню подтверждено руководством эксплуатации ArcTech Analog; у другого выпуска Analog/Digital или после перенастройки HMI названия пунктов могут отличаться. Для конкретного контроллера сверяйтесь с его версией инструкции. Конечные crater/burn-back/post-gas функции работают только если поддерживаются и настроены в источнике и I/O.""",
                imageRes = R.drawable.diag_arctech_inline_forms,
                caption = "Формы ArcTech: старт, переключение и завершение",
                legend = listOf(
                    LegendItem("ARC ON", "Старт", "Начальная точка и стартовый набор данных"),
                    LegendItem("ARC SWITCH", "Переход", "Промежуточный участок/переключение данных"),
                    LegendItem("ARC OFF", "Завершение", "Конец шва и доступная конфигурация кратера/остановки")
                ),
                checks = listOf(
                    "Inline Forms соответствуют фактически установленной версии",
                    "Стартовые и конечные данные согласованы с SKS Q8p",
                    "Сгенерированные строки просмотрены и сохранены в SRC/DAT"
                )
            ),
            Step(
                title = "16. Настройка обычной KRL-сварки через E/A",
                text = """Обычная KRL-программа отвечает за движение, а сварочный источник — за параметры самого процесса. Для этого используют цифровой выход Welding On и подтверждающие входы, но их номера берутся только из электрической схемы данного поста.

Пример структуры программы для проекта, где OUT 25 подтверждён как Welding On:
PTP P_APPROACH
LIN P_START
OUT 25 'welding on' State= TRUE
[ожидание готовности/поджига по фактической карте E/A]
LIN P_END
OUT 25 'welding on' State= FALSE
[подтверждение завершения источника]
LIN P_RETRACT
PTP P_HOME

Как обучать: P_APPROACH — подвод, P_START — начало, P_END — конец. Между ними вставьте выход через Commands → Logic → OUT. Не набирайте номер выхода вручную, пока не сверили его текстовое имя и адрес в KRCListMonitor/электрической схеме.

OUT 25 сам по себе не выполняет полный цикл ArcTech. Он не гарантирует заварку кратера, burn-back, post-gas или безопасное погашение дуги при любой неисправности. Эти функции должны быть предусмотрены интерфейсом источника/PLC и проверены интегратором.""",
                imageRes = R.drawable.diag_krc2_weld_cycle,
                caption = "Стандартный программный цикл KRL: включение, движение, отключение",
                msgType = "warning",
                msgText = "OUT 25 — пример только для данной карты проекта. Это не универсальный выход и не safety-функция. Не используйте PRO_ACT или пользовательскую SPS.SUB как замену защитным цепям.",
                checks = listOf(
                    "Выход Welding On подтверждён схемой именно данной ячейки",
                    "Проверены фактические входы готовности и завершения",
                    "Процесс кратера/газа настроен на источнике или PLC отдельно"
                )
            ),
            Step(
                title = "17. Сухой прогон, первая проба и готовый результат",
                text = """Проверяйте каждую программу в такой последовательности.

1. Сохраните SRC/DAT и создайте свежий архив.
2. Отключите разрешение сварки штатным способом, предусмотренным изготовителем ячейки, чтобы физически исключить непреднамеренную дугу. Не полагайтесь только на низкий override или надпись на экране.
3. В разрешённом режиме обучения выполните холодный прогон с пониженной скоростью. Проверьте каждую точку, Tool/Base, ориентацию горелки, кабель, позиционер и зазоры.
4. Проверьте фактические состояния I/O по схеме и руководству источника. Не замыкайте контакты и не перемыкайте защитные входы для проверки.
5. Для ArcTech отдельно подтвердите последовательность ARC ON, готовность источника, сварочное состояние, ARC OFF и реакцию на штатные остановы по руководству установленной версии.
6. Для обычной KRL проверьте запрос Welding On/Off и все подтверждения/тайминги на стороне источника/PLC.
7. После одобрения холодного прогона ответственным наладчиком сделайте пробный валик на образце по WPS. Оцените размеры, сплавление, кратер, поры, подрезы и брызги установленным методом контроля.
8. Только после подтверждения образца переносите программу в производственный цикл по процедуре предприятия.

ГОТОВЫЙ РЕЗУЛЬТАТ УРОКА:
— для прямого, углового и нахлёсточного шва есть обученные P_APPROACH, P_START и P_END;
— для круга и радиуса дополнительно обучены CIRC Aux и End;
— прихватки и прерывистый шов разделены на отдельные сварочные сегменты;
— многопроходная программа имеет отдельные траектории для каждого слоя;
— Weave настроен штатной функцией или проверенной геометрией KRL;
— каждый участок имеет контролируемое завершение и безопасный отвод.""",
                imageRes = R.drawable.photo_arctech_seam_weld,
                caption = "Пример контрольного шва после проверки программы и технологии",
                msgType = "danger",
                msgText = "ArcTech Analog для KSS 5.3–5.6 предусматривает горячую сварку в режиме GO; T1/T2 предназначены для обучения и холодных проверок по процедуре ячейки. Не выполняйте горячую сварку в режиме обучения. Не считайте STOP/E-STOP, enabling, охранные блокировки и safety-цепи функциями ArcTech или OUT.",
                checks = listOf(
                    "Холодный прогон выполнен без столкновений",
                    "Карта E/A и реакция источника проверены",
                    "Пробный образец соответствует WPS",
                    "Итоговая SRC/DAT сохранена в архиве"
                )
            )
        )
    ),
)
