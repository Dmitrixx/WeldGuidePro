# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-29) — maximally smarter v1.20.0

### `SmartGuide.kt` — расширенные умные функции
- **Диагностика по симптомам** (`diagnose`) — добавлены spatter, crack, arc blow, wire stick и др. Более полный чек-лист.
- **Калькулятор стартовых параметров** `recommendWeldParams` теперь учитывает:
  - Тип соединения (butt / fillet / lap)
  - Stick-out (вылет, мм) с корректировками тока и заметками
  - Позицию, материал, процесс + тепловой ввод
- `nextBestAction` + SM-2-like spaced repetition, due reviews, weak categories.
- Ранжированный полнотекстовый `searchProcedures`.
- Адаптивный `dailyTip` (расширенные советы).
- Генерация квиз-вопросов + `adaptiveQuizCount` + сертификат.
- `related()` связи и `exportProgressSummary`.
- `updateSm2` для ease factors.

### UI
- Версия v1.20.
- Калькулятор с joint type и stick-out на HomeScreen.
- Расширенная диагностика.

### Дальнейшие автономные улучшения
- История ошибок в симуляторе и JS-bridge подсказки.
- Дополнительные учебные процедуры (сварка, mastering, внешние оси).
- Более точная 3D-визуализация и кинематика.
- Локальные паттерны ошибок по категориям + персонализация рекомендаций.
- Интеграция export в Settings + ещё более умный recommendWeldParams (wire diameter, gas flow).
- Анализ истории квизов для targeted learning.

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
