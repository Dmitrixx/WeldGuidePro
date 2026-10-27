# WeldGuide Pro — Smart layer

## Что реализовано (AI continuous improvement 2026-10-27)

### `SmartGuide.kt` (максимально умный слой)
- Учебный путь `learningPath` (26 процедур)
- Адаптивный `adaptiveNext` — слабые категории приоритетнее пути
- `learningPlan` — 3–5 шагов с причиной
- `reviewRecommendations` — **spaced repetition с учётом дней с последнего просмотра** + приоритет слабым
- Полнотекстовый `search` с релевантностью (по title, subtitle, category, steps, checks)
- `related` граф (значительно расширен)
- `smartInsight` + `estimatedDaysToComplete` + streak + **dailyFocus** + **categoryMastery**
- `adaptiveQuizCount` + `generateQuizQuestions` с дистракторами, приоритетом слабым темам и **вопросами по шагам + checks**
- `generateCertificateText`
- `kssHints` (существенно расширено) + `contextualAdvice`
- `overallProgress`
- `categoryMastery` — прогресс по категориям с пенальти для слабых

### Данные и прогресс
- `ProgressRepository`: добавлен `lastReviewed` (epoch day per procedure) + `recordReview`
- `ProgressViewModel`: экспортирует `lastReviewed` и `recordReview`
- Отслеживание слабых процедур в квизе через procedureId

### UI
- HomeScreen: умный обзор с mastery, инсайт, прогресс-бар, план, повторения (spaced), квиз-кнопка с адаптивным числом вопросов, поиск через SmartGuide
- QuizScreen: адаптивное число вопросов + сертификат в конце + корректный tracking слабых

## Дальнейшие улучшения (автономно продолжаю)
- Автоматический recordReview при открытии процедуры
- История квизов в DataStore (список результатов)
- Интеграция контекстных подсказок из симулятора (JS bridge)
- Более сложные типы вопросов (из текста шагов, true/false)
- Локальные паттерны ошибок пользователя
- Расширение контента процедур и подсказок

**Не заменяет официальную документацию KUKA.**
