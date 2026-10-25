# WeldGuide Pro — Smart layer

## Что уже в main

### `SmartGuide.kt`
- **Учебный путь** (`learningPath`) — рекомендуемый порядок 26 процедур от safety-estop до examples
- **Полнотекстовый поиск** по title, subtitle и тексту шагов с весами релевантности
- **Связанные процедуры** (`related`) — граф переходов между темами
- **nextRecommended** — следующая непройденная по пути
- **inProgress** — продолжить с места остановки
- **categoryProgress** — прогресс по разделам

### Progress
- `lastOpenedId`, `bookmarks`, `allSteps`
- `markOpened` / `toggleBookmark`

### CI
- Zip подмешивает только **недостающие** файлы (ресурсы, Procedures)
- Файлы из git **не перезаписываются**

## Дальше (в работе)
- HomeScreen / ProcedureScreen UI: рекомендации, закладки, related на последнем шаге
- Викторина после прохождения раздела
- Офлайн-подсказки по ошибкам KSS

**Не заменяет официальную документацию KUKA.**
