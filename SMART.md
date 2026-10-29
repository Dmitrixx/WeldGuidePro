# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-29) — maximally smarter v1.21.0

### `SmartGuide.kt` — расширенные умные функции
- **Диагностика по симптомам** (`diagnose`) — добавлены burn-through / прожог, slag / шлак, incomplete penetration + предыдущие. Более полный чек-лист.
- **Калькулятор стартовых параметров** `recommendWeldParams` теперь учитывает:
  - Диаметр проволоки (wireDia) с корректировкой тока
  - Расход газа (gasFlowNote)
  - Тип соединения, stick-out, позицию, материал, процесс + тепловой ввод
- `nextBestAction` + SM-2-like spaced repetition, due reviews, weak categories.
- Ранжированный полнотекстовый `searchProcedures`.
- Адаптивный `dailyTip` (ещё более расширенные советы).
- Генерация квиз-вопросов + `adaptiveQuizCount` + сертификат.
- `related()` связи и `exportProgressSummary`.
- `updateSm2` для ease factors.

### UI
- Версия v1.21.
- Калькулятор с joint type, stick-out и **диаметром проволоки** на HomeScreen.
- Расширенная диагностика.
- Отображение расхода газа.

### Дальнейшие автономные улучшения
- История ошибок в симуляторе и JS-bridge подсказки.
- Дополнительные учебные процедуры (сварка, mastering, внешние оси).
- Более точная 3D-визуализация и кинематика.
- Локальные паттерны ошибок по категориям + персонализация рекомендаций.
- Интеграция export в Settings + ещё более умный recommendWeldParams (газ flow rate точный, polarity).
- Анализ истории квизов для targeted learning.
- Динамическая генерация вопросов из содержимого шагов процедур.

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
