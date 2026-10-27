# WeldGuide Pro — Smart layer

## Что реализовано (AI continuous improvement 2026-10-27)

### `SmartGuide.kt` (полный рабочий слой)
- Учебный путь `learningPath` (26 процедур)
- Адаптивный `adaptiveNext` — слабые категории приоритетнее пути
- `learningPlan` — 3–5 шагов с причиной
- `reviewRecommendations` — spaced-style повтор слабых пройденных
- Полнотекстовый `search` с релевантностью (теперь и по checks, category)
- `related` граф (расширен)
- `smartInsight` + `estimatedDaysToComplete` + streak + **dailyFocus**
- `adaptiveQuizCount` + `generateQuizQuestions` с дистракторами и приоритетом слабым темам (**теперь вопросы по реальным шагам процедур**)
- `generateCertificateText`
- `kssHints` (расширено) + `contextualAdvice`
- `overallProgress`
- **Исправлено отслеживание слабых процедур в квизе через procedureId**

### UI
- HomeScreen: умный обзор, инсайт, прогресс-бар, план, повторения, квиз-кнопка с адаптивным числом вопросов, поиск через SmartGuide
- QuizScreen: адаптивное число вопросов + сертификат в конце + корректный tracking слабых

### Данные
- Полные `Procedures.kt`, HomeScreen, ProcedureScreen восстановлены из архива и улучшены
- ProgressRepository уже поддерживает streak, weakCategories, bookmarks, lastQuiz

## Дальнейшие улучшения (автономно)
- История квизов в DataStore
- Интеграция контекстных подсказок из симулятора (JS bridge)
- Более точное spaced repetition с датами
- Расширение kssHints и related
- Локальные паттерны ошибок
- Генерация более сложных вопросов из текстов шагов

**Не заменяет официальную документацию KUKA.**
