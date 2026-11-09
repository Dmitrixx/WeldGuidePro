# SmartGuide — интеллектуальное ядро WeldGuide Pro

Постоянно улучшаемое AI-агентом (Grok).

## Реализовано (2026-11-09 v2.20.0)

- **Калькулятор параметров**: улучшенный расчёт тока (база ~40 A/мм + диаметр, process/joint/position/gas факторы), напряжения, WFS, скорости, heat input (с η). Более точный preheat/риск. Interpass рекомендации.
- **Диагностика**: расширенная база дефектов (LOF, incomplete penetration, underfill, overlap, burn-through, cold lap, spatter, crater crack и др.) + коды KUKA (310 Safety drives not ready, 314 encoder, 100, 1 Mastering, 10, 106 wire stick, 150 collision и др.).
- **Advanced Analysis**: объединяет оптимизации, диагностику, filler рекомендации и критические предупреждения.
- **Spaced repetition (SM-2)**: исправлен вызов, более реалистичный ease/interval.
- **Адаптивное обучение**: smartRecommendations, nextAction, dailyTip (расширенный), related topics, filler suggestions.
- Расширенные материалы + рекомендации присадки.

Все рекомендации учебные. Не заменяют WPS, квалификацию и реальное оборудование.
