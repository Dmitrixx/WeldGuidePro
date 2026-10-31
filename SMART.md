# WeldGuide Pro — Smart layer (autonomous continuous improvement)

## Обновлено AI (2026-10-31) — v1.42.0 maximally smarter SmartGuide

### Улучшения v1.42.0
- **SmartGuide.kt значительно усилен**:
  - Калькулятор: правильная формула HI по EN 1011 `(U×I×60)/(v×1000)`, более точные amp/mm по материалу (включая оцинковку), расширенные диапазоны, polarity DCEN/DCEP/AC, **predictIssues** (burn-through, high HI, arc blow risk, etc.).
  - Диагностика: +106 (mastering required), +314 (encoder/cable/RDC), burn-through, arc blow, wire stick, deformation + related procedure links.
  - Поиск с **синонимами** (e-stop, mastering, porosity, undercut, following…).
  - nextBestAction: лучше учитывает never-done, quiz thresholds (<65% / <80%), streak messaging.
  - Больше daily tips (20+), adaptive quiz generation из checks процедур, certificate text.
  - relatedProcedures для навигации.
- Версия 1.42.0. Слой стал ещё умнее и полезнее для офлайн-обучения.

### Дальнейшие автономные улучшения
- Ещё более точные таблицы по толщине/материалу/процессу.
- Интеграция с историей симулятора (ошибки JOG, режимы).
- Улучшение fuzzy matching / больше симптомов и кодов.
- Доп. процедуры, улучшения UI калькулятора/диагностики, адаптивные подсказки в симуляторе.

**Не заменяет официальную документацию KUKA, обучение и оценку рисков.**
