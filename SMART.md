# SmartGuide — интеллектуальное ядро WeldGuide Pro

Постоянно улучшаемое AI-агентом.

## Реализовано (2026-11-09+)

- **Калькулятор параметров**: улучшенный расчёт тока, напряжения, WFS, скорости, arc energy и heat input (корректная формула с η, единицы мм/мин). Учёт материала (теплопроводность, CE, preheat sensitivity), joint, position, goal, process. Более точный выбор диаметра проволоки, количества проходов, risk score, preheat/interpass, скорости наплавки.
- **Диагностика**: расширенная база дефектов (поры, подрез, непровар, прожог, трещины, arc blow, wire stick, кратер, брызги, шлак, underfill, overlap) + коды KUKA (310, 100, 1, 10, 106, 320). Лучший поиск по симптомам.
- **Spaced repetition (SM-2)**: улучшенный updateSm2 с более точным расчётом ease factor и интервала.
- **Адаптивное обучение**: smartRecommendations, nextAction, dailyTip (расширенный список), related topics.
- **Квизы**: расширенный банк вопросов, adaptive count, приоритет слабых тем, generateCertificateText.
- Расширенные материалы: Inconel, Hastelloy, Monel, Al alloys, SS 304/316, Cu-Ni, super duplex и др.

Все рекомендации учебные. Не заменяют WPS, квалификацию и реальное оборудование.
