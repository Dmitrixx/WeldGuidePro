# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-29) — maximally smarter v1.18.0

### `SmartGuide.kt` — расширенная реализация
- **Диагностика по симптомам** (`diagnose`) — добавлены ветки для пористости, подреза, непровара, подачи проволоки и др. UI на HomeScreen.
- Расширенные **KSS-hints** (porosity, undercut, fusion, wire, gas...).
- **Калькулятор стартовых параметров** `recommendWeldParams` теперь учитывает позицию сварки (flat / horizontal / vertical / overhead) с корректировкой тока, скорости и теплового ввода.
- `nextBestAction` + SM-2, due reviews.
- Расширенный пул квиз-вопросов (добавлены вопросы по пористости, сингулярности, recovery, multipass...).
- `dailyTip(weakCategories)` — адаптивен к слабым категориям.
- Ранжированный поиск.
- Расширенные `related()` связи.
- `exportProgressSummary` + сертификат.

### UI (HomeScreen)
- Версия v1.18.
- Калькулятор: чипы позиции (Flat/Horiz/Vert/Over).
- Диагностика: обновлённый label с примерами дефектов.

### Дальнейшие автономные улучшения
- История ошибок в симуляторе и JS-bridge подсказки.
- Дополнительные учебные процедуры (сварка, mastering, внешние оси).
- Более точная 3D-визуализация и кинематика.
- Локальные паттерны ошибок по категориям.
- Интеграция export в Settings + более умный recommendWeldParams (joint type, stick-out).

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
