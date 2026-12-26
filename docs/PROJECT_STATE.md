# Текущее состояние проекта Code Breaker

> Основная точка передачи контекста между чатами. В начале новой сессии сверять этот файл с фактическим состоянием GitHub.

**Последнее обновление:** 2026-12-26  
**Состояние:** Этапы 1 (Domain) и 2 (Room persistence) завершены и интегрированы в `dev`. Этап 3 (UI) продолжается в PR #6. В commit `7942b1a` добавлены временная история результата, автопрокрутка попыток, компактная клавиатура, Sharesheet без секрета и истечение старых DAILY-сессий при Home refresh. В commit `91be2f0` исправлены три замечания Code Review: ультракороткий GAME viewport прокручивает весь экран; DAILY-сессия истекает при московской полуночи даже во время открытой партии, а устаревший ход не сохраняется; ошибка запуска новой тренировки отображается на ResultScreen. CI run #56 на code/test commit `99af016` завершился `success`: Unit-тесты, debug-сборка, Compose instrumentation tests на Android Emulator и загрузка APK/Room schema artifact прошли. В commit `cef2aaf` добавлены экран «Правила игры» с примером 0834 / 8134 и UI-тест перехода с главного экрана; после исправления accessibility-селектора CI run #61 на commit `dc86040` завершился success. В commit `1a41153` добавлены новая неоновая launcher icon, adaptive/round resources и monochrome вариант. В commit `0f1f23b` исправлено размещение бинарного WebP и масштабирование foreground. CI run #64 на этом commit завершился success: Unit, debug build, Compose instrumentation tests, KVM и upload APK/schema artifact прошли. Codex Code Review на code commit `91be2f0` завершился без major issues; все review threads закрыты. Автоматическая проверка UI на эмуляторе выполнена; ручная проверка на физическом устройстве остаётся незавершённой. В коммитах a911491/a57cd85 устранена несовместимость LocalDate.ofInstant() с minSdk 26, CI run #69 завершился success. В коммитах eedd978/5480676 DAILY переведён с Europe/Moscow на системные дату и часовой пояс устройства: use case заново определяют ZoneId.systemDefault(), MainActivity пересчитывает местную полночь и реагирует на системные события смены даты/времени/часового пояса. Ранее игровой экран автоматически запрашивал landscape на GAME и portrait на остальных маршрутах; после пользовательского уточнения этот lock удалён. Теперь Activity не меняет requestedOrientation: ориентацией управляет Android, а GameScreen перестраивается по фактическим размерам окна. Портретная вертикальная и альбомная двухколоночная компоновки проверяются Compose UI-тестами. В commit `8f04a04` удалено изменение `requestedOrientation` из MainActivity и добавлен UI-тест портретной компоновки 360×800 dp. В commit `8f047d5` исправлена компактная landscape-раскладка: левая колонка с информацией и историей прокручивается отдельно, правая колонка с клавиатурой остаётся неподвижной. CI run #79 выявил две проблемы в проверке compact landscape; затем тесты уточнены в `9cf2434` и `49ae528` (прокрутка левой колонки до заголовка истории и строки попытки). CI run #84 на `49ae528` подтвердил все UI-сценарии. В commit `203788b` была повторно добавлена принудительная ориентация landscape для GAME (CI run #86 подтвердил именно это поведение). Это изменение отменено текущей задачей: Activity больше не блокирует поворот и не переключает экраны принудительно в portrait. В commit 82ef5a1 добавлены тесты разных локальных дат (Мадрид/Токио), смены часового пояса и двухколоночной геометрии. CI run #76 на commit `53e6064` завершился failure на компиляции instrumentation tests: `fetchSemanticsNode` ошибочно импортировался как top-level символ; Unit-тесты и debug-сборка прошли. В commit `0b2dbe3` ошибочный import удалён, вызовы оставлены как методы `SemanticsNodeInteraction`. CI run #78 на head `61de1f3` прошёл Unit-тесты и debug-сборку, но `:app:connectedDebugAndroidTest` завершился с failing tests; Gradle не вывел имя конкретного теста в job log, а отчёты не были загружены. Текущий workflow change добавляет unconditional upload HTML/XML Android instrumentation reports даже при падении, чтобы получить точную причину в следующем run.

## 1. Продукт и MVP

Code Breaker — Android-игра «Быки и коровы» с киберпанк-оформлением.

- «Код дня» — одна комбинация на календарную дату и часовой пояс текущего устройства; начало дня — местная полночь. При одинаковой локальной дате генератор детерминирован; пользователи в разных часовых поясах могут одновременно находиться на разных датах и получать разные коды.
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
- Текущая рабочая ветка: `feature/gameplay-ui`, PR #6 открыт в `dev`. Последний подтверждённый code/test commit до переименования пакета — `203788b8e05f639954c495b4ae38db75deb632d8`; CI run #86 завершился success: Unit/Robolectric, debug build, Compose instrumentation tests API 35, upload reports и APK/Room schema artifact прошли. CI run #87 на head `4dd9229` завершился failure в `GameRepositoryImplTest > classMethod` при сетевом чтении MavenArtifactFetcher (`IOException`); emulator tests не запускались. Пакет/namespace/applicationId изменены на `com.jaroapps.codebreaker`; Kotlin source/test directories и Room schema v1 перемещены без изменения структуры БД. В commit `f129590` удалена повторно включённая в `203788b` принудительная ориентация GAME; системным поворотом снова управляет Android.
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
**Schema:** `app/schemas/com.jaroapps.codebreaker.data.local.database.AppDatabase/1.json`.

Реализовано:
- Room 2.8.5 + Room Gradle Plugin для экспорта схем, KSP 2.3.16, Koin Android 4.1.1; Robolectric 4.17 для тестов Room на JVM.
- GameSessionEntity с уникальным `session_key` для ежедневной даты и nullable unique `active_training_key` для единственной активной тренировки.
- GuessEntity с foreign key на GameSessionEntity (CASCADE) и уникальным индексом (`session_id`, `attempt_number`).
- AppDatabase, GameSessionDao, GuessDao.
- Domain GameRepository и GameStats.
- GameRepositoryImpl: get/create/resume, атомарное сохранение Guess + GameSession с Room.withTransaction, завершение старых ежедневных сессий.
- StartDailyGameUseCase, StartTrainingGameUseCase, GetActiveGameUseCase, GetActiveTrainingGameUseCase, ExpirePreviousDailyGameUseCase, GetGameStatsUseCase.
- Koin-модули Domain/Database/Repository; CodeBreakerApplication запускает appModules.
- Robolectric-тесты: daily resume, локальная дата устройства и часовой пояс, API 26, смена локальной даты между Мадридом и Токио, training resume, транзакционное сохранение и rollback, EXPIRED, статистика, порядок попыток и reopen базы.

Архитектурные ограничения:
- Room и Android-типы остаются только в data.
- Все даты DAILY передаются в use case как LocalDate; StartDailyGameUseCase/GetTodayDailyGameUseCase/ExpirePreviousDailyGameUseCase вычисляют дату через zoneIdProvider(), по умолчанию вызывающий ZoneId.systemDefault() при каждом обращении.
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
- HomeScreen: «Код дня», «Тренировка», возобновление незаконченной тренировки, сводка завершённых партий/побед/поражений/процента побед. Карточка DAILY получает сохранённую сегодняшнюю сессию через `GetTodayDailyGameUseCase` и показывает доступно/продолжить/выполнено; завершённый код дня нельзя открыть повторно. MainActivity повторно загружает состояние при возврате в RESUMED, в следующую местную полночь и после системных событий изменения времени/даты/часового пояса.
- MainActivity не задаёт `requestedOrientation` ни для одного маршрута. GAME сохраняет естественную ориентацию устройства: в portrait показывается вертикальная компоновка, а после поворота устройства в landscape — две колонки. Android и системная настройка автоповорота определяют фактическую ориентацию. GameScreen показывает две колонки: слева — «На главную», режим/сессия, попыток осталось, «Твоя комбинация» и история; справа — keypad 3×4 и «Проверить код». В compact landscape левая колонка прокручивается независимо, правая клавиатура и проверка остаются неподвижными; в обычном landscape история имеет отдельный scroll.
- ResultScreen: победа/поражение, секретный код только после терминального состояния, число использованных попыток, новая тренировка после завершённой TRAINING-сессии. Для тестирования добавлена временная кнопка «ИСТОРИЯ ПОПЫТОК»: раскрывает сохранённый список комбинаций, номер попытки, быков и коров на этом же экране; кнопку планируется пересмотреть после ручного тестирования. При победе доступен Android Sharesheet; payload содержит только режим и число попыток, не содержит секрет и введённые комбинации.
- StatisticsScreen: отдельные сводки «Все игры», «Код дня» и «Тренировка»; количество партий, побед, поражений, процент побед, среднее число попыток для победы и лучший результат. Данные загружаются через GetGameStatsUseCase и прокручиваются на коротких экранах. Приватные компоненты ModeCard/StatsPanel/StatValue в HomeScreen восстановлены после compile failure CI run #44.
- GameViewModel с приватным MutableStateFlow и публичным StateFlow; состояния загрузки/занятости/ошибки; UI вызывает UseCase, не Room/DAO/Repository.
- GetGameHistoryUseCase и GetTodayDailyGameUseCase с регистрацией в Koin. Новый reusable composable `GuessHistory` используется и на экране игры, и в диагностическом раскрытии результата; при добавлении/восстановлении попыток игровая история автоматически прокручивается к последней записи.
- `ExpirePreviousDailyGameUseCase` использует внедрённый `Clock` и текущий локальный часовой пояс устройства. Он вызывается при Home refresh и при проверке открытой DAILY-партии; если местная полночь проходит во время GAME, предыдущая сессия становится `EXPIRED`, пользователь возвращается на Home, а устаревшая попытка блокируется до сохранения.
- Системный Back во время асинхронного сохранения поглощается без навигации; ViewModel также игнорирует `returnHome()`, пока идёт запись.
- ResultScreen прокручивается по вертикали, чтобы действия оставались доступны при маленькой высоте, landscape и увеличенном шрифте; ошибки создания новой тренировки или загрузки её истории отображаются на самом экране результата.
- В ultra-compact portrait прокручивается вся вертикальная игровая колонка; в compact landscape прокручивается только левая информационная колонка, правая с keypad и submit остаётся неподвижной.
- Добавлены ViewModel tests на состояния DAILY-карточки, смену локальной даты устройства, истечение DAILY во время открытой игры, запрет устаревшего хода после местной полуночи, смену часового пояса Мадрид → Токио, сохранение истории результата, ошибки старта тренировки, pending write и загрузку статистики по режимам.
- Compose instrumentation tests покрывают Result history, ResultScreen 320 dp, compact GAME 480 dp, ultra-compact GAME 360×340 dp, отображение ошибки старта, экран правил, портретный GAME 360×800 dp, двухколоночный landscape 800×360 dp и компактный landscape с прокруткой левой колонки до заголовка и строки истории при сохраняющейся видимости кнопки справа. CI run #84 на `49ae528` прошёл все UI сценарии.
- Activity-scoped ViewModel, Compose navigation по GameRoute и обработка системной кнопки Back.
- Экраны используют statusBarsPadding/navigationBarsPadding; контент прокручивается для коротких экранов.
- Добавлен отдельный `RulesScreen`, открываемый кнопкой «ПРАВИЛА ИГРЫ» с главного экрана; описаны четыре уникальные цифры 0–9, ведущий ноль, определения быка и коровы, лимит 10 попыток и пример с секретом 0834 и ходом 8134. Строки секретного кода и хода доступны экранным дикторам через contentDescription. run #66 показал, что mergeDescendants оставляет дочерние Text в объединённой семантике. В текущем фиксе используется clearAndSetSemantics: экранный диктор получает только полную последовательность; UI-тест проверяет отсутствие отдельных цифр. Повторный CI ожидается.
- Добавлена неоновая иконка Code Breaker: замок, четыре цветные цифровые плитки и четыре индикатора подсказок. Подключены adaptive и round launcher icon, отдельный монохромный vector drawable для themed icons; финальная resource-сборка и UI-regression tests прошли в CI run #64 на commit 0f1f23b.
- Unit-тесты: дубли цифр игнорируются, длина ввода ограничена 4, удаление последней цифры, успешная попытка сохраняется и переводит приложение к экрану результата.

Текущее ограничение проверки:
- GitHub Actions run #61 на commit dc86040 завершился success: Unit-тесты, debug-сборка, Compose instrumentation tests на Android Emulator и upload APK/Room schema artifact прошли.
- CI run #62 на промежуточном icon commit 1a41153 отменён новым push.
- **CI run #64** на итоговый icon/resource commit 0f1f23b завершился success: Unit-тесты, `:app:assembleDebug`, KVM setup, `:app:connectedDebugAndroidTest` и upload `codebreaker-debug-apk` / Room schema artifact прошли.
- CI run #66: Unit/build и KVM setup — success; Compose instrumentation tests — failure на новом assertion раздельной доступности цифр. В commit с `clearAndSetSemantics` добавлено исправление; ожидается повторный run.
- CI run #67 на commit `659d731480c7b83dd8f9c15b20dae53a2b09febb` завершился `success`: исправление TalkBack semantics подтверждено Unit/build и Android Emulator Compose UI tests.
- **CI run #69** на commit `a57cd8517c2e50f93fd408516bb0e265348b56f0` завершился `success`: API 26 Robolectric-регрессии, Unit-тесты, `:app:assembleDebug`, KVM, `:app:connectedDebugAndroidTest` и upload debug APK/Room schema artifact прошли.
- Artifact ID `17905884206`, размер 12,772,365 bytes, срок хранения до 2027-01-02T10:20:38Z.
- Локальная Gradle-сборка не запускалась.
- GitHub Actions run #39 и #40 были отменены после последовательных push.
- CI run #41 на commit `06331be17c1ed4fcf5309ee871c10e4294163f78` завершился `success`: `:app:testDebugUnitTest`, `:app:assembleDebug` и upload `codebreaker-debug-apk` artifact прошли.
- CI run #43 на commit `5a97eab84f71bc89924ad42d192cc766881c9205` завершился `success`: все Unit-тесты, debug-сборка и upload APK/schema artifact прошли.
- Code Review на commit `06331be` нашёл 3 P2; фиксы подтверждены CI run #43: Back поглощается во время pending write, экран результата прокручивается, карточка DAILY отражает состояние текущей даты.
- Экран StatisticsScreen и тест загрузки общей статистики/DAILY/TRAINING добавлены в commit `dff3f47`/`1ad4f72`.
- CI run #44 на `dff3f47` завершился failure из-за отсутствовавших в HomeScreen приватных composable `ModeCard` и `StatsPanel`; оба восстановлены в commit `d24f2e1`. Run #45 для head `1ad4f72` относится к устаревшей версии без восстановления; проверять следующий run на актуальном branch head.
- **CI run #51** на code commit `7942b1ac94fc76a83aaab4db4f9ed730c455555f` завершился `success`: `:app:testDebugUnitTest`, `:app:assembleDebug` и upload debug APK/Room schema artifact прошли.
- CI run #54 на `91be2f0` прошёл Unit/build, но был отменён при обновлении KVM-настройки workflow до начала завершённой эмуляторной проверки.
- CI run #55 на `dbaa8b4` прошёл Unit/build и KVM, но упал при компиляции androidTest из-за неверного импорта `assertDoesNotExist`; этот импорт удалён в `99af016`.
- **CI run #56** на code/test commit `99af016c4de852c46dac569b40707b1594a96da2` завершился `success`: `:app:testDebugUnitTest`, `:app:assembleDebug`, шаг `Enable KVM for Android emulator`, `:app:connectedDebugAndroidTest` и upload debug APK/Room schema artifact прошли.
- Artifact `codebreaker-debug-apk`, ID `17904731743`, размер 12,738,383 bytes, expires `2027-01-02T09:30:39Z`.
- Локальная Gradle-сборка не запускалась.
- GitHub Actions Android Emulator API 35 (Google APIs) успешно запустил Compose instrumentation tests в run #56 и run #84/#86; актуальный UI сценарий, включая compact landscape, прошёл в run #86.
- Физический телефон/локальный эмулятор разработчика не запускался. Нужна ручная проверка на целевом устройстве: insets, реальные размеры/шрифты, поворот Activity, Sharesheet и поведение перехода через полночь при активной партии.
- Экран подробной статистики реализован; CI run #47 подтвердил его. Ручная проверка узких экранов/поворота Activity остаётся открытой задачей.
- CI run #84 на commit `49ae528` завершился success: Unit/Robolectric, debug build, Compose UI tests API 35, upload Android test reports и APK/Room schema artifact прошли. APK artifact `17910460597` относится к коду до включения принудительного landscape.
- CI run #86 на commit `203788b` завершился success: Unit/Robolectric, debug build, Compose UI tests API 35, unit-тест ориентации GAME/остальных маршрутов и upload artifacts прошли. Текущий APK artifact `17910009175`, размер 12,779,966 bytes, доступен до 2027-01-02T11:55:26Z.
- PR #6 не сливать без согласования с пользователем.

## 7. Android/Gradle конфигурация

- Single-module `:app`.
- Namespace/applicationId выбран до первой публикации: `com.jaroapps.codebreaker`.
- minSdk 26, compileSdk 37, targetSdk 37.
- AGP 9.4.1, Kotlin 2.2.10, Gradle 9.6.0; CI исполняет Gradle на Temurin JDK 21.
- Room/Room Gradle Plugin 2.8.5, KSP 2.3.16, Koin 4.1.1, Robolectric 4.17.
- Для ViewModel добавлена Lifecycle ViewModel KTX; для тестов — kotlinx-coroutines-test.
- Совместимость minSdk 26: для преобразования Instant в локальную календарную дату применять instant.atZone(zoneIdProvider()).toLocalDate(); LocalDate.ofInstant() не использовать, поскольку этот метод отсутствует в системной реализации java.time на минимальном Android API.
- [x] Окончательный applicationId выбран и зафиксирован до первой публикации: `com.jaroapps.codebreaker`.
- [ ] Локальная сборка/проверка устройства не выполнялась.

## 8. Что остаётся после текущего UI-среза

- [x] CI run #56 подтвердил Unit/build и Compose UI instrumentation на Android Emulator API 35; опубликован debug APK + Room schema artifact.
- [x] Автоматические UI-сценарии: result history toggle, ResultScreen короткий viewport 320 dp, compact GAME 480 dp, ultra-compact GAME 340 dp и показ error message.
- [~] Этап 3 — физическая проверка на целевом Android-устройстве и итоговый ручной UI acceptance ещё открыты. CI run #86 исторически проверил принудительный landscape для GAME; commit `f129590` удалил этот lock. Compose UI уже проверяет портретную вертикальную компоновку 360×800 dp, landscape 800×360 dp и compact landscape 360×340 dp. CI run #89 для commit `f129590` выполняется.
- [x] Добавлен отдельный экран подробной статистики с разбивкой по всем играм, DAILY и TRAINING; run #47 успешно проверил сборку и Unit-тесты.
- [ ] Провести ручную проверку на физическом устройстве: landscape, системные insets, реальную клавиатуру/размеры, независимый скролл и auto-scroll, кнопку истории результата, Sharesheet, поворот Activity и восстановление незавершённой сессии.
- [ ] После закрытия Этапа 3 перейти к Этапу 4 — Yandex Mobile Ads и AppMetrica.
- [ ] Этап 5 — release build, app ID, оформление, подпись, RuStore.

## 9. Следующие действия

1. Проверить CI после переименования package/namespace/applicationId (`com.jaroapps.codebreaker`): Unit/Robolectric, debug APK, Compose UI tests и экспорт Room schema. Убедиться, что в активных source/test/config/docs нет ссылок на старый package. Затем провести ручную проверку на физическом Android-устройстве: свободный поворот GAME между portrait и landscape без принудительного изменения requestedOrientation, системные insets, реальные размеры/шрифты, две колонки, независимый scroll истории, доступность keypad/submit, Sharesheet без секрета, смену локальной даты и часового пояса во время активной DAILY-партии, pending submit + system Back, Statistics и восстановление после пересоздания Activity.
2. После ручной проверки и явного согласования слить PR #6 в `dev`; самостоятельно merge не выполнять.
3. После merge создать `feature/ads-analytics` от актуального `dev` и начать Этап 4 по ROADMAP.
4. Если физического устройства нет, зафиксировать этот факт и согласовать с пользователем, достаточно ли ему CI emulator acceptance для закрытия UI-этапа.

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

- Package migration: `com.example.codebreaker` → `com.jaroapps.codebreaker` выполняется до первой публикации. При установке новой сборки с изменённым applicationId Android воспринимает её как отдельное приложение; автоматического переноса локальной Room-базы от старого applicationId не будет.
