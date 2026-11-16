# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained).

## SmartGuide.kt
- **recommendParameters**: ток, напряжение, WFS, скорость, HI (с k по EN 1011), газ, stick-out, полярность, riskScore, confidence, preheatNote, optimal HI range, multi-pass advice.
- Материалы: S235/S355/S460, 304/316, duplex 2205, чугун, Ni-сплавы, Al, Mg.
- Процессы: MIG, TIG, FCAW, MMA. Положения PA–PG, стык/тавр/нахлёст.
- **diagnose**: пористость, подрез, брызги, непровар, шлак, деформация, arc blow, залипание + коды 310/106/314.
- **SM-2**: updateSm2, adaptiveQuizCount, generateQuizQuestions, generateCertificateText.
- **dailyTip** / **nextAction** — адаптивные подсказки на главном экране.
- Вспомогательные: wireFeedSpeed, depositionRate, estimateFillerConsumption, calculateOverallRisk.

## CalculatorScreen
- Dropdowns: материал, процесс, положение, тип соединения.
- Расчёт + сохранение в CalcHistoryRepository (DataStore).
- Диагностика по тексту/коду.
- История последних расчётов.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.
