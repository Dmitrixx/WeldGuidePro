# WeldGuide Pro — Smart layer (автономное улучшение)

## Что реализовано (AI continuous improvement 2026-10-27)

### `SmartGuide.kt` (полностью реализованный максимально умный слой)
- Учебный путь `learningPath` (26 процедур)
- Адаптивный `adaptiveNext` — слабые категории в приоритете
- `learningPlan` — 3–4 шага с причинами
- `reviewRecommendations` — spaced repetition с учётом дней с последнего просмотра (`lastReviewed`) + приоритет слабым
- Полнотекстовый `search` с релевантностью (title, subtitle, category, steps, checks)
- `related` граф связанных тем
- `smartInsight` + `estimatedDaysToComplete` + streak + квиз-процент + слабые категории
- `adaptiveQuizCount` + `generateQuizQuestions` с реалистичными дистракторами и разными типами вопросов, приоритетом слабым
- `generateCertificateText`
- Расширенные `kssHints` + `contextualAdvice` + `hintFor`
- `overallProgress`

### Данные и прогресс
- `ProgressRepository`: `lastReviewed` (epoch day per procedure) + `recordReview` (вызывается при открытии и завершении)
- `ProgressViewModel`: экспортирует `lastReviewed` и `recordReview`

### UI
- HomeScreen: умный обзор с mastery, инсайт, оценка дней, прогресс-бар, план, spaced повторения (с lastReviewed), квиз-кнопка с адаптивным числом вопросов, поиск через SmartGuide

## Дальнейшие улучшения (продолжаю автономно)
- Интеграция контекстных подсказок из симулятора (JS bridge)
- История квизов в DataStore
- Более сложные типы вопросов (true/false, из текста шагов)
- Локальные паттерны ошибок пользователя
- Расширение контента процедур и подсказок KSS
- Улучшение 3D-визуализации и кинематики в симуляторе
- Показ связанных тем в ProcedureScreen

**Не заменяет официальную документацию KUKA.**
