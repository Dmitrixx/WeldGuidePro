# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.21+ — FULLY IMPLEMENTED MAXIMALLY INTELLIGENT)
Реализован полный экспертный слой:
- **recommendParameters**: adaptive current/voltage by thickness, wire diameter, process efficiency, material conductivity, position & joint factors. Material-specific optimal HI, filler, polarity. Refined t8/5 (improved Rosenthal / EN 1011-style with preheat influence and thin-plate adjustment). Deposition rate, gas flow, stick-out, multi-pass advice, dynamic preheat from CE/thickness/risk/joint.
- **optimizeRecommendation**: снижает ток ~10 % и увеличивает скорость ~10 %, полностью пересчитывает HI, t8/5, подогрев и риск.
- **diagnose**: расширенные дефекты (porosity, cracks, undercut, lack of fusion, burn-through, incomplete penetration, distortion, crater cracks, spatter, overlap, inclusions, wormholes, arc strikes…) + коды KUKA 310/106/200/101 + общий случай. Более детальные чек-листы и советы.
- **getSmartInsights**: новая адаптивная функция — приоритизированные мультифакторные советы на основе риска, CE, t8/5, положения, процесса и толщины.
- **SM-2**: полная упрощённая SuperMemo-2 (updateSm2).
- Adaptive quizzes (generateQuizQuestions + adaptiveQuizCount), dailyTip, nextAction, related topics, certificate text.
- Materials: расширенный список (S235–S690QL, Hardox, 4130/4140, P91, Q235, A36, S355J2, S460, duplex/super duplex, Inconel, Hastelloy C276, 9% Ni, Al series включая 1050/3003, Cu, Ti, cast iron, stainless включая 321/347).
- Processes: MIG, TIG, FCAW, MMA, SAW. Positions PA–PG.
- Интеграция с CalculatorScreen, HomeScreen, QuizScreen, ProcedureScreen, ProgressRepository, CalcHistoryRepository.

## HomeScreen / CalculatorScreen
- Smart card с tip + nextAction, streak, progress, quiz score.
- Полный калькулятор с optimize, history, diagnostics (gas, polarity, stick-out, multi-pass, t8/5, filler) + адаптивные insights.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.21+ (refined models, expanded diagnostics & materials, adaptive insights).
