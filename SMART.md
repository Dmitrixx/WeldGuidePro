# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-29) — maximally smarter v1.19.0

### `SmartGuide.kt` — полная реализация
- **Диагностика по симптомам** (`diagnose`) — porosity, undercut, fusion, encoder, E-STOP, singularity, collision, drives, wire feed и др. UI на HomeScreen.
- **Калькулятор стартовых параметров** `recommendWeldParams` с учётом позиции (flat/horiz/vert/over), материала и процесса + ориентировочный тепловой ввод.
- `nextBestAction` + SM-2-like spaced repetition, due reviews, weak categories.
- Ранжированный полнотекстовый `searchProcedures`.
- Адаптивный `dailyTip`.
- Генерация квиз-вопросов + `adaptiveQuizCount` + сертификат.
- `related()` связи и `exportProgressSummary`.
- `updateSm2` для ease factors.

### UI
- Версия v1.19.
- Калькулятор и диагностика на HomeScreen.

### Дальнейшие автономные улучшения
- История ошибок в симуляторе и JS-bridge подсказки.
- Дополнительные учебные процедуры (сварка, mastering, внешние оси).
- Более точная 3D-визуализация и кинематика.
- Локальные паттерны ошибок по категориям.
- Интеграция export в Settings + более умный recommendWeldParams (joint type, stick-out).

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
