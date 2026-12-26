# Code Breaker

**Code Breaker** — Android-игра «Быки и коровы» с киберпанк-визуальным оформлением.

## MVP 1.0
- Режим «Код дня» с общей комбинацией на календарную дату устройства (локальные время и часовой пояс).
- Бесконечная тренировка.
- Четыре уникальные цифры 0–9; ведущий ноль разрешён.
- До 10 попыток; победа при 4 быках.
- Room, офлайн-игра, Yandex Mobile Ads Interstitial и AppMetrica.

## Текущий статус разработки

Этап 1 — Domain-движок — слит в `dev` через PR #4. Этап 2 — Room persistence — слит через PR #5 (merge commit `f0f64f0`); Room schema v1 хранится в `app/schemas`, post-merge CI run #38 завершился успешно. Этап 3 — основные игровые экраны — продолжается в PR #6 (`feature/gameplay-ui`): главный экран, DAILY/TRAINING, игровой ввод, история, результат и подробная статистика реализованы. С главного экрана доступен отдельный раздел «Правила игры» с объяснением быков и коров и наглядным примером 0834 / 8134. Для комбинаций добавлены доступные описания полного кода; CI run #61 на commit dc86040 успешно проверил правила и навигацию. Для экранных дикторов дочерние цифры объединены в одну полную последовательность через clearAndSetSemantics; CI run #67 на commit 659d731 подтвердил корректное чтение примера экранным диктором. Добавлена новая неоновая иконка приложения с цифровыми плитками, замком, adaptive и monochrome вариантами; CI run #64 на commit 0f1f23b завершился success, включая resource build и Compose UI tests. Исправлена совместимость вычисления локальной даты устройства с minSdk 26 во всех трёх DAILY use case; Robolectric-тесты API 26 и полный CI run #69 на commit a57cd85 завершились success (Unit, debug build, Compose UI tests, APK artifact). На экране результата есть временная диагностическая кнопка «История попыток», раскрывающая сохранённые комбинации и подсказки; её можно убрать после тестирования. Добавлены Sharesheet без секрета, автопрокрутка истории к последней попытке, игровой экран не блокирует ориентацию устройства: в портретной ориентации элементы расположены вертикально, а после поворота устройства в landscape интерфейс перестраивается в две колонки; в левой колонке расположены «На главную», режим/сессия, оставшиеся попытки, комбинация и история, в правой — цифровая клавиатура и проверка кода; в compact landscape прокручивается только левая колонка, обработка местной полуночи устройства и смены часового пояса во время активной DAILY-партии и показ ошибок повторного запуска тренировки. CI run #56 на commit `99af016` завершился `success`: Unit-тесты, debug APK, Compose UI tests на Android Emulator и upload APK/Room schema artifact прошли. CI run #84 на commit `49ae528` и run #86 на commit `203788b` завершились success: Unit/Robolectric, debug-сборка и Compose UI tests на Android Emulator API 35 прошли. Проверены локальные даты Мадрид/Токио, смена часового пояса, portrait/landscape/compact landscape; принудительное управление ориентацией удалено, поворотом управляет Android. Артефакт `codebreaker-debug-apk` ID `17910009175` доступен до 2027-01-02. PR #6 открыт; перед закрытием UI-этапа остаётся ручная проверка на физическом устройстве. Текущий статус — в [PROJECT_STATE.md](docs/PROJECT_STATE.md).

## Облачная сборка и проверки

GitHub Actions workflow: [`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml).

Автоматически запускается при push в `dev`/`master` и при открытии или обновлении PR с целевой веткой `dev`/`master`. Также доступен ручной запуск через GitHub Actions.

Workflow использует Temurin JDK 21, Android SDK Platform 37, запускает Unit-тесты и собирает debug APK, затем выполняет `:app:connectedDebugAndroidTest` на Android Emulator (API 35, Google APIs, KVM). HTML/XML отчёты instrumentation tests публикуются отдельным artifact даже при падении UI-тестов; debug APK и экспортированная Room schema публикуются при успешном workflow. Artifacts хранятся 7 дней. Release-пакет и публикация в магазин этим workflow не выполняются.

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
В репозитории один модуль `:app`, Kotlin DSL, Version Catalog. Текущие параметры: package/namespace/applicationId `com.jaroapps.codebreaker`, minSdk 26, compileSdk 37, targetSdk 37. Идентификатор выбран до первой публикации; после публикации менять applicationId нельзя.

## Принципы
- Single-module Kotlin + Jetpack Compose + Material 3.
- Clean Architecture внутри `:app`: presentation/domain/data + di; MVVM; UseCase между ViewModel и Repository.
- ViewModel не обращается к DAO напрямую.
- Сначала игровой движок и тесты, потом UI и реклама.
- Основная игра работает офлайн; сервера и авторизации в MVP нет.
- Не отправлять секретные коды и комбинации в аналитику.
