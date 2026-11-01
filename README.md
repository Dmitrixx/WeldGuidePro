# WeldGuide Pro 1.50.0 — офлайн-тренажёр KCP2 / KSS 5.x

Учебное Android-приложение с интерактивным виртуальным пультом KCP2, визуализацией шестикоординатного манипулятора, учебными сценариями KRL, офлайн-справочником по KUKA и **максимально умным слоем рекомендаций** (автономно улучшается).

**Не официальный продукт KUKA.** Симулятор не подключается к реальному контроллеру и не управляет промышленным роботом. Он не заменяет руководство по установленной конфигурации, обучение оператора, оценку рисков или аппаратные цепи безопасности.

## Умные функции (v1.50.0)

- **Полноценный SmartGuide** (непрерывно улучшается автономно):
  - Калькулятор параметров с точными диапазонами тока/напряжения, эмпирическими формулами A/мм по материалу (steel / stainless / duplex / aluminum / HSLA / galvanized / cast / copper / titanium / nickel / magnesium / inconel / brass), thickness/position/joint/wire-corrections, HI с efficiency, multi-pass рекомендации, полярность, газ, WFS, predictIssues + optimizationTips + riskScore + preheatNote, confidence до 96%.
  - **Goal-based optimization**: min_HI, max_speed, min_spatter, root_pass.
  - Диагностика: коды 106/284/285/286/310 и др., TCP, black screen, дефекты сварки (пористость, холодные/горячие трещины, подрез, брызги, непровар, burn-through, arc blow, wire stick, wire feed, distortion, slag) + improved matching + related procedures.
  - Ранжированный поиск с синонимами и scoring, related-навигация, улучшенный SM-2+ nextBestAction (с учётом квиза и более длинной истории), адаптивный квиз до 20 вопросов, daily tip (расширенный), учебный сертификат с уровнем «Мастер».
- **Умный домашний экран**: next action, совет дня, поиск, встроенные калькулятор (с целью) и диагностика с risk score и preheat.
- Адаптивные рекомендации следующей процедуры на основе прогресса, слабых категорий, SM-2-like spaced repetition.
- Интерактивный квиз с оценкой и учебным сертификатом.

## Android APK

GitHub Actions собирает debug APK при изменениях в `main`.

1. Откройте [GitHub Actions](https://github.com/Dmitrixx/WeldGuidePro/actions).
2. Выберите последний успешный запуск **Build APK** на ветке `main`.
3. Скачайте артефакт `WeldGuidePro-debug-apk`.

Debug APK предназначен для тестирования, а не для production-релиза.

## Границы точности

Внешний вид пульта и KSS — учебная визуальная имитация. Параметры сварки — учебные ориентиры, не WPS.
