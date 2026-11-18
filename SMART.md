# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.18d — FURTHER ENHANCED)
- **recommendParameters**: wire-diameter dependent current scaling for MIG/FCAW, refined base formulas, conductivity adjustments, better position/joint adaptation, material-specific optimal HI range, gas mix recommendations in notes, dynamic riskScore & confidence, improved preheat, multi-pass, t8/5, deposition, suggestedFiller + suggestedWireDiameter.
- **optimizeRecommendation**: real HI recalculation, risk reduction.
- Dynamic preheat by CE/thickness/HI. Pass count advice. Adaptive material/position/joint corrections.
- Materials expanded: +S235JR, 4130, 4140, Al4043, Q235 + previous (S235–S690QL, Hardox, P91, duplex/super, Inconel, Al alloys, Cu, Mg, Ti, S355N, etc.).
- Processes: MIG, TIG, FCAW, MMA. Positions PA–PG.
- **diagnose**: further expanded — incomplete penetration, excessive penetration, distortion, crater cracks + previous (porosity, undercut, cracks, LOF, spatter, slag, burn-through, tungsten) + KUKA 310/106/200.
- **SM-2**, adaptive quizzes (expanded bank), dailyTip/nextAction improved, certificate.
- Helper functions refined.

## HomeScreen / CalculatorScreen
- Smart card with tip + nextAction, streak, progress, quiz score.
- Full calculator with optimize, history, diagnostics display including new fields and gas notes.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.18d (wire-dependent formulas, expanded diagnostics, materials & gas advice)
