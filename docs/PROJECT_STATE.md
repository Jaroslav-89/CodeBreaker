# Текущее состояние проекта Code Breaker

> Основная точка передачи контекста между чатами. В начале новой сессии сверять этот файл с фактическим состоянием GitHub.

**Последнее обновление:** 2026-12-26  
**Состояние:** Этапы 1 (Domain) и 2 (Room persistence) завершены и интегрированы в `dev`. Этап 3 (UI) начат; первый офлайн-вертикальный срез реализован в PR #6 на `feature/gameplay-ui`. PR открыт, CI для последнего commit должен быть проверен после последнего push. Этап 3 не считать завершённым: требуется успешный CI, ручная проверка на реальных/эмуляторных устройствах, отдельная статистика и оставшаяся UI-полировка.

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

Снимок фактического состояния на 2026-12-26:
- `master`: `2763e1187be9e6b38bed1b94a70c503dbaf2ac72` (исходный scaffold; default branch GitHub).
- `dev`: `f0f64f026d2aaecfcfa323b2cc9e0c2d51a164e4` — merge commit PR #5.
- Текущая рабочая ветка: `feature/gameplay-ui`, создана от актуального `dev`; PR #6 открыт в `dev`. Последний проверяемый head перед документальным commit: `0f5274821060cde735988d4a12c3ebc50c402835`.
- PR #1 — [инициализация документации](https://github.com/Jaroslav-89/CodeBreaker/pull/1) — merged.
- PR #2 — [GitHub Actions CI](https://github.com/Jaroslav-89/CodeBreaker/pull/2) — merged.
- PR #3 — [фиксация состояния CI](https://github.com/Jaroslav-89/CodeBreaker/pull/3) — merged.
- PR #4 — [Domain game engine](https://github.com/Jaroslav-89/CodeBreaker/pull/4) — merged в `dev`, commit `3f80608f0421bdad8f1da29c37279cc5565a2c19`.
- PR #5 — [Room persistence и GameRepository](https://github.com/Jaroslav-89/CodeBreaker/pull/5) — merged в `dev` 2026-12-26, commit `f0f64f026d2aaecfcfa323b2cc9e0c2d51a164e4`.
- PR #6 — [первый игровой UI-вертикальный срез](https://github.com/Jaroslav-89/CodeBreaker/pull/6) — открыт, base `dev`, head `feature/gameplay-ui`.

Перед каждым следующим этапом повторно проверять refs, PR и CI; указанные SHA — снимок состояния и могут измениться.

## 3. Инициализация и CI — выполнено

- [x] Один Android Gradle-модуль `:app`, Kotlin DSL, Version Catalog.
- [x] README, TECHNICAL_SPEC, ARCHITECTURE, ROADMAP, PROJECT_STATE и DEVELOPMENT_WORKFLOW.
- [x] Интеграционная ветка `dev`.
- [x] GitHub Actions `.github/workflows/android-ci.yml`: push в `dev`/`master`, PR в эти ветки и ручной запуск.
- [x] CI использует Temurin JDK 21, Android SDK Platform 37.0 и Build Tools 36.0.0.
- [x] CI запускает `:app:testDebugUnitTest` и `:app:assembleDebug`, затем публикует debug APK и `app/schemas` artifact на 7 дней.
- [x] PR #2 run #5 — Unit-тесты, сборка и APK artifact успешно завершены.
- [x] Push в `dev`, run #11, завершился success.
- [x] После merge PR #4 post-merge run #20 на `dev` завершился success.
- [x] PR #5 run #37 и post-merge push в `dev` run #38 завершились success; run #38 проверил merge commit `f0f64f0`.
- [ ] Локальная сборка и проверка на реальном Android-устройстве не выполнялись.

## 4. Этап 1 — Domain engine (завершён)

**PR:** [#4](https://github.com/Jaroslav-89/CodeBreaker/pull/4), merged в `dev`.  
**Merge commit:** `3f80608f0421bdad8f1da29c37279cc5565a2c19`.

Реализованы:
- GameMode, GameStatus, GameSession, Guess, GuessFeedback.
- CodeValidator и CodeEvaluator.
- TrainingCodeGenerator на SecureRandom + Fisher–Yates.
- DailyCodeGenerator v1 на SHA-256 + xorshift32 + Fisher–Yates.
- SubmitGuessUseCase: лимит 10 попыток, победа на 4 быках, поражение на 10-й неудачной попытке, запрет попыток после завершения.
- Golden-векторы, в том числе ведущий ноль: 2026-01-15 → `0521`.
- Unit-тесты игровой логики прошли на последнем head PR #4 в CI.

Fallback для нулевого 32-битного состояния DailyCodeGenerator v1 закреплён как `0x6D2B79F5`. Версию 1 после публикации не менять.

## 5. Этап 2 — локальное хранение (завершён)

**PR:** [#5](https://github.com/Jaroslav-89/CodeBreaker/pull/5), merged в `dev` 2026-12-26.  
**Merge commit:** `f0f64f026d2aaecfcfa323b2cc9e0c2d51a164e4`.  
**Проверка:** PR run #37 и post-merge dev run #38 — success.  
**Schema:** `app/schemas/com.example.codebreaker.data.local.database.AppDatabase/1.json`.

Реализовано:
- Room 2.8.5 + Room Gradle Plugin для экспорта схем, KSP 2.3.16, Koin Android 4.1.1; Robolectric 4.17 для тестов Room на JVM.
- GameSessionEntity с уникальным `session_key` для ежедневной даты и nullable unique `active_training_key` для единственной активной тренировки.
- GuessEntity с foreign key на GameSessionEntity (CASCADE) и уникальным индексом (`session_id`, `attempt_number`).
- AppDatabase, GameSessionDao, GuessDao.
- Domain GameRepository и GameStats.
- GameRepositoryImpl: get/create/resume, атомарное сохранение Guess + GameSession с Room.withTransaction, завершение старых ежедневных сессий.
- StartDailyGameUseCase, StartTrainingGameUseCase, GetActiveGameUseCase, GetActiveTrainingGameUseCase, ExpirePreviousDailyGameUseCase, GetGameStatsUseCase.
- Koin-модули Domain/Database/Repository; CodeBreakerApplication запускает appModules.
- Robolectric-тесты: daily resume, дата Europe/Moscow, training resume, транзакционное сохранение и rollback, EXPIRED, статистика, порядок попыток и reopen базы.

Архитектурные ограничения:
- Room и Android-типы остаются только в data.
- Все даты DAILY передаются в usecase как LocalDate; StartDailyGameUseCase определяет дату по ZoneId.of("Europe/Moscow").
- Ключ ежедневной сессии: `daily:YYYY-MM-DD`.
- Ключ активной тренировки: `training:active` и хранится только пока session status = IN_PROGRESS; уникальный nullable index не допускает две активные тренировки.
- Сохранение Guess и обновление GameSession выполняются внутри одной Room-транзакции.
- Для статистики DAO отдаёт только WON/LOST; EXPIRED и IN_PROGRESS исключены.

## 6. Этап 3 — игровые экраны (в работе)

**Ветка:** `feature/gameplay-ui`, создана от `dev` на commit `f0f64f0`.  
**PR:** [#6](https://github.com/Jaroslav-89/CodeBreaker/pull/6), открыт в `dev`.  
**Область:** первый офлайн-вертикальный срез UI; этап целиком пока не завершён.

Реализовано в ветке:
- Cyberpunk dark Material 3 palette и типографика.
- HomeScreen: «Код дня», «Тренировка», возобновление незаконченной тренировки, сводка завершённых партий/побед/поражений/процента побед.
- GameScreen: четыре слота ввода, цифровая клавиатура 0–9, delete, блокировка повторных цифр, лимит 4 цифры, 10 оставшихся попыток и история отправленных комбинаций с быками/коровами.
- ResultScreen: победа/поражение, секретный код только после терминального состояния, число использованных попыток, новая тренировка после завершённой TRAINING-сессии.
- GameViewModel с приватным MutableStateFlow и публичным StateFlow; состояния загрузки/занятости/ошибки; UI вызывает UseCase, не Room/DAO/Repository.
- GetGameHistoryUseCase и регистрация в Koin.
- Activity-scoped ViewModel, Compose navigation по GameRoute и обработка системной кнопки Back.
- Экраны используют statusBarsPadding/navigationBarsPadding; контент прокручивается для коротких экранов.
- Unit-тесты: дубли цифр игнорируются, длина ввода ограничена 4, удаление последней цифры, успешная попытка сохраняется и переводит приложение к экрану результата.

Текущее ограничение проверки:
- GitHub Actions run #39 был отменён после обновления head; run #40 для head `0f527482` выполнялся/ожидал актуального результата на момент последней проверки. Последний push с документами и адаптивной сеткой запускает следующий PR CI run; перепроверить актуальный head, run и результаты перед завершением задачи.
- Локальная Gradle-сборка не запускалась.
- Эмулятор/физическое устройство не запускались.
- Отдельный экран подробной статистики и ручная проверка узких экранов/поворота Activity остаются открытыми задачами.
- PR #6 не сливать без согласования с пользователем.

## 7. Android/Gradle конфигурация

- Single-module `:app`.
- Namespace/applicationId пока шаблонный: `com.example.codebreaker`.
- minSdk 26, compileSdk 37, targetSdk 37.
- AGP 9.4.1, Kotlin 2.2.10, Gradle 9.6.0; CI исполняет Gradle на Temurin JDK 21.
- Room/Room Gradle Plugin 2.8.5, KSP 2.3.16, Koin 4.1.1, Robolectric 4.17.
- Для ViewModel добавлена Lifecycle ViewModel KTX; для тестов — kotlinx-coroutines-test.
- [ ] Окончательный applicationId не выбран; требуется до первой публикации.
- [ ] Локальная сборка/проверка устройства не выполнялась.

## 8. Что остаётся после текущего UI-среза

- [~] Этап 3 — завершить проверку CI и устранить выявленные замечания; проверить UI на эмуляторе/устройстве.
- [ ] Добавить отдельный экран подробной статистики и соответствующую навигацию, если он остаётся частью первого UI-релиза.
- [ ] Проверить адаптацию на компактных экранах, системные insets, поворот Activity и возврат в незавершённую сессию.
- [ ] После завершения Этапа 3 перейти к Этапу 4 — Yandex Mobile Ads и AppMetrica.
- [ ] Этап 5 — release build, app ID, оформление, подпись, RuStore.

## 9. Следующие действия

1. Проверить последний GitHub Actions run PR #6 на точном актуальном head ветки `feature/gameplay-ui`; исправить все compile/test ошибки до успешного CI.
2. Проверить замечания автоматического code review PR #6 и обработать обоснованные findings.
3. Обновить статусы ROADMAP/PROJECT_STATE по результатам CI и открыть ручную проверку приложения на эмуляторе/устройстве.
4. После согласования и успешных проверок слить PR #6 в `dev`; без отдельного подтверждения merge не выполнять.
5. Продолжить UI-этап с подробной статистикой и адаптивной проверкой.

## 10. Работа при выключенном компьютере

Удалённые изменения GitHub и GitHub Actions выполняются в облаке без локального компьютера. Разработка не продолжается автономно после завершения диалога: каждый следующий этап требует новой активной сессии/запроса. Локальные Gradle-сборки и эмулятор требуют включённого компьютера.

## 11. Стартовый запрос для нового чата

> Продолжаем разработку Code Breaker: https://github.com/Jaroslav-89/CodeBreaker
>
> Перечитай README.md и все документы в docs, особенно PROJECT_STATE.md, DEVELOPMENT_WORKFLOW.md, ROADMAP.md, TECHNICAL_SPEC.md и ARCHITECTURE.md. Перепроверь актуальные ветки, PR, commits и GitHub Actions непосредственно в GitHub; учитывай, что рабочая интеграционная ветка — dev, а default branch master может содержать только исходный scaffold.
>
> Соблюдай правила ветвления: feature/fix от актуальной dev, PR обратно в dev; не коммить напрямую в master/dev. После каждой задачи обновляй docs/PROJECT_STATE.md и docs/ROADMAP.md в той же feature-ветке/PR. Проверяй облачную сборку и тесты; не отмечай задачу завершённой без необходимых проверок.
>
> Продолжай с первого незавершённого пункта ROADMAP.md. PR #5 уже слит в dev. На момент этой передачи первый UI-срез находится в PR #6 (feature/gameplay-ui); проверь его текущий результат прежде чем добавлять дублирующие изменения. Не сливай PR без согласования.
