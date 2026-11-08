# SmartGuide — интеллектуальное ядро WeldGuide Pro

Постоянно улучшаемое AI-агентом.

## Реализовано (2026-11-09)

- **Калькулятор параметров**: ток, U, WFS, скорость, arc energy, heat input (с η), deposition, wire Ø, passes, risk score, CE, cooling, hardness, polarity, gas, filler, stickout, preheat/interpass, angles, time/cost estimate, tips. Учитывает материал (теплопроводность, CE, preheat sensitivity), joint, position, goal, process.
- **Диагностика**: дефекты (поры, подрез, непровар, прожог, трещины, arc blow, wire stick, кратер, брызги) + коды KUKA (310, 100, 1, 10). Вероятность, причины, исправления.
- **Spaced repetition (SM-2)**: updateSm2, dueReviews на основе ease factor и времени.
- **Адаптивное обучение**: smartRecommendations, nextAction (приоритетный путь), dailyTip, related topics.
- **Квизы**: банк вопросов, adaptive count, generateCertificateText.
- Расширенные материалы: Inconel, Hastelloy, Monel, Al alloys, SS 304/316, Cu-Ni, super duplex и др.

Все рекомендации учебные. Не заменяют WPS, квалификацию и реальное оборудование.
