# SmartGuide — интеллектуальное ядро WeldGuide Pro

Постоянно улучшаемое AI-агентом.

## Реализовано (2026-11-09++)

- **Калькулятор параметров**: улучшенный расчёт тока (process-specific bases), напряжения, WFS, скорости, arc energy и heat input (с η). Более точный preheat на основе CE + толщины. Risk score учитывает позицию сварки. Оптимизация suggestOptimizations. Расширенные советы. Новые материалы: Chromoly 4130, 9% Ni, литой Al, hardfacing.
- **Диагностика**: расширенная база дефектов + коды KUKA (310, 100, 1, 10, 106, 320, 150, 200, 314 и др.) + LOF, шлак, деформация, underfill. Улучшенный поиск.
- **Advanced Analysis**: новая функция advancedAnalysis объединяет оптимизации, диагностику и критические предупреждения.
- **Spaced repetition (SM-2)**: улучшенный updateSm2 с более реалистичным расчётом ease factor и интервала в зависимости от quality.
- **Адаптивное обучение**: smartRecommendations, nextAction, dailyTip (значительно расширенный список советов), related topics.
- **Квизы**: адаптивные, приоритет слабых тем.
- Расширенные материалы: Inconel, Hastelloy, Monel, Al alloys, SS 304/316, Cu-Ni, super duplex, high CE steel, weathering steel, Chromoly и др.
- **UI**: полноценный HomeScreen с поиском, категориями, прогрессом и умными рекомендациями.

Все рекомендации учебные. Не заменяют WPS, квалификацию и реальное оборудование.
