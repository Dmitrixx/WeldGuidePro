# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.20+ — EXPANDED MATERIALS + REFINED MODELS + PREDICTED DEFECTS)
Реализован полный экспертный слой:
- **recommendParameters**: adaptive current/voltage by thickness, wire diameter, process efficiency, material conductivity, position & joint factors. Material-specific optimal HI, filler, polarity. Further refined t8/5 (Rosenthal / EN 1011-style with joint multiplier, preheat influence and thin-plate adjustment). Deposition rate, gas flow, stick-out, multi-pass advice, dynamic preheat from CE/thickness/risk/joint.
- **optimizeRecommendation**: снижает ток ~10 % и увеличивает скорость ~10 %, полностью пересчитывает HI, t8/5, подогрев и риск.
- **diagnose**: расширенные дефекты + коды KUKA + общий случай. Более детальные чек-листы и советы.
- **getSmartInsights**: адаптивная функция — приоритизированные мультифакторные советы на основе риска, CE, t8/5, положения, процесса, толщины и типа соединения.
- **predictPotentialDefects**: новая функция предсказания возможных дефектов по параметрам.
- **SM-2**: полная упрощённая SuperMemo-2 (updateSm2).
- Adaptive quizzes (generateQuizQuestions + adaptiveQuizCount), dailyTip, nextAction, related topics, certificate text.
- Materials: расширенный список (добавлены S275JR, S420MC, AISI 309/310, Tool Steel H13, Al 5052, Brass + предыдущие S235–S690QL, Hardox, 4130/4140, P91, Q235, A36, duplex/super duplex, Inconel, Hastelloy, 9% Ni, Al series, Cu, Ti, cast iron, stainless).
- Processes: MIG, TIG, FCAW, MMA, SAW. Positions PA–PG.
- Интеграция с CalculatorScreen (теперь показывает инсайты и предсказанные риски), HomeScreen, QuizScreen, ProcedureScreen, ProgressRepository, CalcHistoryRepository.

## HomeScreen / CalculatorScreen
- Smart card с tip + nextAction, streak, progress, quiz score.
- Полный калькулятор с optimize, history, diagnostics + адаптивные insights и predicted defects.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.20+ (expanded materials, refined thermal & risk models with joint factors, predicted defects, UI insights).
