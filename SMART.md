# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.18 — FULL IMPLEMENTATION)
- **recommendParameters**: ток, напряжение, WFS, скорость, HI (k по EN 1011), газ, stick-out, полярность, riskScore, confidence, dynamic preheatNote + preheatTempC, optimal HI range, multi-pass advice + suggestedPasses, улучшенная оценка t8/5 (с учётом подогрева, теплопроводности и относительной толщины), max interpass, **deposition rate кг/ч**.
- **optimizeRecommendation**: авто-оптимизация — повышает скорость / слегка снижает ток, чтобы уложиться в целевой HI и снизить riskScore (учебный helper).
- Динамический подогрев по CE/толщине/HI. Рекомендации по количеству проходов. Адаптивные корректировки под материал/положение/соединение.
- **suggestedWireDiameter**: рекомендуемый диаметр проволоки/электрода по толщине и процессу.
- Материалы: S235/S355/**S355J2**/S460/S690QL, **Hardox 400/450 + 500**, **P91**, 304/**316 + 316L**, duplex 2205/**super duplex 2507**, чугун, Ni-сплавы/**Inconel 625**, Al (общий + 5083 + 6061 + **5754**), **медь**, Mg, Titanium.
- Процессы: MIG, TIG, FCAW, MMA. Положения PA–PG, стык/тавр/нахлёст.
- **diagnose**: пористость, подрез, брызги, непровар, шлак, деформация, arc blow, залипание, трещины (в т.ч. горячие), прожог, underfill, вольфрам, lack of penetration + коды 310/106/314/101.
- **SM-2**: updateSm2, adaptiveQuizCount, **реальный generateQuizQuestions** из расширенного банка, generateCertificateText с уровнем.
- **dailyTip** / **nextAction** — адаптивные подсказки (расширенный набор + учёт слабых категорий, новые советы по Super Duplex, Inconel, Hardox 500).
- Вспомогательные: wireFeedSpeed, depositionRate, estimateFillerConsumption, calculateOverallRisk (Al/Ti/S690/Hardox/P91/Cu), estimateT85 (улучшенная).

## HomeScreen (v2026.11.17c)
- Умная карточка: dailyTip + nextAction.
- **Streak** (серия дней активности 🔥).
- Компактный прогресс: completed / total процедур + LinearProgressIndicator.
- Последний результат квиза.
- Быстрый доступ к калькулятору и квизу.

## CalculatorScreen
- Dropdowns: материал (включая Hardox, P91, Cu, Al6061 + новые), процесс, положение, тип соединения.
- Расчёт + **Оптимизировать** (ниже риск / HI).
- Сохранение в CalcHistoryRepository с t8/5 и меткой opt.
- Диагностика по тексту/коду.
- История последних расчётов.
- Отображает: t8/5, max межслой, проходы, подогрев, риск, **наплавка кг/ч**, флаг OPT.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.18 (full code deployed)
