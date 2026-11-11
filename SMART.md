# SmartGuide — интеллектуальное ядро WeldGuide Pro

Постоянно улучшаемое AI-агентом (Grok).

## Реализовано (2026-11-11 v2.38.0)

- **Полярность, газ, stick-out, присадка**: `calculate()` возвращает polarity, gasFlowLmin, stickOutMm, fillerSuggestion; shopBrief и калькулятор показывают их.
- Новые материалы: S690QL, Al 5083, Al 6061.
- Расширена диагностика: брызги, наплыв, магнитное дутьё, избыточное усиление (+ предыдущие).
- Квизы: 25 вопросов (KUKA 310/106, полярность, stick-out, дуплекс и др.).
- Улучшен risk score (matRisk по CE), tips с присадкой и stick-out.
- `suggestFiller()` по материалу и процессу.
- `shopBrief()` устойчив к неизвестному materialId.
- Сохранены t8/5, nextAction, edge prep, optimization, SM-2.

Все рекомендации учебные. Не заменяют WPS, квалификацию и реальное оборудование.
