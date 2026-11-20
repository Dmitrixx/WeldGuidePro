# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.20+ enhanced)
Реализован полный экспертный слой с расширениями:
- **recommendParameters**: адаптивный ток/напряжение по толщине, диаметру проволоки, эффективности процесса, проводимости материала, позиции и типу соединения. Оптимальный HI, присадка, полярность. Уточнённый t8/5 (Rosenthal / EN 1011-style с множителями соединения и подогрева). Скорость наплавки, расход газа, вылет, многопроходные рекомендации, динамический подогрев от CE/толщины/риска.
- Новое: скорость подачи проволоки (approx), межпроходная температура, тип газа (Ar/CO2, Ar/He и т.д.).
- Расширенный список материалов (S500/S550, больше Al сплавов, Monel, Invar и др.).
- **optimizeRecommendation**: снижает ток ~10 % и увеличивает скорость ~10 %, полностью пересчитывает HI, t8/5 и риск.
- **diagnose**: расширенные дефекты + коды KUKA + общий случай (добавлены прожог, X11).
- **getSmartInsights**: приоритизированные мультифакторные советы на основе риска, CE, t8/5, положения, процесса, толщины и типа соединения.
- **predictPotentialDefects**: предсказание возможных дефектов по параметрам.
- **SM-2**: упрощённый SuperMemo-2 (updateSm2).
- Adaptive quizzes (generateQuizQuestions + adaptiveQuizCount), dailyTip, nextAction, related topics, certificate text.
- Materials: расширенный список (S235–S690QL, Hardox, 4130/4140, P91, Q235, A36, duplex/super duplex, Inconel, Hastelloy, 9% Ni, Al series, Cu, Ti, cast iron, stainless, tool steel и др.).
- Processes: MIG, TIG, FCAW, MMA, SAW. Positions PA–PG.
- Интеграция с CalculatorScreen (инсайты + predicted defects + optimize + history + diagnose + новые поля), HomeScreen, QuizScreen, ProcedureScreen, ProgressRepository, CalcHistoryRepository.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов.
