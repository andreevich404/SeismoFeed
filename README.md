<h1 align="center">Сейсмолента</h1>

<p align="center">
  <strong>Землетрясения за последние 24 часа</strong><br>
  Семестровое Android-приложение на Kotlin и Jetpack Compose
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2024%2B-26734D?style=flat-square&amp;logo=android&amp;logoColor=white" alt="Android API 24+" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin 2.2.10" />
  <img src="https://img.shields.io/badge/Jetpack-Compose-204F90?style=flat-square&amp;logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/%D0%94%D0%B0%D0%BD%D0%BD%D1%8B%D0%B5-USGS-172747?style=flat-square" alt="Источник данных USGS" />
</p>

---

[Возможности](#возможности) · [Архитектура](#архитектура) · [Технологии](#технологии) · [Быстрый старт](#быстрый-старт) · [Команды](#команды)

## Возможности

| Раздел | Что можно сделать |
| --- | --- |
| **Лента** | Просмотреть недавние землетрясения, включить фильтр от магнитуды 4,5 и обновить список свайпом. |
| **Карточка** | Узнать место, время, магнитуду и глубину события, раскрыть координаты эпицентра. |
| **Сводка** | Найти самое сильное событие суток и посмотреть распределение по магнитуде на широком экране. |
| **Офлайн** | Открыть последнюю загруженную ленту и детали событий после перезапуска без интернета. |

На обычном экране лента и карточка открываются последовательно. На широком экране, например на раскрытом Pixel 10 Pro Fold, лента остаётся слева, а справа отображается сводка или выбранное событие.

## Архитектура

Приложение использует MVVM. Экран отправляет действия во ViewModel и отображает полученное через `StateFlow` состояние. Репозиторий читает данные из Room и заменяет локальную выборку одной транзакцией после успешного ответа USGS. Если запрос завершился ошибкой, сохранённые события остаются доступны.

```text
Обновление  USGS → Retrofit → Repository → Room
Чтение      Room → Repository → Flow → ViewModel → StateFlow → Compose
```

| Пакет | Ответственность |
| --- | --- |
| [`data`](app/src/main/java/com/example/seismofeed/data) | Retrofit API, преобразование GeoJSON, Room и реализация репозитория. |
| [`domain`](app/src/main/java/com/example/seismofeed/domain) | Модель события и интерфейс репозитория. |
| [`ui`](app/src/main/java/com/example/seismofeed/ui) | Экраны Compose, ViewModel, состояния и типизированная навигация. |

## Технологии

| Задача | Инструменты |
| --- | --- |
| Интерфейс | Jetpack Compose, Material 3 |
| Состояние и асинхронность | Kotlin Coroutines, Flow, ViewModel |
| Навигация | Navigation Compose 2.9.0 |
| Сетевые запросы | Retrofit 3.0.0, Kotlinx Serialization |
| Локальное хранение | Room 2.8.5 |
| Тесты | JUnit, AndroidX Test, Compose UI Test |

## Быстрый старт

```bash
git clone https://github.com/andreevich404/SeismoFeed.git
cd SeismoFeed
```

1. Откройте проект в Android Studio и установите Android SDK 37 через SDK Manager. Для Gradle настроен JDK 25.
2. Дождитесь синхронизации Gradle и запустите модуль `app` на устройстве или эмуляторе с Android 7.0 (API 24) или новее.
3. Откройте ленту с подключением к интернету, чтобы приложение сохранило первую выборку. API-ключ не требуется. [Документация USGS](https://earthquake.usgs.gov/earthquakes/feed/v1.0/geojson.php)

## Команды

| Команда | Что проверяет или собирает |
| --- | --- |
| `./gradlew :app:assembleDebug` | Собирает отладочный APK. |
| `./gradlew :app:testDebugUnitTest` | Проверяет разбор GeoJSON и расчёт сводки. |
| `./gradlew :app:connectedDebugAndroidTest` | Проверяет Room и состояния интерфейса на эмуляторе или устройстве. |
| `./gradlew :app:lintDebug` | Запускает статический анализ Android. |
