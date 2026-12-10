# Игра «Жуки»: расширение «Оружие и способности»

## 1. Вариант 9

**Оружие и способности.** Магазин и выбор умений: заморозка, бомба, замедление, мультитач-удар; ограниченные заряды.

## 2. Команда и роли

| Участник | Группа | Роль |
|---|---|---|
| Сироткин Игорь | ИП-312 | Создание проекта, экранов правил и настроек, логика игры и жуков, сущности БД, сохранение рекордов, управление наклоном, парсер курса золота, золотой жук
РГР: описание способностей и экономики, применение способностей в игре, юнит-тесты. |
| Сафронова Алиса | ИП-312 | MainActivity, вкладки, регистрация игрока, работа с игроками и рекордами в БД, экран рекордов, звуки, текстуры, режим арахнофобии, подключение Koin, поддержка поворота экрана
РГР: таблицы кошелька и склада способностей, миграция БД 2→3, регистрация зависимостей в Koin, экран магазина |

## 3. Что делают способности

Способности используются во время раунда кнопками под игровым полем. Заряды ограничены: каждое нажатие тратит один заряд.

| Умение | Цена | Действие |
|---|---|---|
| Заморозка | 40 | 4 секунды все жуки неподвижны, по ним по-прежнему можно бить |
| Бомба | 60 | Кнопка «заряжает» бомбу, следующее касание поля взрывает всех жуков в радиусе 180 px; очки начисляются за каждого, штрафа за «промах» нет |
| Замедление | 30 | 8 секунд жуки движутся в 2,5 раза медленнее (множитель 0,4) |
| Мультиудар | 50 | 8 секунд засчитываются все пальцы одновременно (обычно дополнительные пальцы игнорируются), радиус попадания ×1,5 |

### Магазин и монеты

- У каждого игрока свой кошелёк и свой запас зарядов.
- Новый игрок получает 100 стартовых монет.
- За раунд начисляется 1 монета за каждые 10 очков.
- Вкладка «Магазин» работает с текущим игроком: показывает монеты, запас и кнопки «Купить».

## 4. Автоматические тесты

Файлы лежат в `app/src/test/java/com/ip312/labs/` (16 тестов).

| Файл | Что проверяет |
|---|---|
| `abilities/ShopRulesTest` | покупка списывает цену и добавляет заряд, нехватка монет (с суммой недостачи), лимит зарядов, покупка последнего заряда, поиск умения по id |
| `abilities/EconomyTest` | монеты за очки (1 за 10, округление вниз, ноль для малых и отрицательных очков), стартовых монет хватает на покупку |
| `game/AbilityEngineTest` | заморозка останавливает жуков и заканчивается вовремя; замороженных жуков можно бить; замедление уменьшает пройденный путь до 0,4; бомба убирает только жуков в радиусе и начисляет очки; бомба без жуков расходуется без штрафа; дополнительные пальцы работают только при активном мультиударе; заряды ограничены и не тратятся, пока умение действует; использование вне раунда и без зарядов невозможно |

Запуск:

```
.\gradlew.bat testDebugUnitTest --rerun-tasks        (Windows)
```

Отчёт: `app/build/reports/tests/testDebugUnitTest/index.html`. 

## 5. Запуск приложения

1. Android Studio (актуальная версия), JDK 11 или выше, подключённое устройство или эмулятор с Android 7.0 (API 24) и новее.
2. Открыть проект и дождаться Gradle Sync. Зависимости: Room, Retrofit, Koin, Material, ViewPager2.
3. Нужен доступ в интернет (курс золота ЦБ). Без сети приложение использует последний сохранённый курс.
4. Run `app`.
ИЛИ
1. Скачать и установить apk файл PMU\Labs\app\release\app-release.apk

## 6. Вклад участников и история Git

```
3222238 marliele 2026-12-10 added shop tab
b4765e7 ZXSIROTIR 2026-12-10 realizatin of abilites and adding them to game
fb666d0 marliele 2026-12-09 ability dao and wallet
98e255a ZXSIROTIR 2026-12-09 created templates for skills
0cf3474 ZXSIROTIR 2026-12-09 small refactor of zodiac
00641d0 marliele 2026-12-09 moving state to GameViewModel + allowing to rotate screen and adding album orientation
86d741e ZXSIROTIR 2026-12-09 move settings to settingsRepo, move game logic to gameEngine
ec8659d marliele 2026-12-08 connect coin and move acess to new files
09b5d3d marliele 2026-11-19 now golden spider gives point proportional to gold value
40b04c8 ZXSIROTIR 2026-11-19 added golden mob every 20 secs
c4d16ab marliele 2026-11-18 added vidget of gold circle
7c1fe47 ZXSIROTIR 2026-11-18 added parser and modified manifest
5a0f8d2 marliele 2026-11-12 added scream sound on bonus activation and bugs texture + arachnophobia mode in settings
1d6cf3f ZXSIROTIR 2026-11-12 realisation of bonus (slide via accelerometer)
2e58e4d marliele 2026-11-12 added collectable bonus
a3ae1e1 ZXSIROTIR 2026-11-12 using bonus interval from settings, make it 15s default
67b9f6a ZXSIROTIR 2026-11-12 some code adjustments
116d435 marliele 2026-11-05 added record tab and adjusted some logic of it
1d3735b ZXSIROTIR 2026-11-05 now we save records to DB and require a player to play
48eae98 marliele 2026-11-04 viewmodel changes, adding player to DB, Switching player, toolbar
5b3c820 ZXSIROTIR 2026-11-04 Aded DB, User and Record entities
cb87cdb marliele 2026-10-08 play button before game statistics after game
ae4c678 ZXSIROTIR 2026-10-08 settings now correctly apply on game
5758565 marliele 2026-10-08 implemention of score and bbug hits
385a8d1 ZXSIROTIR 2026-10-08 Created game adapter, some of bug logic
f62d5dc ZXSIROTIR 2026-10-07 added setting tab
c0a34a8 marliele 2026-10-07 realisation of author list
ba4da5f ZXSIROTIR 2026-10-07 added rules fragmen
463780c marliele 2026-10-07 main page and main activity
87a14f2 ZXSIROTIR 2026-10-07 reworked project
038ce73 ZXSIROTIR 2026-09-17 added ralization of zodiac images view
6af1197 marliele 2026-09-17 created player class; calendar + register button ; getzodiac func
5fc8f52 ZXSIROTIR 2026-09-17 realization
0914c89 ZXSIROTIR 2026-09-17 switched project
724dcf1 ZXSIROTIR 2026-09-16 created hello world
20  ZXSIROTIR
15  marliele
```