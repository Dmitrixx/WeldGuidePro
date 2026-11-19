# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.20 — MAXIMALLY INTELLIGENT+)
- **recommendParameters**: refined wire-diameter & process-specific current scaling, conductivity/position/joint adaptation, material-specific optimal HI, improved preheat from CE/thickness/risk + extra joint factor, multi-pass advice, refined t8/5 (EN 1011 / Rosenthal-style with preheat influence), deposition rate, suggested filler + wire, polarity/gas/stick-out.
- **optimizeRecommendation**: proper recalculation of HI, t8/5 and risk after reducing current ~10% and increasing speed ~10% (preserves usability while lowering heat input).
- Dynamic preheat by CE/thickness/risk. Pass count. Adaptive material/position/joint corrections.
- Materials expanded: S235–S690QL, Hardox, 4130/4140, P91, Q235, A36, S355J2, duplex/super duplex, Inconel, Hastelloy C276, 9% Ni, full Al series (4043/5356/5083/6061/5052/6063), Cu, Mg, Ti, cast iron, stainless grades.
- Processes: MIG, TIG, FCAW, MMA, SAW. Positions PA–PG.
- **diagnose**: expanded defects (porosity, cracks, undercut, lack of fusion, burn-through, incomplete penetration, distortion, crater cracks, spatter, overlap, root lack of fusion…) + KUKA codes 310/106/200/101 + general, with checklists.
- **SM-2** full simplified SuperMemo-2 spaced repetition (updateSm2), adaptive nextAction based on progress & weak categories, dailyTip (rotating expert advice including new materials), confidence scoring.
- Full integration with CalculatorScreen, HomeScreen, ProgressRepository.

## HomeScreen / CalculatorScreen
- Smart card with tip + nextAction, streak, progress, quiz score.
- Full calculator with optimize, history, diagnostics display including gas, polarity, stick-out, multi-pass advice, t8/5.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.20 (refined formulas & t8/5, more materials including Hastelloy/9Ni/A36, proper optimize recalculation, expanded diagnostics & full SM-2)
