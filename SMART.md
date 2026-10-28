# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-28) — maximally smarter v1.16.0

### `SmartGuide.kt` — расширенная реализация
- **Новый `diagnose(symptoms)`** — эвристическая диагностика по симптомам/кодам (encoder, E-STOP, singularity, collision, drives, welding) с severity, checks и related procedures
- Расширенные **KSS-hints** (добавлены 15, 16, 260, collision, battery, drives, estop и др.)
- Улучшенный **калькулятор стартовых параметров** `recommendWeldParams`: диапазоны тока/напряжения, ориентировочный тепловой ввод с диапазоном по толщине, travel speed notes
- `nextBestAction` приоритезирует due reviews для низкого ease и давно не просматриваемых тем (SM-2 style)
- Полный SM-2 helper `updateSm2`
- Увеличенный пул квиз-вопросов (сварка, тепловой ввод, mastering, сингулярности, recovery, drives, route) с объяснениями
- `dailyTip(weakCategories)` — адаптивные советы по слабым категориям
- Ранжированный **поиск** по токенам + title/subtitle/steps
- Расширенные `related()` связи между процедурами
- `exportProgressSummary` + более информативный сертификат

### ProgressRepository + ViewModel
- Хранение ease factors и истории квизов (без изменений в этой итерации)

### HomeScreen
- Кнопка экспорта прогресса
- Отображение travel speed note и heat input в калькуляторе
- nextBestAction с учётом due reviews
- `dailyTip()` остаётся совместимым (default empty weak set)

### Дальнейшие автономные улучшения
- История ошибок в симуляторе и JS-bridge подсказки
- Дополнительные учебные процедуры (сварка, mastering, внешние оси)
- Более точная 3D-визуализация и кинематика
- Локальные паттерны ошибок по категориям
- Интеграция export в Settings + UI для diagnose()

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
