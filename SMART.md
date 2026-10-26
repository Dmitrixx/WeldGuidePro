# WeldGuide Pro — Smart layer

## Что уже в main (улучшено AI)

### `SmartGuide.kt`
- **Учебный путь** (`learningPath`) — рекомендуемый порядок 26 процедур от safety-estop до examples
- **Полнотекстовый поиск** по title, subtitle и тексту шагов с весами релевантности
- **Связанные процедуры** (`related`) — граф переходов между темами (навигируемые)
- **nextRecommended** — следующая непройденная по пути
- **adaptiveNext** — адаптивная рекомендация: слабые категории квиза → порядок learningPath → слабый прогресс по разделам → путь
- **learningPlan** — персональный план на 3–5 шагов с причиной («слабая тема», «учебный путь»)
- **reviewRecommendations** — spaced review: пройденные процедуры из слабых категорий для повторения
- **inProgress** — продолжить с места остановки
- **categoryProgress** — прогресс по разделам
- **overallProgress** + **smartInsight** — персональный инсайт с подсказкой следующего шага
- **kssHints** — расширенные учебные подсказки KSS 5.5 (EMT, Drives, Safety, Mastering, TCP, Base, 1380/1376/1245, 250/314/310, 01413/01415, Battery, Encoder, X11, RDC, Unmastered, 01500, I/O, Weld, Brake, Motor, Collision, RDW, Softkey, T1/T2/AUT/EXT и др.)
- **searchHints** / **hintFor** — поиск и быстрая подсказка
- **generateQuizQuestions** — вопросы с реалистичными дистракторами, приоритет слабым категориям

### Progress
- `lastOpenedId`, `bookmarks`, `allSteps`
- `markOpened` / `toggleBookmark`
- **lastQuizScore / lastQuizTotal / weakCategories** — результаты квиза для адаптации

### UI
- HomeScreen: умный обзор с инсайтом и общим прогрессом, адаптивные рекомендации, план обучения, повторение слабых тем, продолжить, закладки, умный поиск, прогресс по категориям, квиз
- ProcedureScreen: закладка, связанные темы
- QuizScreen: интерактивный квиз, сохранение слабых категорий, показ слабых тем после завершения (исправлен import collectAsStateWithLifecycle)

## Дальше (планы AI)
- Ещё более точные коды ошибок KSS и контекстные подсказки из симулятора
- Интеграция с симулятором KCP (переход к урокам из процедур)
- История квизов и streak
- Экспорт прогресса / офлайн-сертификат
- Полный Procedures.kt в git (сейчас часть контента из zip при CI)

**Не заменяет официальную документацию KUKA.**
