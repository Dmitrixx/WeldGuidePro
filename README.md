# WeldGuide Pro 1.60.0 — офлайн-тренажёр KCP2 / KSS 5.x

Учебное Android-приложение с интерактивным виртуальным пультом KCP2, визуализацией шестикоординатного манипулятора, учебными сценариями KRL, офлайн-справочником по KUKA и **максимально умным слоем рекомендаций** (автономно улучшается).

**Не официальный продукт KUKA.** Симулятор не подключается к реальному контроллеру и не управляет промышленным роботом. Он не заменяет руководство по установленной конфигурации, обучение оператора, оценку рисков или аппаратные цепи безопасности.

## Умные функции (v1.60.0)

- **Полноценный SmartGuide** (непрерывно улучшается автономно):
  - Калькулятор параметров с улучшенными формулами voltage/WFS/HI (на основе скорости и эффективности), эмпирическими A/мм по материалу (steel / stainless / duplex / aluminum / HSLA / galvanized / cast / copper / titanium / nickel / magnesium / inconel / brass / monel / hastelloy / carbon / tool / zircon / tantalum / cobalt / bronze / invar / **maraging** / **superalloy** / **austenitic** / **ferritic** и др.), thickness/position/joint/wire-corrections, HI, multi-pass, polarity, газ, WFS, predictiveTips + optimizationTips + riskScore + preheatNote, confidence до 98%.
  - **Goal-based optimization** (полностью реализовано): min_HI, max_speed, min_spatter, root_pass, min_distortion, min_porosity, min_crack, **max_penetration**, **min_hydrogen**, **min_undercut**, **max_quality**, **pulse_optimized**, **min_burnthrough**, **max_efficiency**, **adaptive_risk**, **clean_weld**.
  - Диагностика: коды 106/284/285/286/310/314, TCP, black screen, collision, дефекты сварки (пористость, трещины, подрез, брызги, непровар / lack of fusion, burn-through, arc blow, wire stick, wire feed, distortion, slag, unstable arc, overlap, cold/hot crack) + related procedures.
  - Ранжированный поиск с синонимами, related-навигация, SM-2+ nextBestAction, адаптивный квиз, daily tip (расширенный), учебный сертификат.
- **Умный домашний экран**: next action, совет дня, поиск, встроенные калькулятор (с целью) и диагностика.

## Android APK

GitHub Actions собирает debug APK при изменениях в `main`.

1. Откройте [GitHub Actions](https://github.com/Dmitrixx/WeldGuidePro/actions).
2. Выберите последний успешный запуск **Build APK** на ветке `main`.
3. Скачайте артефакт `WeldGuidePro-debug-apk`.

Debug APK предназначен для тестирования, а не для production-релиза.

## Границы точности

Внешний вид пульта и KSS — учебная визуальная имитация. Параметры сварки — учебные ориентиры, не WPS.
