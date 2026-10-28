# WeldGuide Pro — Smart layer (автономное улучшение)

## Что реализовано (AI continuous improvement 2026-10-28)

### `SmartGuide.kt` (обновлённый максимально умный слой)
- Учебный путь `learningPath` (26 процедур)
- **Приоритетный скоринг** для `adaptiveNext` и `learningPlan` (слабые категории + дни с последнего просмотра + позиция в пути)
- `learningPlan` — 3–4 шага с причинами на основе скоринга
- `reviewRecommendations` — spaced repetition с учётом дней с последнего просмотра (`lastReviewed`) + приоритет слабым
- Полнотекстовый `search` с релевантностью (title, subtitle, category, steps, checks)
- `related` граф связанных тем
- `smartInsight` + `estimatedDaysToComplete` + streak + квиз-процент + слабые категории + **mastery по категориям**
- `categoryMastery` — прогресс по каждой категории
- `adaptiveQuizCount` + `generateQuizQuestions` с реалистичными дистракторами, разными типами **включая true/false и связанные темы**, приоритетом слабым
- `generateCertificateText`
- **Расширенные `kssHints`** (Safety, TCP, Load, Overload, Collision, Axis, Jog, Teach, Program, I/O, Safety stop, Deadman, Enabling, ACK, Message, Calibration, Base, Tool, Weave, Arc, Multipass + предыдущие)
- `contextualAdvice` с учётом связанных тем + `hintFor`
- `overallProgress`

### Данные и прогресс
- `ProgressRepository`: `lastReviewed` (epoch day per procedure) + `recordReview` (вызывается при открытии и завершении)
- `ProgressViewModel`: экспортирует `lastReviewed` и `recordReview`

### UI
- HomeScreen: умный обзор с mastery, инсайт, оценка дней, прогресс-бар, план на скоринге, spaced повторения (с lastReviewed), квиз-кнопка с адаптивным числом вопросов, поиск через SmartGuide, **краткий обзор mastery по категориям**
- **ProcedureScreen: секция связанных тем** с навигацией через `onRelatedClick` (исправлено несоответствие с AppNavigation)

## Дальнейшие улучшения (продолжаю автономно)
- Интеграция контекстных подсказок из симулятора (JS bridge)
- История квизов в DataStore
- Более сложные типы вопросов (числовые, из текста шагов)
- Локальные паттерны ошибок пользователя
- Расширение контента процедур и подсказок KSS
- Улучшение 3D-визуализации и кинематики в симуляторе
- Дополнительные адаптивные подсказки на шагах процедур

**Не заменяет официальную документацию KUKA.**
