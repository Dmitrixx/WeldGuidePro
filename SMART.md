# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.17 enhanced)
- **recommendParameters**: ток, напряжение, WFS, скорость, HI (с k по EN 1011), газ, stick-out, полярность, riskScore, confidence, dynamic preheatNote + preheatTempC, optimal HI range, multi-pass advice + suggestedPasses, **оценка t8/5**, max interpass temp.
- Динамический подогрев по CE/толщине/HI. Рекомендации по количеству проходов. Адаптивные корректировки под материал/положение/соединение.
- Материалы: S235/S355/S460/S690QL, 304/316, duplex 2205, чугун, Ni-сплавы, Al (общий + 5083), Mg, **Titanium**.
- Процессы: MIG, TIG, FCAW, MMA. Положения PA–PG, стык/тавр/нахлёст.
- **diagnose**: пористость, подрез, брызги, непровар, шлак, деформация, arc blow, залипание, трещины, прожог + коды 310/106/314/101.
- **SM-2**: updateSm2, adaptiveQuizCount, **реальный generateQuizQuestions** из банка вопросов по процедурам, generateCertificateText с уровнем.
- **dailyTip** / **nextAction** — адаптивные подсказки (расширенный набор + учёт слабых категорий).
- Вспомогательные: wireFeedSpeed, depositionRate, estimateFillerConsumption (с плотностью), calculateOverallRisk (с Al/Ti/S690-факторами), estimateT85.

## CalculatorScreen
- Dropdowns: материал (включая новые), процесс, положение, тип соединения.
- Расчёт + сохранение в CalcHistoryRepository (DataStore) с t8/5 в note.
- Диагностика по тексту/коду.
- История последних расчётов.
- Отображает расширенные рекомендации: t8/5, max межслой, проходы, подогрев, риск.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов.
