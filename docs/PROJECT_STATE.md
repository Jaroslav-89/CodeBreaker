# Текущее состояние проекта Code Breaker

> Основная точка передачи контекста между чатами. В начале новой сессии сверять этот файл с фактическим состоянием GitHub.

**Последнее обновление:** 2026-12-26  
**Состояние:** Domain-движок реализован в `feature/game-engine`, PR #4 открыт. Ранее run #12/#13 прошли успешно; добавлен отдельный daily golden-тест с ведущим нулём (`2026-01-15 → 0521`), его проверяет актуальный PR CI на последнем коммите ветки.

## 1. Продукт и MVP

Code Breaker — Android-игра «Быки и коровы» с киберпанк-оформлением.

- «Код дня» — одна комбинация на календарную дату по часовому поясу `Europe/Moscow`.
- Бесконечная «Тренировка».
- Секрет и попытка — четыре уникальные цифры 0–9; ведущий ноль разрешён.
- Максимум 10 попыток; 4 быка — победа; десятая неудачная попытка — поражение.
- Room хранит сессии и историю; игра работает офлайн.
- Yandex Mobile Ads Interstitial и AppMetrica подключаются после основной игры.
- Сервер, авторизация, мультиплеер и глобальные рейтинги не входят в MVP.

## 2. Репозиторий и Git

- Репозиторий: https://github.com/Jaroslav-89/CodeBreaker
- GitHub default branch: `master`; рабочие PR направляются явно в `dev`.
- `master` — стабильная ветка релизов; `dev` — интеграционная ветка.
- `feature/*` и `fix/*` создаются от актуальной `dev` и направляются PR обратно в `dev`.
- Не коммитить напрямую в `master` или `dev`.
- Права записи/администрирования через GitHub-подключение подтверждены.

На момент начала Этапа 1:
- `master`: `2763e1187be9e6b38bed1b94a70c503dbaf2ac72` (исходный scaffold).
- `dev`: `e9f81c064be2c248475f42d083b21b2ba9241a98`.
- Текущая ветка: `feature/game-engine`, создана от этого HEAD `dev`.
- PR #1 — [инициализация документации](https://github.com/Jaroslav-89/CodeBreaker/pull/1) — merged.
- PR #2 — [GitHub Actions CI](https://github.com/Jaroslav-89/CodeBreaker/pull/2) — merged.
- PR #3 — [фиксация состояния CI](https://github.com/Jaroslav-89/CodeBreaker/pull/3) — merged.
- PR #4 — [core game engine](https://github.com/Jaroslav-89/CodeBreaker/pull/4) — открыт, base `dev`, head `feature/game-engine`.
- До создания PR #4 других открытых PR не было.

Перед каждым следующим этапом повторно проверить все branch refs, PR и CI; SHA выше — снимок состояния.

## 3. Инициализация и CI — выполнено

- [x] Изучен исходный Android Studio Compose scaffold; подтверждён один модуль `:app`.
- [x] Подготовлены README, TECHNICAL_SPEC, ARCHITECTURE, ROADMAP, PROJECT_STATE и DEVELOPMENT_WORKFLOW.
- [x] Создана интеграционная ветка `dev`; PR #1 принят.
- [x] Настроен `.github/workflows/android-ci.yml`: push в `dev`/`master`, PR в эти ветки и ручной запуск.
- [x] Используются JDK 17, Android SDK Platform 37.0 и Build Tools 36.0.0.
- [x] CI запускает `:app:testDebugUnitTest` и `:app:assembleDebug`.
- [x] Debug APK публикуется как artifact `codebreaker-debug-apk` на 7 дней.
- [x] PR #2 run #5 завершился success: https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51863233161
- [x] Push CI на `dev`, run #11, завершился success: https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51864013893
- [ ] Локальная сборка и проверка на реальном устройстве не выполнялись.

## 4. Текущий этап — Domain engine

**Ветка:** `feature/game-engine`  
**PR:** [#4](https://github.com/Jaroslav-89/CodeBreaker/pull/4)  
**Последний известный commit:** `f5a4678e9e9cd843841065dc0d069747e91b29c6`  
**CI:** run #13 прошёл для предыдущего документационного HEAD; новый тест ведущего нуля выполняется в актуальный PR CI — https://github.com/Jaroslav-89/CodeBreaker/actions

В PR добавлены:
- Domain-модели GameMode, GameStatus, GameSession, Guess и GuessFeedback.
- CodeValidator и чистый CodeEvaluator.
- TrainingCodeGenerator на SecureRandom + Fisher–Yates.
- DailyCodeGenerator v1 на SHA-256, xorshift32 и Fisher–Yates.
- SubmitGuessUseCase с проверкой допустимости хода, лимита попыток, победы/поражения и запрета ходов после завершения.
- Unit-тесты основных правил, генераторов и переходов состояния.

Golden-векторы DailyCodeGenerator v1 (все проверены в CI run #19):
- 2026-12-26 → `8905`
- 2026-01-01 → `5239`
- 2024-02-29 → `1403`
- 2025-03-08 → `4061`
- 2026-01-15 → `0521` (ведущий ноль; отдельный Unit-тест прошёл в run #19)

Fallback для нулевого 32-битного состояния зафиксирован в ТЗ и реализации как `0x6D2B79F5`. После публикации алгоритм v1 не менять.

SubmitGuessUseCase пока преобразует доменное состояние в памяти и возвращает Guess вместе с обновлённой GameSession. Атомарное сохранение обеих записей будет реализовано на этапе Room/Repository.

## 5. Android-конфигурация

- Один модуль `:app`, Kotlin DSL, Version Catalog.
- Исходные namespace/applicationId: `com.example.codebreaker`.
- minSdk 26, compileSdk 37, targetSdk 37.
- Текущая связка Gradle 9.6.0 / AGP 9.4.1 / Kotlin 2.2.10 / JDK 17 успешно собирается в CI.
- [ ] Окончательный уникальный `applicationId` ещё не выбран; определить до первой публикации.
- [ ] Локальное тестирование на эмуляторе/устройстве и офлайн-сценариев ещё не выполнялось.

## 6. Архитектурные и продуктовые решения

- Single-module Android; Kotlin + Jetpack Compose + Material 3.
- Clean Architecture внутри `:app`: `presentation/domain/data` и `di`.
- MVVM; ViewModel не обращается к DAO или Repository implementation напрямую.
- UseCase между ViewModel и Repository interface.
- Domain не зависит от Android UI, Room, Koin, Yandex SDK или AppMetrica.
- Код хранится как String для ведущего нуля.
- Daily generator версионируется и закрепляется golden-тестами.
- Незавершённый daily-поединок прошлой даты становится EXPIRED.
- Сохранение Guess и GameSession в Room должно выполняться одной транзакцией.
- IN_PROGRESS и EXPIRED исключаются из статистики побед/поражений.
- Interstitial — после каждой третьей завершённой тренировочной партии, cooldown минимум 180 секунд; не показывать в DAILY и во время партии.
- Рекламные/аналитические ошибки не должны блокировать игру; секреты не передавать в аналитику.

Подробные правила: `docs/TECHNICAL_SPEC.md`; структура: `docs/ARCHITECTURE.md`.

## 7. Что остаётся

- [x] Этап 1 — Domain-движок и Unit-тесты реализованы и проверены CI; PR #4 готов к слиянию в dev.
- [ ] Этап 2 — Room entities, DAO, Repository, атомарные транзакции, восстановление сессий, daily unique key, EXPIRED и статистика.
- [ ] Этап 3 — Compose-тема, навигация, главная/игровая/результатная/статистическая поверхности и ViewModel.
- [ ] Этап 4 — Yandex Mobile Ads и AppMetrica.
- [ ] Этап 5 — release-конфигурация, оформление и публикация в RuStore.
- [ ] Окончательный applicationId.
- [ ] Проверка на физическом Android-устройстве и в офлайн-режиме.

Этап нельзя отмечать завершённым до успешных Unit-тестов и debug-сборки в CI.

### Последний CI-артефакт

- Artifact: `codebreaker-debug-apk`, ID `17879920900`.
- Размер: 11 299 727 bytes; срок хранения до 2027-01-01.
- [Открыть успешный запуск и скачать APK](https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51865272723).

## 8. Следующие действия

1. Провести review PR #4; CI run #19 на окончательном HEAD успешен. После согласования слить PR #4 в `dev`.
2. Проверить post-merge CI на `dev`.
3. От обновлённого `dev` создать `feature/local-persistence` и начать Этап 2.

## 9. Работа при выключенном компьютере

Удалённые изменения в GitHub и GitHub Actions выполняются без локального компьютера. Работа ассистента не продолжается автономно после завершения диалога: каждый следующий этап требует новой активной сессии/запроса. Локальные Gradle-сборки и эмулятор требуют включённого компьютера.

## 10. Стартовый запрос для нового чата

> Продолжаем разработку Code Breaker: https://github.com/Jaroslav-89/CodeBreaker
>
> Перечитай README.md и все документы в docs, особенно PROJECT_STATE.md, DEVELOPMENT_WORKFLOW.md и ROADMAP.md. Перепроверь актуальные ветки, PR, commits и GitHub Actions непосредственно в GitHub.
>
> Соблюдай правила ветвления: feature/fix от актуальной dev, PR обратно в dev; не коммить напрямую в master/dev. После каждой задачи обновляй PROJECT_STATE.md и ROADMAP.md, а затем проверяй облачную сборку и тесты.
>
> Продолжай с первого незавершённого пункта ROADMAP.md. Не заявляй о проверках, которые фактически не выполнялись.
