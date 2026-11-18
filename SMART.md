# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.18b — UPGRADED)
- **recommendParameters**: улучшенные базовые формулы тока/напряжения/скорости, адаптация под положение и тип соединения, HI (к по EN 1011), газ, stick-out, полярность, riskScore, dynamic confidence, динамический preheatNote + preheatTempC, optimal HI range, multi-pass advice + suggestedPasses, улучшенная оценка t8/5, max interpass, **deposition rate кг/ч**, **suggestedFiller**.
- **optimizeRecommendation**: реальный перерасчёт HI после снижения тока / повышения скорости, снижение riskScore.
- Динамический подогрев по CE/толщине/HI. Рекомендации по количеству проходов. Адаптивные корректировки под материал/положение/соединение.
- **suggestedWireDiameter**: рекомендуемый диаметр проволоки/электрода по толщине и процессу.
- Материалы: S235/**S275**/S355/**S355J2**/S420/S460/S690QL, **Hardox 400/450 + 500**, **P91**, 304/**316 + 316L**, duplex 2205/**super duplex 2507**, чугун, Ni-сплавы/**Inconel 625**, Al (общий + 5083 + 6061 + **5754**), **медь**, Mg, Titanium. + typicalFiller для каждого.
- Процессы: MIG, TIG, FCAW, MMA. Положения PA–PG, стык/тавр/нахлёст.
- **diagnose**: пористость, подрез, брызги, непровар, шлак, деформация, arc blow, залипание, трещины (в т.ч. горячие), прожог, underfill, вольфрам, lack of penetration / LOF + коды 310/106 и др.
- **SM-2**: updateSm2, adaptiveQuizCount, **реальный generateQuizQuestions** из расширенного банка (9+ вопросов), generateCertificateText с уровнем.
- **dailyTip** / **nextAction** — адаптивные подсказки (расширенный набор + учёт слабых категорий, новые советы).
- Вспомогательные: wireFeedSpeed, depositionRate, estimateFillerConsumption, calculateOverallRisk (Al/Ti/S690/Hardox/P91/Cu/SuperDuplex), estimateT85 (улучшенная).

## HomeScreen (v2026.11.17c)
- Умная карточка: dailyTip + nextAction.
- **Streak** (серия дней активности 🔥).
- Компактный прогресс: completed / total процедур + LinearProgressIndicator.
- Последний результат квиза.
- Быстрый доступ к калькулятору и квизу.

## CalculatorScreen
- Dropdowns: материал (включая новые S275/S420 и др.), процесс, положение, тип соединения.
- Расчёт + **Оптимизировать** (ниже риск / HI).
- Сохранение в CalcHistoryRepository с t8/5 и меткой opt.
- Диагностика по тексту/коду.
- История последних расчётов.
- Отображает: t8/5, max межслой, проходы, подогрев, риск, **наплавка кг/ч**, флаг OPT, присадочный в notes.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов. Latest: v2026.11.18b (upgraded SmartGuide deployed)
