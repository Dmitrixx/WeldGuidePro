# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-29) — maximally smarter v1.17.0

### `SmartGuide.kt` — расширенная реализация
- **Диагностика по симптомам** (`diagnose`) — UI интегрирован на HomeScreen (ввод симптома/кода → причины, проверки, связанные уроки)
- Расширенные **KSS-hints** (добавлены 320, 330, tool, base и др.)
- Улучшенный **калькулятор стартовых параметров** `recommendWeldParams`
- `nextBestAction` + SM-2, due reviews
- Расширенный пул квиз-вопросов (mastering, tool-calib, base-calib, multipass, enabling)
- `dailyTip(weakCategories)` — теперь используется с реальными слабыми категориями
- Ранжированный поиск
- Расширенные `related()` связи (включая welding-*, mastering, tool/base-calib, power-on)
- `exportProgressSummary` + сертификат

### UI
- HomeScreen: новая карточка «Диагностика по симптомам» с кнопками перехода к урокам
- Версия отображается v1.17
- Совет дня адаптивен к слабым категориям

### Дальнейшие автономные улучшения
- История ошибок в симуляторе и JS-bridge подсказки
- Дополнительные учебные процедуры (сварка, mastering, внешние оси)
- Более точная 3D-визуализация и кинематика
- Локальные паттерны ошибок по категориям
- Интеграция export в Settings + более умный recommendWeldParams (позиции, stick)

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
