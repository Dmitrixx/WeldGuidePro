# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.19 — MAXIMALLY INTELLIGENT)
- **recommendParameters**: wire-diameter dependent current scaling, refined base formulas by process, conductivity & position/joint adaptation, material-specific optimal HI, improved preheat from CE/thickness/risk, multi-pass advice, t8/5 (EN 1011-style), deposition rate, suggested filler + wire.
- **optimizeRecommendation**: real reduction of HI and riskScore while preserving usability.
- Dynamic preheat by CE/thickness/HI. Pass count. Adaptive material/position/joint corrections.
- Materials expanded: S235–S690QL, Hardox, 4130/4140, P91, Q235, duplex/super duplex, Inconel, full Al series (4043/5356/5083/6061), Cu, Mg, Ti, cast iron, stainless grades.
- Processes: MIG, TIG, FCAW, MMA, SAW. Positions PA–PG.
- **diagnose**: expanded defects (porosity, cracks, undercut, lack of fusion, burn-through, incomplete penetration, distortion, crater cracks, spatter…) + KUKA codes 310/106/200 with checklists.
- **SM-2** spaced repetition (updateSm2), adaptive nextAction based on progress & weak categories, dailyTip (rotating expert advice), confidence scoring.
- Full integration with CalculatorScreen, HomeScreen, ProgressRepository.

## HomeScreen / CalculatorScreen
- Smart card with tip + nextAction, streak, progress, quiz score.
- Full calculator with optimize, history, diagnostics display including gas, polarity, stick-out, multi-pass advice.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.19 (maximally intelligent formulas, expanded materials & diagnostics, full SM-2 + adaptive guidance)
