# Code Breaker

**Code Breaker** — Android-игра «Быки и коровы» с киберпанк-визуальным оформлением.

## MVP 1.0
- Режим «Код дня» с общей комбинацией на дату по Москве.
- Бесконечная тренировка.
- Четыре уникальные цифры 0–9; ведущий ноль разрешён.
- До 10 попыток; победа при 4 быках.
- Room, офлайн-игра, Yandex Mobile Ads Interstitial и AppMetrica.

## Текущий статус разработки

Этап 1 — Domain-движок — слит в `dev` через PR #4. Этап 2 — Room persistence — слит через PR #5 (merge commit `f0f64f0`); Room schema v1 хранится в `app/schemas`, post-merge CI run #38 завершился успешно. Этап 3 — основные игровые экраны — начат: в PR #6 на `feature/gameplay-ui` добавлены главный экран, два режима, ввод, история, результат, ViewModel/StateFlow и отдельная подробная статистика с разбивкой по DAILY/TRAINING. CI run #43 успешно проверил исправления трёх P2 code-review замечаний на commit `5a97eab`. Экран подробной статистики и тест загрузки агрегатов добавлены; run #44 выявил пропущенные приватные composable `ModeCard` и `StatsPanel` в HomeScreen, их восстановление зафиксировано в commit `d24f2e1`. CI на актуальном head должен подтвердить исправление и статистический экран. PR #6 открыт в `dev`; статус и следующий шаг зафиксированы в [PROJECT_STATE.md](docs/PROJECT_STATE.md).

## Облачная сборка и проверки

GitHub Actions workflow: [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml).

Автоматически запускается при push в `dev`/`master` и при открытии или обновлении PR с целевой веткой `dev`/`master`. Также доступен ручной запуск через GitHub Actions.

Workflow использует Temurin JDK 21, Android SDK Platform 37, запускает Unit-тесты и собирает debug APK. Debug APK и экспортированная Room schema доступны в Artifacts соответствующего запуска GitHub Actions в течение 7 дней. Release-пакет и публикация в магазин этим workflow не выполняются.

## Git-стратегия
- `master` — стабильная ветка релизов.
- `dev` — интеграционная ветка разработки.
- `feature/*` и `fix/*` создаются от актуальной `dev` и вливаются в `dev` через PR.
- `release/*` создаётся от проверенной `dev` и направляется PR в `master`.
- Не коммитить напрямую в `master` или `dev`.

Схема: `master ← release/* ← dev ← feature/* / fix/*`.

## Документация — обязательна для каждого чата
Перед продолжением прочитать:
- [PROJECT_STATE.md](docs/PROJECT_STATE.md) — текущее состояние и следующий шаг.
- [DEVELOPMENT_WORKFLOW.md](docs/DEVELOPMENT_WORKFLOW.md) — правила ветвления, проверки и обновления документов.
- [TECHNICAL_SPEC.md](docs/TECHNICAL_SPEC.md) — требования продукта.
- [ARCHITECTURE.md](docs/ARCHITECTURE.md) — архитектура.
- [ROADMAP.md](docs/ROADMAP.md) — чек-листы этапов.

История чата не является источником истины. После каждой задачи обновлять PROJECT_STATE.md и ROADMAP.md в той же feature-ветке/PR. Не отмечать работу выполненной без проверок.

## Исходный Android Studio scaffold
В репозитории один модуль `:app`, Kotlin DSL, Version Catalog. Исходные параметры шаблона: package `com.example.codebreaker`, minSdk 26, compileSdk 37, targetSdk 37. Перед первой публикацией выбрать окончательный уникальный applicationId и проверить совместимость SDK. После публикации applicationId не менять.

## Принципы
- Single-module Kotlin + Jetpack Compose + Material 3.
- Clean Architecture внутри `:app`: presentation/domain/data + di; MVVM; UseCase между ViewModel и Repository.
- ViewModel не обращается к DAO напрямую.
- Сначала игровой движок и тесты, потом UI и реклама.
- Основная игра работает офлайн; сервера и авторизации в MVP нет.
- Не отправлять секретные коды и комбинации в аналитику.
