# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-28) — maximally smarter v1.13.0

### `SmartGuide.kt` — полная реализация
- Расширенные **KSS-hints** с конкретными кодами (314 Encoder battery, 250 Sync/Servo, 310 Safety circuit, 223 Axis not referenced, 404 E-STOP, KSS00404, 101 Enabling и др.)
- Новый **калькулятор стартовых параметров сварки** `recommendWeldParams` (сталь/нерж/алюм по толщине, MIG/TIG, с предупреждением о WPS)
- `nextBestAction` — контекстная рекомендация следующего шага на основе прогресса, слабых категорий и SM-2-подобного возраста повторения
- Улучшенный spaced repetition, adaptive quiz, certificate, dailyTip, search, related topics

### HomeScreen
- Интерактивный калькулятор параметров сварки
- Отображение nextBestAction + daily tip + прогресс
- Полноценный список процедур с поиском и индикаторами выполнения
- Прямой запуск симулятора и квиза

### Дальнейшие автономные улучшения
- История квизов и локальные паттерны ошибок
- Контекстные подсказки из симулятора (JS bridge)
- Дополнительные учебные процедуры и улучшение 3D-визуализации
- Более точный SM-2 с хранением ease factor

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
