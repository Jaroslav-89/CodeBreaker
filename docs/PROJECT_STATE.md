# Текущее состояние проекта Code Breaker

> Основная точка передачи контекста между чатами. В начале новой сессии сверять этот файл с фактическим состоянием GitHub.

**Последнее обновление:** 2026-12-26  
**Состояние:** Этап 1 завершён и слит. Этап 2 реализован в `feature/local-persistence`, но ещё не принят: PR #5 открыт. Run #31 выявил Robolectric reflection access на Java 17; добавлены официальные `--add-opens` параметры. Run #33 после перехода CI на JDK 21 прошёл точку Android SDK, но 10 repository-тестов завершились `KoinApplicationAlreadyStartedException`: тесты запускали production `CodeBreakerApplication` повторно. В тестовый `@Config` добавлен стандартный `android.app.Application`, чтобы Room-тесты не стартовали ненужный глобальный Koin; изменение ждёт повторного CI.

## 1. Продукт и MVP

Code Breaker — Android-игра «Быки и коровы» с киберпанк-оформлением.

- «Код дня» — одна комбинация на календарную дату по часовому поясу `Europe/Moscow`.
- Бесконечная «Тренировка».
- Секрет и попытка — четыре уникальные цифры 0–9; ведущий ноль разрешён.
- Максимум 10 попыток; 4 быка — победа; десятая неудачная попытка — поражение.
- Room хранит сессии и историю попыток; игра работает офлайн.
- Yandex Mobile Ads Interstitial и AppMetrica подключаются после основной игры.
- Сервер, авторизация, мультиплеер и глобальные рейтинги не входят в MVP.

## 2. Репозиторий и Git

- Репозиторий: https://github.com/Jaroslav-89/CodeBreaker
- GitHub default branch: `master`; рабочие PR направляются явно в `dev`.
- `master` — стабильная ветка релизов; `dev` — интеграционная ветка.
- `feature/*` и `fix/*` создаются от актуальной `dev` и направляются PR обратно в `dev`.
- Не коммитить напрямую в `master` или `dev`.

Последнее подтверждённое состояние:
- `master`: `2763e1187be9e6b38bed1b94a70c503dbaf2ac72` (исходный scaffold; default branch GitHub).
- `dev`: `3f80608f0421bdad8f1da29c37279cc5565a2c19` — merge commit PR #4.
- Текущая ветка: `feature/local-persistence`, создана от указанного HEAD `dev`.
- PR #1 — [инициализация документации](https://github.com/Jaroslav-89/CodeBreaker/pull/1) — merged.
- PR #2 — [GitHub Actions CI](https://github.com/Jaroslav-89/CodeBreaker/pull/2) — merged.
- PR #3 — [фиксация состояния CI](https://github.com/Jaroslav-89/CodeBreaker/pull/3) — merged.
- PR #4 — [Domain game engine](https://github.com/Jaroslav-89/CodeBreaker/pull/4) — merged в `dev` 2026-12-26, squash commit `3f80608f0421bdad8f1da29c37279cc5565a2c19`.
- PR #5 — [Room persistence и GameRepository](https://github.com/Jaroslav-89/CodeBreaker/pull/5) — открыт, base `dev`, head `feature/local-persistence`.

Перед каждым следующим этапом повторно проверять refs, PR и CI; указанные SHA — снимок состояния.

## 3. Инициализация и CI — выполнено

- [x] Один Android Gradle-модуль `:app`, Kotlin DSL, Version Catalog.
- [x] Созданы README, TECHNICAL_SPEC, ARCHITECTURE, ROADMAP, PROJECT_STATE и DEVELOPMENT_WORKFLOW.
- [x] Создана интеграционная ветка `dev`.
- [x] GitHub Actions `.github/workflows/android-ci.yml`: push в `dev`/`master`, PR в эти ветки и ручной запуск.
- [x] CI использует Temurin JDK 21, Android SDK Platform 37.0 и Build Tools 36.0.0.
- [x] CI запускает `:app:testDebugUnitTest` и `:app:assembleDebug`, затем публикует debug APK artifact на 7 дней.
- [x] PR #2 run #5: Unit-тесты, сборка и APK artifact успешно завершены — https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51863233161
- [x] Push на `dev`, run #11, завершился success — https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51864013893
- [x] После merge PR #4 post-merge run #20 на `dev` завершился success — https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51865392973
- [ ] Локальная сборка и проверка на реальном Android-устройстве не выполнялись.

## 4. Этап 1 — Domain engine (завершён)

**PR:** [#4](https://github.com/Jaroslav-89/CodeBreaker/pull/4), merged в `dev`.  
**Merge commit:** `3f80608f0421bdad8f1da29c37279cc5565a2c19`.  
**Финальная проверка PR:** run #19 success — https://github.com/Jaroslav-89/CodeBreaker/actions/runs/51865272723

Реализованы:
- GameMode, GameStatus, GameSession, Guess, GuessFeedback.
- CodeValidator и CodeEvaluator.
- TrainingCodeGenerator на SecureRandom + Fisher–Yates.
- DailyCodeGenerator v1 на SHA-256 + xorshift32 + Fisher–Yates.
- SubmitGuessUseCase: лимит 10 попыток, победа на 4 быках, поражение на 10-й неудачной попытке, запрет попыток после завершения.
- Golden-векторы, в том числе ведущий ноль: 2026-01-15 → `0521`.
- Unit-тесты прошли в run #19 на последнем head PR.

Fallback для нулевого 32-битного состояния DailyCodeGenerator v1 закреплён как `0x6D2B79F5`. Версию 1 после публикации не менять.

## 5. Этап 2 — локальное хранение (в работе)

**Ветка:** `feature/local-persistence`.  
**Основа:** актуальный `dev`, commit `3f80608f0421bdad8f1da29c37279cc5565a2c19`.  
**Последний проверенный commit до test Application isolation:** `f1a6c368e498833d0756f4441a2896888adaafc5`; PR #5 открыт.  
**PR:** [#5](https://github.com/Jaroslav-89/CodeBreaker/pull/5), открыт в `dev`.  
**CI:** run #33 на head `f1a6c368...` завершился failure: 10/35 тестов — `KoinApplicationAlreadyStartedException` при повторном старте production Application в Robolectric. Тестовая конфигурация изолирована через `application = android.app.Application::class`; проверка нового head ожидается.

Добавлено в ветку:
- Room 2.8.5 + Room Gradle Plugin для воспроизводимого экспорта схем, KSP 2.3.16, Koin Android 4.1.1; Robolectric 4.17 для тестов Room на JVM.
- GameSessionEntity с уникальным session_key для ежедневной даты и nullable unique active_training_key для единственной активной тренировки.
- GuessEntity с foreign key на GameSessionEntity (CASCADE) и уникальным индексом (session_id, attempt_number).
- AppDatabase, GameSessionDao, GuessDao.
- Domain GameRepository и GameStats.
- GameRepositoryImpl: get/create/resume, атомарное сохранение Guess + GameSession с Room.withTransaction, завершение старых ежедневных сессий.
- StartDailyGameUseCase, StartTrainingGameUseCase, GetActiveGameUseCase, ExpirePreviousDailyGameUseCase, GetGameStatsUseCase.
- Koin-модули Domain/Database/Repository; `CodeBreakerApplication` запускает `appModules`.
- Robolectric-тесты repository: ежедневное восстановление, дата `Europe/Moscow`, возобновление тренировки, транзакционное сохранение и rollback вставленной Guess при искусственно вызванном сбое UPDATE GameSession, EXPIRED, статистика, порядок попыток и reopen базы.

Архитектурные ограничения:
- Room и Android-типы остаются только в data.
- Все даты DAILY передаются в usecase как LocalDate; UI/координатор обязан получать дату через ZoneId.of("Europe/Moscow").
- Ключ ежедневной сессии: `daily:YYYY-MM-DD`.
- Ключ активной тренировки: `training:active` и хранится только пока session status = IN_PROGRESS; уникальный nullable index не допускает две активные тренировки.
- Сохранение Guess и обновление GameSession выполняются внутри одной Room-транзакции.
- Для статистики DAO отдаёт только WON/LOST; EXPIRED и IN_PROGRESS исключены.
- Room Gradle Plugin настраивает экспорт схемы через KSP в `app/schemas`; CI artifact будет включать этот каталог, generated JSON нужно добавить в репозиторий после сборки.

## 6. Android/Gradle конфигурация

- Single-module `:app`.
- Namespace/applicationId пока шаблонный: `com.example.codebreaker`.
- minSdk 26, compileSdk 37, targetSdk 37.
- AGP 9.4.1, Kotlin 2.2.10, Gradle 9.6.0; CI исполняет Gradle на Temurin JDK 21.
- Для Stage 2 выбраны совместимые библиотеки: Room 2.8.5, Room Gradle Plugin 2.8.5, KSP 2.3.16, Koin 4.1.1, Robolectric 4.17.
- Версии Room, KSP, Koin и Robolectric подтверждены официальными release страницами; фактическая совместимость проекта ещё должна подтвердиться CI.
- [ ] Окончательный applicationId не выбран; требуется до первой публикации.
- [ ] Локальная сборка/проверка устройства не выполнялась.

## 7. Что остаётся после Stage 2

- [~] Этап 2 — Room, repository, persistence и repository tests; ждёт CI и ревью PR.
- [ ] Этап 3 — Compose UI, ViewModel, StateFlow и навигация.
- [ ] Этап 4 — Yandex Mobile Ads и AppMetrica.
- [ ] Этап 5 — release build, app ID, оформление, подпись, RuStore.
- [ ] Проверка реальных устройств, offline сценариев, узких экранов и поворота Activity.

Не отмечать этап завершённым только по факту наличия файлов. Для Stage 2 нужны успешные Room/repository Unit-тесты и debug-сборка в CI.

## 8. Следующие действия

1. Дождаться CI PR #5 после изоляции тестов от production Koin Application; исправить оставшиеся runtime/test ошибки.
2. Проверить и сохранить Room schema JSON из artifact `codebreaker-debug-apk`.
3. После успешного CI и проверки schema слить PR #5 в `dev` и проверить post-merge CI.
4. Создать `feature/gameplay-ui` от нового `dev` и приступить к Этапу 3.

## 9. Работа при выключенном компьютере

Удалённые изменения GitHub и GitHub Actions выполняются в облаке без локального компьютера. Разработка не продолжается автономно после завершения диалога: каждый следующий этап требует новой активной сессии/запроса. Локальные Gradle-сборки и эмулятор требуют включённого компьютера.

## 10. Стартовый запрос для нового чата

> Продолжаем разработку Code Breaker: https://github.com/Jaroslav-89/CodeBreaker
>
> Перечитай README.md и все документы в docs, особенно PROJECT_STATE.md, DEVELOPMENT_WORKFLOW.md и ROADMAP.md. Перепроверь актуальные ветки, PR, commits и GitHub Actions непосредственно в GitHub.
>
> Соблюдай правила ветвления: feature/fix от актуальной dev, PR обратно в dev; не коммить напрямую в master/dev. После каждой задачи обновляй PROJECT_STATE.md и ROADMAP.md в той же feature-ветке/PR. Проверяй облачную сборку и тесты.
>
> Продолжай с первого незавершённого пункта ROADMAP.md. Не заявляй о проверках, которые фактически не выполнялись.
