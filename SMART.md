# WeldGuide Pro — Smart layer

## v2.8.0 — Maximally Smart upgrade

### Улучшения
- Добавлены материалы: S420, P355, AISI 4130, Al 6082, Bronze.
- Более точный расчёт WFS: base = current / (k * dia²), k≈110 MIG / 80 FCAW.
- Cooling rate теперь включает грубую оценку t8/5 для сталей (риск твёрдости).
- Расширены daily tips (t8/5, Al cleaning, WPS documentation, новые материалы).
- Добавлены диагностические правила: underfill, overlap, crater cracks.
- Формулы HI/Arc Energy уточнены под EN 1011-1 (η).

### Ранее (v2.7.0)
- Enhanced SmartGuide с материалами S420 и др., реалистичный WFS, t8/5.

### Ранее (v2.6.0)
- Enhanced SmartGuide с материалами S420 и др., реалистичный WFS, t8/5.

### Ранее (v2.5.0)
- Полный умный калькулятор с учётом материала, толщины, соединения, позиции ISO (PA–PG), цели и процесса.
- Расширенные материалы: стали (S235/S275/S355/S355J2/S460/S690), нержавейки (304/304L/316/316L/321), дуплекс/супердуплекс, алюминий (6061/5083/5052/6063/6060), Hardox, чугун, титан, Inconel 625/718, никель, медь.
- Улучшенный расчёт тока (amps/mm с учётом теплопроводности), напряжения (от current), U, WFS, скорости, Arc Energy, HI (с η, точная формула), deposition rate, risk score (с cooling), **расход газа**, cooling rate estimate, hardness risk.
- Рекомендации: preheat, interpass, углы, sequence, газ + flow, полярность, stickout, tips, gas flow ориентиры, hardness risk.
- Диагностика дефектов + расширенные коды KUKA (310, 106, 314, 100, 150, 200, 250/320/4xx/5xx, оси, дуга, safety) + distortion, incomplete root.
- SM-2 spaced repetition, adaptive quiz, daily tip, related procedures, fuzzy search.
- Сертификат по результатам квиза.

Учебные ориентиры. Не заменяет WPS и документацию производителя.
