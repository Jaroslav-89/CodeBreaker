# Архитектура Android-приложения

## 1. Архитектурные решения

- Один Android Gradle-модуль: `:app`.
- Внутри модуля — слои `presentation`, `domain`, `data` и пакет `di`.
- Clean Architecture + MVVM.
- Kotlin Coroutines и Flow для асинхронных операций и наблюдения за данными.
- Koin для dependency injection.
- Room — постоянное игровое состояние и история.
- DataStore — небольшие настройки и параметры рекламной частоты.

Цель — не строить чрезмерно сложную систему для небольшой игры, но отделить правила игры от UI и SDK, чтобы новые режимы можно было добавлять без переписывания ядра.

## 2. Текущее состояние репозитория

В исходном Android Studio Compose-шаблоне:
- root project: `Code Breaker`;
- один модуль: `:app`;
- Gradle Kotlin DSL;
- Version Catalog: `gradle/libs.versions.toml`;
- Gradle Wrapper;
- стартовый `MainActivity.kt` и Compose theme.

Текущая конфигурация app-модуля:
- `namespace = "com.example.codebreaker"`;
- `applicationId = "com.example.codebreaker"`;
- `minSdk = 26`;
- `compileSdk = 37`;
- `targetSdk = 37`.

До первой публикации нужно заменить шаблонный идентификатор приложения на окончательный уникальный. Не менять его после выхода первой версии в RuStore. `minSdk`, `compileSdk`, `targetSdk`, AGP и Kotlin не обновлять произвольно: проверять их совместимость с зависимостями и требованиями RuStore.

## 3. Целевая структура пакетов

Структура показана относительно текущего namespace. После выбора release namespace пакеты будут перенесены в соответствующий package.

```text
com.example.codebreaker/
├── MainActivity.kt
├── CodeBreakerApplication.kt
│
├── presentation/
│   ├── navigation/
│   │   ├── AppNavHost.kt
│   │   └── AppRoutes.kt
│   ├── home/
│   │   ├── HomeScreen.kt
│   │   ├── HomeViewModel.kt
│   │   └── HomeUiState.kt
│   ├── game/
│   │   ├── GameScreen.kt
│   │   ├── GameViewModel.kt
│   │   ├── GameUiState.kt
│   │   └── components/
│   │       ├── CodeSlots.kt
│   │       ├── NumberPad.kt
│   │       └── GuessHistory.kt
│   ├── result/
│   │   ├── ResultScreen.kt
│   │   └── ResultViewModel.kt
│   ├── statistics/
│   │   ├── StatisticsScreen.kt
│   │   └── StatisticsViewModel.kt
│   ├── rules/
│   │   └── RulesScreen.kt
│   ├── settings/
│   │   ├── SettingsScreen.kt
│   │   └── SettingsViewModel.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
├── domain/
│   ├── model/
│   │   ├── GameSession.kt
│   │   ├── GameMode.kt
│   │   ├── GameStatus.kt
│   │   ├── Guess.kt
│   │   ├── GuessFeedback.kt
│   │   └── GameStats.kt
│   ├── engine/
│   │   ├── TrainingCodeGenerator.kt
│   │   ├── DailyCodeGenerator.kt
│   │   └── CodeEvaluator.kt
│   ├── repository/
│   │   ├── GameRepository.kt
│   │   └── SettingsRepository.kt
│   └── usecase/
│       ├── StartDailyGameUseCase.kt
│       ├── StartTrainingGameUseCase.kt
│       ├── SubmitGuessUseCase.kt
│       ├── GetActiveGameUseCase.kt
│       ├── ExpirePreviousDailyGameUseCase.kt
│       ├── GetGameStatsUseCase.kt
│       └── ObserveHomeStateUseCase.kt
│
├── data/
│   ├── local/
│   │   ├── database/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── GameSessionDao.kt
│   │   │   └── GuessDao.kt
│   │   ├── entity/
│   │   │   ├── GameSessionEntity.kt
│   │   │   └── GuessEntity.kt
│   │   └── datastore/
│   │       └── SettingsDataStore.kt
│   ├── mapper/
│   │   ├── GameSessionMapper.kt
│   │   └── GuessMapper.kt
│   ├── repository/
│   │   ├── GameRepositoryImpl.kt
│   │   └── SettingsRepositoryImpl.kt
│   ├── ads/
│   │   ├── AdsManager.kt
│   │   └── YandexAdsManager.kt
│   └── analytics/
│       ├── AnalyticsTracker.kt
│       └── AppMetricaAnalyticsTracker.kt
│
└── di/
    ├── AppModule.kt
    ├── DatabaseModule.kt
    ├── RepositoryModule.kt
    └── PlatformModule.kt
```

Структура ориентировочная: не создавать пустые пакеты/классы заранее. Добавлять файлы по мере реализации соответствующего функционала.

## 4. Направление зависимостей

```text
Compose Screen
    ↓ user actions / StateFlow
ViewModel
    ↓
UseCase (Domain)
    ↓
Repository interface (Domain)
    ↑
Repository implementation (Data)
    ↓
Room / DataStore
```

Правила:
- `presentation` может зависеть от `domain`.
- `data` реализует контракты `domain`.
- `domain` не импортирует классы Android, Compose, Room, Koin, Yandex SDK или AppMetrica.
- ViewModel не обращается к DAO напрямую.
- UI не содержит бизнес-правил подсчёта быков/коров или генерации секретов.
- Рекламный SDK и аналитика изолируются за интерфейсами.

## 5. Domain: модели, движки и UseCase

### Основные модели

- `GameMode`: `DAILY`, `TRAINING`.
- `GameStatus`: `IN_PROGRESS`, `WON`, `LOST`, `EXPIRED`.
- `GameSession`: ID, режим, дата ежедневного задания (nullable), версия генератора, секретная строка, статус, число попыток и timestamps.
- `Guess`: ID, sessionId, номер попытки, guessCode, bulls, cows, timestamp.
- `GuessFeedback`: bulls, cows.
- `GameStats`: агрегированные показатели по режиму.

### Движки

В Domain-слое реализованы чистые компоненты:

- `CodeValidator` — проверяет длину, ASCII-цифры и уникальность; ведущий ноль разрешён.
- `CodeEvaluator` — рассчитывает количество быков и коров.
- `TrainingCodeGenerator` — случайная перестановка цифр через `SecureRandom` и Fisher–Yates.
- `DailyCodeGenerator` — детерминированная версия v1 на SHA-256, big-endian seed, xorshift32 и Fisher–Yates.
- `SubmitGuessUseCase` — применяет попытку к доменной сессии и определяет её следующее состояние.

Для нулевого состояния DailyCodeGenerator v1 использует контрактную константу `0x6D2B79F5`. Golden-векторы зафиксированы в TECHNICAL_SPEC.md и тесте `DailyCodeGeneratorTest`.

### Основные UseCase

| UseCase | Ответственность |
|---|---|
| StartDailyGameUseCase | Найти существующую партию дня или создать её |
| StartTrainingGameUseCase | Создать тренировочную партию |
| SubmitGuessUseCase | Проверить попытку и вернуть новый доменный state; repository сохраняет результат транзакцией |
| GetActiveGameUseCase | Получить незавершённую сессию |
| ExpirePreviousDailyGameUseCase | Перевести старую незавершённую DAILY-сессию в EXPIRED |
| GetGameStatsUseCase | Рассчитать статистику |
| ObserveHomeStateUseCase | Предоставить данные главного экрана |

На текущем этапе `SubmitGuessUseCase` принимает `GameSession`, строку попытки и timestamp:
1. Проверяет, что сессия находится в `IN_PROGRESS` и лимит попыток не исчерпан.
2. Валидирует секрет и попытку, вычисляет обратную связь через `CodeEvaluator`.
3. Формирует `Guess` с номером попытки и результатом.
4. Возвращает обновлённую `GameSession`: 4 быка дают `WON`, десятая неудачная попытка — `LOST`, иначе статус остаётся `IN_PROGRESS`.

На этапе локального хранения repository должен сохранять `Guess` и обновлённую `GameSession` одной Room-транзакцией. Повторные запросы и защита от дублирования на уровне хранения относятся к тому этапу.

## 6. Presentation и состояние UI

Каждый экран получает `StateFlow<UiState>` из ViewModel. UI отправляет намерения через методы ViewModel.

`GameUiState` должен содержать:
- состояние загрузки;
- текущую сессию;
- текущие введённые цифры;
- список отправленных попыток;
- количество оставшихся попыток;
- доступность действия проверки;
- ошибку или состояние завершения.

Частично введённые цифры можно хранить только в UI state. История и отправленные попытки всегда восстанавливаются из Room. Если процесс завершился до отправки комбинации, частичный ввод может быть потерян — это допустимо для MVP.

UI не создаёт случайный код, не считает результат и не определяет завершение партии.

Для состояния использовать приватный `MutableStateFlow` и публичный read-only `StateFlow`. Изменения состояния выполняются через явные методы/события ViewModel.

## 7. Data: Room и транзакции

Room — источник истины для игровых сессий и истории попыток.

При отправке попытки DAO/Repository должен атомарно:
- вставить запись `guesses`;
- обновить `attempts_count` и `status` в `game_sessions`;
- установить `finished_at`, если партия завершена.

Не сохранять попытку и состояние сессии разными независимыми операциями: сбой между ними может привести к рассогласованию.

Для ежедневной партии проверка существующей сессии и её создание должны быть транзакционными. Уникальный `session_key` защищает от дублирования ежедневной сессии при повторном нажатии.

Статистика вычисляется запросами/агрегацией на основе завершённых сессий. Не хранить отдельные копии счётчиков побед и поражений в DataStore.

## 8. Реклама и аналитика

Domain не зависит от SDK.

- `AdsManager` — интерфейс показа/загрузки межстраничной рекламы.
- `YandexAdsManager` — реализация на Yandex Mobile Ads SDK в data/platform слое.
- UI/координатор получает сигнал о завершении партии и решает, допустим ли показ согласно частоте и режиму.
- Ошибка загрузки или показа не блокирует переход к следующему экрану.

Аналитика изолируется за `AnalyticsTracker`. События не должны содержать секретные коды или пользовательские комбинации.

## 9. Dependency Injection

Koin модули:
- `AppModule` — UseCase и общие зависимости;
- `DatabaseModule` — Room database и DAO;
- `RepositoryModule` — реализации репозиториев;
- `PlatformModule` — DataStore, AdsManager и AnalyticsTracker.

Не регистрировать зависимости преждевременно. Каждый модуль должен оставаться компактным и соответствовать реальным классам.

## 10. Тестирование

### Unit
- CodeEvaluator: быки/коровы, все быки, отсутствие общих цифр, ведущий ноль.
- TrainingCodeGenerator: длина 4, уникальность цифр, диапазон 0–9.
- DailyCodeGenerator: стабильность, golden-векторы, различие дат.
- SubmitGuessUseCase: валидация, победа, поражение, запрет попыток после завершения.
- ExpirePreviousDailyGameUseCase: предыдущая дата становится EXPIRED.

### Repository / Room
- атомарное сохранение попытки и сессии;
- восстановление незавершённой партии;
- уникальность ежедневной сессии;
- каскадное удаление попыток (если удаление сессии применяется).

### UI
- ввод и удаление цифр;
- запрет повторов;
- доступность кнопки проверки;
- история;
- экраны победы/поражения;
- поведение при повороте/пересоздании Activity.

## 11. Реализация локального хранения

В ветке `feature/local-persistence` подготовлена первая реализация Room:
- `GameSessionEntity` хранит режим/статус строкой, дату задания ISO-8601, секрет как TEXT и timestamps в epoch milliseconds.
- Уникальный `session_key` защищает одну DAILY-сессию на дату (`daily:YYYY-MM-DD`).
- Уникальный nullable `active_training_key` со значением `training:active` допускает только одну активную тренировочную сессию; после WON/LOST ключ становится NULL.
- `GuessEntity` ссылается на `GameSessionEntity` через foreign key с `ON DELETE CASCADE`; уникальная пара `session_id + attempt_number` не допускает повтор номера попытки.
- `GameRepositoryImpl.submitGuess` читает актуальную сессию, вызывает Domain `SubmitGuessUseCase`, вставляет Guess и обновляет GameSession в одном `RoomDatabase.withTransaction`. Любая ошибка одной из записей откатывает обе.
- DAILY-сессии прошлых дат, оставшиеся `IN_PROGRESS`, переводятся в `EXPIRED`; статистика выбирает только `WON/LOST`.
- Room schema экспортируется через KSP в `app/schemas`; generated JSON нужно сохранить в репозитории после CI.

UseCase-границы: `StartDailyGameUseCase`, `StartTrainingGameUseCase`, `GetActiveGameUseCase`, `ExpirePreviousDailyGameUseCase` и `GetGameStatsUseCase`. Koin-модули разделены на Domain, Database и Repository.

Room schema v1 экспортирована Room Gradle Plugin и зафиксирована в `app/schemas/com.example.codebreaker.data.local.database.AppDatabase/1.json`. Она включает уникальные индексы сессий, composite unique индекс попытки и FK с CASCADE. Room/repository Unit-тесты и debug-сборка прошли PR run #37; merge commit PR #5 и post-merge run #38 на `dev` также завершились success.


## 12. Командование ходом и время

- `SubmitGuessCalculator` — чистая Domain-логика: проверяет guess, рассчитывает быков/коров и новый статус сессии; не зависит от Repository или Room.
- `SubmitGuessUseCase` — application UseCase: берёт время через внедрённый `Clock` и передаёт `sessionId` и guess в контракт `GameRepository`.
- `GameRepositoryImpl` в одной транзакции читает сохранённую сессию, вызывает calculator, вставляет Guess, обновляет GameSession и возвращает назначенный Room ID.
- `StartDailyGameUseCase()` получает instant из Clock и преобразует его в дату через `zoneIdProvider()`; по умолчанию provider вызывает `ZoneId.systemDefault()` при каждом вызове, чтобы учитывать актуальный часовой пояс устройства. Перегрузка с явными датой и timestamp оставлена для детерминированных тестов.
- `StartTrainingGameUseCase()` также использует Clock, а версия с явным timestamp предназначена для тестов.
- `CodeBreakerApplication` запускает Koin с объединёнными `databaseModule`, `domainModule` и `repositoryModule`.

## 13. Принцип реализации

Не создавать весь список файлов авансом. Реализовывать вертикальными небольшими этапами: тестируемый domain → data/persistence → UI → SDK. Каждая feature-ветка должна иметь ограниченный объём и понятные критерии приёмки.


## 14. Presentation: первый UI-вертикальный срез

В ветке `feature/gameplay-ui` в PR #6 добавлен первый работающий слой интерфейса:

- `GameViewModel` владеет приватным `MutableStateFlow<GameUiState>` и отдаёт наружу read-only `StateFlow`. UI-state включает текущий маршрут, сессию, историю попыток, частичный ввод, статистику и флаги загрузки/занятости.
- ViewModel зависит только от UseCase: `StartDailyGameUseCase`, `StartTrainingGameUseCase`, `GetActiveTrainingGameUseCase`, `GetGameHistoryUseCase`, `GetGameStatsUseCase`, `SubmitGuessUseCase`. Прямого обращения presentation к DAO или Repository нет.
- `GetGameHistoryUseCase` изолирует загрузку истории от инфраструктурного Repository API.
- `GetTodayDailyGameUseCase` читает сохранённую DAILY-сессию локальной календарной даты устройства по текущему `zoneIdProvider()` и не создаёт новую запись. Provider повторно обращается к `ZoneId.systemDefault()` при каждом вызове; это позволяет учитывать изменение часового пояса. Состояния карточки: доступно, продолжить, выполнено.
- `HomeScreen` показывает ежедневный режим, тренировку с возможностью продолжить активную сессию и краткую статистику; отдельный переход открывает подробные показатели. MainActivity через repeatOnLifecycle обновляет DAILY state при возврате в RESUMED, в следующую местную полночь и после системных событий изменения даты, времени или часового пояса.
- `GameScreen` выбирает раскладку по фактическим размерам доступной области, не запрашивая принудительное изменение ориентации Activity. В портретной ориентации остаётся обычная вертикальная раскладка. Когда пользователь поворачивает устройство в альбомную ориентацию, экран перестраивается в две колонки: слева — «На главную», режим/заголовок тренировочной сессии, оставшиеся попытки, текущая комбинация и история; справа — сетка цифр 3×4 и кнопка «Проверить код». В обычном landscape история прокручивается независимо; на компактной высоте прокручивается только левая колонка, а клавиатура и кнопка проверки остаются на месте. Возврат устройства в портретную ориентацию автоматически возвращает вертикальную раскладку.
- `ResultScreen` показывает секрет только после WON/LOST; незавершённая сессия не раскрывает секрет через результат. Содержимое вертикально прокручивается для landscape/коротких экранов и увеличенного системного шрифта.
- `StatisticsScreen` показывает общие, DAILY и TRAINING агрегаты: completed games, wins, losses, win rate, average attempts to win и best attempts to win. ViewModel загружает их через `GetGameStatsUseCase`, передавая `GameMode`, без новых DAO-зависимостей в presentation.
- `CodeBreakerApp` связывает HOME/GAME/RESULT/STATISTICS; системный Back поглощается в активной игровой сессии и не меняет маршрут, пока ViewModel сохраняет ход. `MainActivity` использует Activity-scoped ViewModel.
- Ввод ограничивает повторные цифры и длину четыре символа; окончательная валидация и переходы статусов остаются в Domain/Data.
- Экраны используют системные status/navigation insets и вертикальную прокрутку; компактные устройства всё ещё требуют ручной проверки.
- ViewModel Unit-тесты покрывают блокировку дублирующей цифры, удаление символа и сохранение выигрышного хода.

Это промежуточный UI-срез, а не завершённый этап: отдельный экран подробной статистики, визуальная проверка на эмуляторе/устройстве и итоговый CI acceptance остаются обязательными.


Code Review PR #6 выявил три P2 и исправления добавлены в последующий commit: pending game writes нельзя покинуть системной кнопкой Back; экран результата прокручивается; главная карточка DAILY отражает состояние сегодняшней сессии. CI run #41 успешно проверил предыдущий UI commit `06331be`; актуальные исправления и тесты требуют отдельного зелёного CI run.


Экран подробной статистики и ViewModel-проверка агрегации по DAILY/TRAINING добавлены после успешного run #43. CI run #44 выявил отсутствие приватных composable HomeScreen (ModeCard и StatsPanel) после добавления кнопки перехода; эти функции восстановлены в commit d24f2e1. Новый CI должен проверить текущий head; ручной UI acceptance ещё не выполнялся.


Дополнительная полировка после review commit `5a97eab`: Activity повторно синхронизирует состояние ежедневного задания с Room при возврате в foreground и на границе суток `Europe/Moscow`; история попыток скроллится независимо от ввода; процент побед обозначается как «ДОЛЯ ПОБЕД». ViewModel test покрывает смену московской даты. Эти изменения внесены в commit `7f3b79a`; CI run #49 на полном head `afcddc7` успешно завершил Unit-тесты, debug-сборку и upload APK/schema artifact. Ручная UI-проверка остаётся отдельным критерием приёмки.



## 15. История результата и адаптация игрового экрана

В code commit `7942b1a` в PR #6 добавлено:

- Общий composable `GuessHistory` для прокручиваемой игровой истории и `GuessHistoryContent` для повторного использования содержимого в родительской прокручиваемой области.
- На экране GAME `GuessHistory` реагирует на изменение размера списка и прокручивается к последней попытке; слоты, клавиатура и submit-кнопка остаются вне истории.
- На экране RESULT временная диагностическая кнопка показывает/скрывает все сохранённые попытки, включая номер, введённый код, быков и коров. Это диагностический UI, который можно удалить после завершения тестирования, не меняя Domain или Room.
- В `GameScreen` используется `BoxWithConstraints`: при высоте менее 520 dp цифровая клавиатура перестраивается в две строки, а слоты, вертикальные интервалы и кнопка проверки уменьшаются. Обычная раскладка остаётся прежней.
- При победе ResultScreen вызывает Android Sharesheet. `buildResultShareText` формирует только режим и количество попыток; секретный код и пользовательские комбинации в payload не включаются.
- `ExpirePreviousDailyGameUseCase` вычисляет текущую локальную дату устройства через внедрённый `Clock` и актуальный `zoneIdProvider()`; старые незавершённые DAILY-сессии переводятся в `EXPIRED`. Дата и зона вычисляются заново при каждом вызове.

Для commit `7942b1a` CI run #51 подтвердил Unit-тесты, debug-сборку и upload APK/schema artifact. Ручная проверка compact/landscape, result history toggle, auto-scroll и Android Sharesheet остаётся обязательной перед закрытием UI-этапа.

## 16. Регрессионная проверка UI на Android Emulator

В PR #6 добавлены instrumentation tests в `app/src/androidTest/java/com/example/codebreaker/presentation/GameScreensInstrumentedTest.kt`:

- `resultHistoryCanBeExpandedAndCollapsed` — показывает и скрывает временную диагностическую историю, проверяет комбинацию и bulls/cows.
- `resultActionsRemainReachableOnShortViewport` — проверяет прокрутку действий ResultScreen при 360×320 dp.
- `compactGameKeepsDigitKeysAndSubmitActionVisible` — проверяет компактную раскладку GAME при 360×480 dp.
- `ultraShortGameViewportCanScrollToSubmitAction` — проверяет полный scroll fallback при 360×340 dp.
- `resultDisplaysTrainingStartError` — проверяет отображение ошибки при неудачном старте новой тренировки.

Workflow `.github/workflows/android-ci.yml` последовательно запускает `:app:testDebugUnitTest`, `:app:assembleDebug` и `:app:connectedDebugAndroidTest`. Эмулятор запускается через `reactivecircus/android-emulator-runner@v2.38.0`, action закреплён по commit SHA `a421e43855164a8197daf9d8d40fe71c6996bb0d`; перед ним Linux runner настраивает KVM. Используется Android Emulator API 35 / Google APIs.

В ViewModel добавлена защита DAILY-сессии при смене даты во время открытой игры: expiry use case возвращает текущую Moscow LocalDate, активная вчерашняя партия закрывается при foreground/midnight refresh, а submit повторно проверяет дату непосредственно перед вызовом repository. Устаревший ход не записывается. ResultScreen получает `errorMessage` из GameUiState и показывает его рядом с действиями. В ultra-compact GAME layout (<400 dp) прокручивается вся колонка, поэтому клавиатура и submit остаются доступны.

CI run #56 на commit `99af016` завершился success: Unit-тесты, debug-сборка, KVM setup, Compose instrumentation tests и upload APK/Room schema artifact прошли. Artifact ID `17904731743`, срок хранения до 2027-01-02. Ручную проверку на физическом Android-устройстве это не заменяет.
