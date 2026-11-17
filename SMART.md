# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11 enhanced)
- **recommendParameters**: ток, напряжение, WFS, скорость, HI (с k по EN 1011), газ, stick-out, полярность, riskScore, confidence, dynamic preheatNote + preheatTempC, optimal HI range, multi-pass advice + suggestedPasses.
- Динамический подогрев по CE/толщине/HI. Рекомендации по количеству проходов.
- Материалы: S235/S355/S460, 304/316, duplex 2205, чугун, Ni-сплавы, Al (с оптимизацией), Mg.
- Процессы: MIG, TIG, FCAW, MMA. Положения PA–PG, стык/тавр/нахлёст.
- **diagnose**: пористость, подрез, брызги, непровар, шлак, деформация, arc blow, залипание, трещины + коды 310/106/314.
- **SM-2**: updateSm2, adaptiveQuizCount, generateQuizQuestions, generateCertificateText.
- **dailyTip** / **nextAction** — адаптивные подсказки (расширенный набор).
- Вспомогательные: wireFeedSpeed, depositionRate, estimateFillerConsumption, calculateOverallRisk (с Al-фактором).

## CalculatorScreen
- Dropdowns: материал, процесс, положение, тип соединения.
- Расчёт + сохранение в CalcHistoryRepository (DataStore).
- Диагностика по тексту/коду.
- История последних расчётов.
- Отображает расширенные рекомендации (проходы, подогрев).

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов.
