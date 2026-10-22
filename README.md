# WeldGuide Pro v1.2

Цеховое Android-приложение — интерактивный гид по пульту **KCP**, кабелям, X11, оптике, мастерингу и калибровке для роботов KUKA (**KSS 5.5**).

**Стек:** Kotlin • Jetpack Compose • Material 3 • DataStore • Navigation

## Реализовано

### Фаза 1
- [x] Живые настройки (DataStore): крупный текст, контраст, подписи, перчатки 56dp, подтверждение шагов
- [x] «Далее» блокируется до отметки чек-листа
- [x] Прогресс сохраняется (шаг, галочки, «пройдена»)
- [x] Прогресс на карточках + сброс
- [x] Прокрутка вверх при смене шага
- [x] Keep screen on
- [x] Вибрация
- [x] Дисклеймер первого запуска
- [x] Пакет `com.weldguide.pro`
- [x] strings.xml, proguard, portrait lock снят

### Фаза 2
- [x] Поиск по названию и тексту шагов
- [x] Чипы категорий
- [x] Predictive back
- [x] **Pinch-zoom + double-tap + fullscreen** для фото
- [x] **Hotspot-точки** на фото пульта (Обзор KCP, шаг 1)
- [x] **Master-detail** на планшете (≥600 dp)

## Сборка APK

1. Открой проект в Android Studio
2. Sync Gradle
3. **Build → Build APK(s)**

```bash
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Требования
- Android Studio Hedgehog+
- JDK 17
- minSdk 26

## Структура
```
app/src/main/java/com/weldguide/pro/
├── MainActivity.kt
├── data/
├── viewmodel/
└── ui/
```

## Юридическое
Не является продуктом KUKA. Учебное пособие по KSS 5.
Не управляет роботом и не заменяет E-STOP.

> Фото пульта (drawable/*.jpg) добавьте из архива WeldGuidePro_v1.2.zip в `app/src/main/res/drawable/` и иконки в `mipmap-*`.
