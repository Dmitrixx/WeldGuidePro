# SMART Layer — WeldGuide Pro

Максимально умный экспертный модуль (AI-maintained, continuously improved).

## SmartGuide.kt (v2026.11.21 enhanced v3)
Реализован полный экспертный слой с расширениями:
- **recommendParameters**: ещё более точные формулы тока (с учётом диаметра проволоки), напряжения, HI, refined t8/5 (Rosenthal-inspired + process factors), deposition, gas, stick-out, multi-pass, dynamic preheat/interpass from CE/thickness/risk. Expanded materials (S355N, Al6082, 316L, S890QL, Al5754 и др.).
- **optimizeRecommendation**: снижает ток ~12 % и увеличивает скорость ~12 %, полностью пересчитывает HI, t8/5 и риск.
- **diagnose**: расширенные дефекты + коды KUKA/KSS (включая master/slave) + общий случай.
- **getSmartInsights**: приоритизированные мультифакторные советы.
- **predictPotentialDefects**: предсказание возможных дефектов.
- Adaptive quizzes с приоритетом слабых категорий, расширенный пул вопросов (KCP modes, CE, stick-out, KSS).
- CalculatorScreen: dropdowns для материала/процесса/позиции/соединения + wire dia.

## Важно
Все расчёты **ориентировочные / учебные**. Всегда проверяйте по официальному WPS, AWS D1.1, ISO 15614, EN 1011 и оценке рисков. Приложение не заменяет документацию KUKA и квалификацию сварщика.

AI продолжает улучшать экспертный слой без дополнительных запросов.
