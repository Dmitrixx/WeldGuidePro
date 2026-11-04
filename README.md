# WeldGuide Pro 1.75.0 — офлайн-тренажёр KCP2 / KSS 5.x

Учебное Android-приложение с интерактивным виртуальным пультом KCP2, визуализацией шестикоординатного манипулятора, учебными сценариями KRL, офлайн-справочником по KUKA и **максимально умным слоем рекомендаций** (автономно улучшается).

**Не официальный продукт KUKA.** Симулятор не подключается к реальному контроллеру и не управляет промышленным роботом. Он не заменяет руководство по установленной конфигурации, обучение оператора, оценку рисков или аппаратные цепи безопасности.

## Умные функции (v1.75.0)

- **Полноценный SmartGuide** (непрерывно улучшается автономно):
  - Калькулятор параметров сварки (MIG/TIG/FCAW/SMAW/SAW/Plasma/Laser) с расширенной базой материалов (включая duplex, cast iron, nickel, aluminum_3003/5052/5083/7075, stainless_410/321/309, tool_steel_h13, invar_36, zirconium_702, magnesium, brass, galvanized, hs_steel, super_duplex_2507, hastelloy_c276, nickel_625, inconel_718, steel_s355 и многие другие).
  - **Полярность** (DCEP/DCEN/AC), **межпроходная температура**, **рекомендуемый присадочный материал/электрод**, deposition rate, **диаметр проволоки**.
  - Ток, напряжение, WFS, тепловложение с КПД (EN 1011-1), travel speed, deposition rate, stickout, risk score, tips, preheat, gas, multi-pass, **pulsed mode**, **low_distortion mode**.
  - Goal-based optimization (min HI, max speed, root pass, max penetration, low spatter, high quality, low distortion, pulsed).
  - **suggestProcess**: интеллектуальная рекомендация процесса на основе материала и толщины (улучшено для никелевых сплавов).
  - Расширенная диагностика дефектов (пористость, трещины, подрез, брызги, прожог, непровар, шлак, деформация, overlap, arc blow, underfill, reinforcement, cold lap, KUKA 310/106/314 и др.) с multi-keyword scoring.
  - Ранжированный поиск (fuzzy), related-навигация (расширено), SM-2 spaced repetition, адаптивный квиз, daily tip, учебный сертификат.
  - Умный nextAction с приоритетами.
- **Умный домашний экран**: next action (с приоритетом безопасности и сварных процедур), совет дня, умный поиск, встроенные калькулятор и диагностика с подсказками процесса.

## Android APK

GitHub Actions собирает debug APK при изменениях в `main`.

1. Откройте [GitHub Actions](https://github.com/Dmitrixx/WeldGuidePro/actions).
2. Выберите последний успешный запуск **Build APK** на ветке `main`.
3. Скачайте артефакт `WeldGuidePro-debug-apk`.

Debug APK предназначен для тестирования, а не для production-релиза.

## Границы точности

Внешний вид пульта и KSS — учебная визуальная имитация. Параметры сварки — учебные ориентиры, не WPS.
