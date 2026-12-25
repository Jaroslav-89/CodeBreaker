# Текущее состояние проекта Code Breaker

> **Этот файл — основная точка передачи контекста между чатами.** В новом чате сначала сверить его с GitHub, затем читать связанные документы. Не полагаться на историю предыдущего чата, если она недоступна.

**Последнее обновление:** 2026-12-26  
**Состояние:** стартовая документация и GitHub Actions CI приняты в `dev`; CI успешно проверил Unit-тесты и debug-сборку, debug APK опубликован как artifact. Повторный запуск на `dev` после merge выполняется.

## 1. Краткое описание

Code Breaker — Android-игра «Быки и коровы» с киберпанк-оформлением.

MVP 1.0:
- режим «Код дня»;
- бесконечная тренировка;
- четырёхзначный код из уникальных цифр 0–9;
- ведущий ноль разрешён;
- максимум 10 попыток;
- локальное сохранение через Room;
- реклама Yandex Mobile Ads (Interstitial) и AppMetrica после реализации основной игры;
- офлайн-игра, без авторизации и серверной части.

## 2. Где находится актуальная работа

- Репозиторий: https://github.com/Jaroslav-89/CodeBreaker
- GitHub Default branch пока остаётся `master`; рабочие PR явно направляются в `dev`.
- `master` — стабильная ветка релизов.
- `dev` — интеграционная ветка текущей разработки.
- `feature/*` и `fix/*` создаются от актуальной `dev` и вливаются обратно через PR.
- `release/*` создаётся от проверенной `dev`; PR направляется в `master`.
- PR #1 — [docs: initialize Code Breaker project documentation](https://github.com/Jaroslav-89/CodeBreaker/pull/1) — принят в `dev` 2026-12-26 методом squash.
- Merge commit PR #1: `12b4575eae95d4accc65bb26a289c66db7db6cfe`.
- Текущая рабочая ветка для фиксации итогового статуса: `docs/finalize-ci-integration`, создана от актуальной `dev`.
- Ветка `dev` содержит `.github/workflows/android-ci.yml`: запуск на push в `dev`/`master`, PR в эти ветки и вручную; JDK 17; Android SDK Platform 37.0; Unit-тесты; debug APK artifact.
- PR #2 — [ci: add cloud Android build and unit tests](https://github.com/Jaroslav-89/CodeBreaker/pull/2) — принят в `dev` 2026-12-26 методом squash.
- Merge commit PR #2: `9910322e917c9143574c63be040663962cf29dba`.
- GitHub Actions run #5 успешно завершился для PR #2: [результат](https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51863233161); `:app:testDebugUnitTest`, `:app:assembleDebug` и upload artifact — success.
- Push-triggered CI run #6 на merge commit `9910322e917c9143574c63be040663962cf29dba` запущен на `dev`: [статус](https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51863775292); при обновлении файла ещё выполняется.
- Не полагаться на SHA из старых сообщений: всегда получать актуальный HEAD непосредственно из GitHub.

Перед продолжением обязательно повторно проверить:
1. Актуальные HEAD веток `dev`, `master` и текущей feature-ветки.
2. Состояние PR и все CI checks.
3. Текущую default branch.
4. Нет ли новых незавершённых PR/изменений.
## 3. Что уже выполнено и проверено

### Репозиторий и исходный шаблон
- [x] Репозиторий создан и доступен: `Jaroslav-89/CodeBreaker`.
- [x] Подтверждены административные права и возможность push через подключённое GitHub-подключение.
- [x] Исследовано содержимое исходного Android Studio Compose-шаблона.
- [x] Подтверждён один Gradle-модуль `:app`.
- [x] Обнаружены Gradle Kotlin DSL и Version Catalog `gradle/libs.versions.toml`.
- [x] Создана интеграционная ветка `dev` от `master`.
- [x] PR #1 с документацией принят в `dev`; изменения слиты одним squash-коммитом.

### Документация
- [x] `README.md` — описание игры, MVP, архитектурные принципы и навигация по документации.
- [x] `docs/TECHNICAL_SPEC.md` — правила, ежедневный генератор, режимы, экраны, Room, реклама, аналитика и критерии приёмки.
- [x] `docs/ARCHITECTURE.md` — слои, зависимости, целевые пакеты, модели, UseCase и тестирование.
- [x] `docs/ROADMAP.md` — этапы разработки с чек-листами.
- [x] `docs/PROJECT_STATE.md` — точка передачи контекста.
- [x] `docs/DEVELOPMENT_WORKFLOW.md` — правила ветвления и непрерывности проекта.

### Облачная сборка
- [x] Создан workflow `.github/workflows/android-ci.yml` в `feature/github-actions-ci`.
- [x] Выбрана JDK 17: это минимальная версия JDK для Android Gradle Plugin 9.4.
- [x] Workflow устанавливает Android SDK Platform 37.0 (`platforms;android-37.0`) и Build Tools 36.0.0, запускает `:app:testDebugUnitTest` и `:app:assembleDebug`, затем публикует debug APK как артефакт на 7 дней.
- [x] Исправлены проблемы первых прогонов (`platforms;android-37.0` вместо `android-37` и `chmod +x gradlew`); итоговый CI run #5 завершился успешно.
## 4. Что ещё НЕ сделано

- [x] Успешный запуск GitHub Actions CI для PR в `dev`: run #5 завершился success, включая unit-тесты, debug APK и публикацию artifact.
- [ ] Не запускалась исходная Android debug-сборка локально.
- [ ] Не выбран окончательный уникальный `applicationId`.
- [ ] Не реализованы Domain-модели и игровой движок.
- [ ] Не реализованы Room/DataStore и репозитории.
- [ ] Не реализованы игровые Compose-экраны.
- [ ] Не подключены Yandex Mobile Ads и AppMetrica.

Не утверждать, что CI, сборка или тесты прошли, пока GitHub Actions не вернул успешный результат. Не утверждать, что приложение проверено на устройстве, пока такой проверки не было.
## 5. Исходная конфигурация Android-шаблона

По файлам репозитория до реализации:
- `settings.gradle.kts` подключает только `:app`.
- `app/build.gradle.kts`: namespace и applicationId `com.example.codebreaker`.
- `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`.
- Gradle Kotlin DSL и `gradle/libs.versions.toml`.
- В каталоге версий были указаны AGP `9.4.1`, Kotlin `2.2.10`, Compose BOM `2026.02.01` и другие версии. Перед изменением проверить реальные файлы и совместимость, не полагаться только на этот снимок.

Это исходные значения шаблона, не утверждённые навсегда требования. Не понижать `minSdk` до 21 автоматически: сначала сверить текущие требования RuStore, используемый SDK рекламы, плагины и фактическую конфигурацию проекта.

## 6. Принятые продуктовые и технические решения

- Одномодульное Android-приложение `:app`, без KMP и без нескольких Gradle-модулей.
- Kotlin, Jetpack Compose, Material 3.
- Clean Architecture внутри модуля: `presentation/domain/data`, отдельный `di`.
- MVVM; ViewModel не обращается напрямую к DAO/Repository implementation.
- UseCase между ViewModel и Repository interface.
- Room — игровые сессии и попытки; DataStore — небольшие настройки и счётчики рекламной частоты.
- Koin — DI.
- Domain не зависит от Android/Compose/Room/рекламных SDK.
- Код хранить как String, чтобы не терять ведущий ноль.
- Секретный код: 4 уникальные цифры 0–9; ноль допустим на первой позиции.
- 10 попыток; 4 быка = победа; десятая неудачная попытка = поражение.
- «Код дня» меняется в 00:00 `Europe/Moscow`, вычисляется детерминированно по дате и версии генератора.
- Детерминированный генератор не защищает от вычисления ответа через анализ APK; без сервера нельзя надёжно защитить глобальный рейтинг.
- Вчерашняя незавершённая ежедневная партия становится `EXPIRED`, не считается поражением.
- Каждая попытка и обновление состояния партии сохраняются одной Room-транзакцией.
- Статистика вычисляется из завершённых партий; `IN_PROGRESS` и `EXPIRED` не входят в процент побед.
- В MVP только Interstitial после каждой третьей завершённой тренировочной партии и cooldown 180 секунд; не показывать его в ежедневном режиме или во время игры.
- Реклама и аналитика не должны ломать основную игру; не отправлять секретные коды и пользовательские комбинации в аналитику.

Подробные правила имеют приоритет в `TECHNICAL_SPEC.md`; структура и зависимости — в `ARCHITECTURE.md`.

## 7. Текущий следующий шаг

1. Дождаться завершения push-triggered CI run #6 на `dev` и проверить его итог.
2. Если облачная сборка или тесты на `dev` упадут, исправить причину в отдельной fix-ветке от `dev`.
3. При возможности отдельно запустить локально `./gradlew :app:assembleDebug` (Windows: `gradlew.bat :app:assembleDebug`) и записать результат.
4. До первой публикации согласовать окончательный `applicationId`.
5. После фиксации исходной конфигурации и тестирования Domain-движка создать `feature/game-engine` от актуальной `dev`.


**Не начинать Room, UI и рекламную интеграцию до завершения и тестирования Domain-движка.**
## 8. Как обновлять этот файл после каждой задачи

В конце каждой задачи:
- записать, что действительно изменено;
- указать ветку, PR и последний commit;
- обновить соответствующие чекбоксы `ROADMAP.md`;
- отдельно записать выполненные сборки и тесты с результатом;
- перечислить известные проблемы и незавершённые пункты;
- сформулировать один конкретный следующий шаг;
- обновить дату.

Не отмечать пункт [x], если код только написан, но обязательные тесты/проверки не выполнены. Разделять «реализовано», «сборка прошла», «проверено на устройстве» и «опубликовано».


## 9. Работа при выключенном компьютере

Изменения в GitHub могут выполняться через удалённую интеграцию, даже если локальный компьютер выключен. Но работа ассистента не продолжается автономно после завершения диалога: каждый следующий шаг должен быть запущен новым запросом пользователя/активной сессией.

Локальные Gradle-сборки и запуск эмулятора требуют включённого компьютера. После настройки GitHub Actions сборка и тесты на GitHub выполняются в облачной инфраструктуре на события push/PR и не требуют включённого компьютера разработчика.

## 10. Последние изменения

- 2026-12-26: PR #1 с базовой документацией принят в `dev` через squash; merge commit `12b4575eae95d4accc65bb26a289c66db7db6cfe`.
- Создана feature-ветка `feature/github-actions-ci` от обновлённой `dev`.
- Добавлен `.github/workflows/android-ci.yml` для облачной Android debug-сборки и Unit-тестов на PR/push в `dev` и `master`.
- Workflow сохраняет собранный debug APK в артефактах GitHub Actions на 7 дней.
- JDK 17 выбрана на основании требований AGP 9.4; установленная проектом связка Gradle 9.6.0 / AGP 9.4.1 / compileSdk 37 сохранена без изменений.
- Первые прогоны выявили неверный SDK package id и отсутствие executable-флага у wrapper; исправлено на `platforms;android-37.0` и `chmod +x gradlew`.
- Итоговый run #5 для PR #2 успешно выполнил `:app:testDebugUnitTest` и `:app:assembleDebug`, загрузил artifact `codebreaker-debug-apk` (11 285 155 bytes), срок хранения до 2027-01-01. [Лог запуска](https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51863233161).
- После merge PR #2 GitHub Actions автоматически запустил push-triggered run #6 на `dev`; статус при обновлении: in progress. [Открыть запуск](https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51863775292).

## 11. Текущий CI workflow

Файл: `.github/workflows/android-ci.yml`.

События запуска:
- push в `dev` и `master`;
- pull request с целевой веткой `dev` или `master`;
- ручной запуск через GitHub Actions.

Проверки:
- JDK 17 (Temurin);
- Android SDK Platform 37.0 (`platforms;android-37.0`) и Build Tools 36.0.0;
- `./gradlew --no-daemon --stacktrace :app:testDebugUnitTest :app:assembleDebug`;
- перед сборкой выполняется `chmod +x gradlew`, так как Git-режим wrapper в исходном шаблоне не содержит executable-флаг;
- загрузка `app/build/outputs/apk/debug/app-debug.apk` как artifact `codebreaker-debug-apk` на 7 дней.

Workflow только собирает и тестирует debug-вариант. Он не подписывает release-пакет, не публикует приложение и не использует секреты/production credentials.

Первый успешный прогон: run #5 (2026-12-26); commit `71b74c38772394f8ea5330a65a45ab7a6f5d5438`.
## 12. Стартовый запрос для нового чата

Скопировать в новый чат:

> Продолжаем разработку Code Breaker. Актуальный репозиторий: https://github.com/Jaroslav-89/CodeBreaker
>
> Сначала изучи README.md, docs/PROJECT_STATE.md, docs/DEVELOPMENT_WORKFLOW.md, docs/ROADMAP.md, docs/TECHNICAL_SPEC.md и docs/ARCHITECTURE.md. Затем проверь актуальные ветки, Pull Requests, последние commits и содержимое Android-проекта на GitHub. Не полагайся на память предыдущего чата.
>
> Соблюдай DEVELOPMENT_WORKFLOW.md: `master` — стабильная ветка релизов, `dev` — интеграционная ветка; каждую feature/fix-ветку создавай от актуальной `dev` и открывай PR обратно в `dev`. Не меняй `master` или `dev` напрямую. В конце задачи обновляй PROJECT_STATE.md и ROADMAP.md.
>
> Сначала сообщи, что уже сделано, что осталось, есть ли незакрытые PR и какой следующий конкретный шаг соответствует текущему состоянию проекта.
