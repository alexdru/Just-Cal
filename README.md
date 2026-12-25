<a name="top"></a>
<!-- SPDX-License-Identifier: GPL-3.0-or-later -->

<p align="center">
  <img src="docs/assets/branding/just-cal.png" width="104" alt="Just Cal">
</p>

<h1 align="center">Just Cal</h1>

<p align="center">
  <strong>Calorie tracking, simplified.</strong>
</p>

<p align="center">
  Дневник питания для Android. Распознавание на устройстве. Ваши данные остаются у вас.<br>
  A native Android food diary. On-device recognition. Your data stays yours.
</p>

<p align="center">
  <a href="https://github.com/alexdru/Just-Cal/releases/latest"><img src="https://img.shields.io/github/v/release/alexdru/Just-Cal?color=244D32" alt="Latest release"></a>
  <a href="https://github.com/alexdru/Just-Cal/releases"><img src="https://img.shields.io/github/downloads/alexdru/Just-Cal/total?color=38665F" alt="Total release downloads"></a>
  <a href="https://github.com/alexdru/Just-Cal/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/alexdru/Just-Cal/ci.yml?branch=master&amp;label=CI" alt="Android CI on master"></a>
  <a href="app/build.gradle.kts"><img src="https://img.shields.io/badge/Android_11%2B-ARM64-D9F294" alt="Android 11+ · ARM64"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0--or--later-244D32" alt="GPL-3.0-or-later"></a>
</p>

<p align="center">
  <a href="https://github.com/alexdru/Just-Cal/releases/latest"><img src="https://img.shields.io/badge/Скачать_APK-Download-244D32?style=for-the-badge&amp;logo=android&amp;logoColor=244D32&amp;labelColor=D9F294" width="260" alt="Скачать APK / Download APK"></a>
</p>

<p align="center">
  <a href="#russian"><strong>🇷🇺 Русский</strong></a>
  &nbsp;·&nbsp;
  <a href="#english"><strong>🇬🇧 English</strong></a>
</p>

<p align="center">
  <a href="docs/assets/screenshots/ru/home.webp"><img src="docs/assets/screenshots/ru/home.webp" width="30%" alt="Калории и БЖУ за сегодня"></a>
  <a href="docs/assets/screenshots/ru/diary.webp"><img src="docs/assets/screenshots/ru/diary.webp" width="30%" alt="Итоги по дням в тёмной теме"></a>
  <a href="docs/assets/screenshots/ru/settings.webp"><img src="docs/assets/screenshots/ru/settings.webp" width="30%" alt="Настройки цели, оформления и языка"></a>
</p>

<a name="russian"></a>

## Почему Just Cal?

Я хотел найти счётчик калорий, который мне самому было бы приятно открывать каждый день. Перепробовал много приложений. Одни требовали подписки, в других приходилось слишком долго добавлять еду. А мне хотелось простого, быстрого и красивого приложения, которое ощущалось бы родным для Android.

На большинстве продуктов, которые я покупаю, уже есть таблица пищевой ценности. Зачем каждый раз перепечатывать её с упаковки? С этого и начался Just Cal. Я фотографирую этикетку, проверяю цифры, указываю, сколько съел, и сохраняю запись. А завтра могу выбрать тот же йогурт из истории и поменять только порцию.

Особенно меня увлекло то, что модели ИИ можно запускать прямо на телефоне. Теперь я экспериментирую с тем, как дополнить обычное распознавание текста, сохранив фотографии на устройстве. Я сам каждый день пользуюсь Just Cal и продолжаю его развивать. Хочу, чтобы однажды для записи домашнего ужина хватило фотографии тарелки.

### Установка и обновления

На устройстве с **Android 11 или новее и процессором ARM64** откройте [последний релиз](https://github.com/alexdru/Just-Cal/releases/latest). В разделе **Assets** скачайте подписанный файл **.apk** и откройте его. Если Android запросит разрешение на установку из этого источника, дайте его и подтвердите установку.

В разделе **Настройки → Обновления** можно проверить версию вручную или отключить автоматическую проверку. Она включена по умолчанию и выполняется при возврате в приложение не чаще раза в сутки. Вы сами запускаете загрузку и подтверждаете установку. [Как проверяется APK](docs/APP_UPDATES.md)

### Дневник и статистика

- **Сегодня.** Сразу видно, сколько калорий осталось и сколько белков, жиров и углеводов вы получили. Для каждого макронутриента можно задать свою цель или оставить её пустой.
- **Порции.** Введите значения на 100 г вручную или выберите знакомый продукт. По съеденному весу Just Cal пересчитает калории и БЖУ. Вес упаковки и размер порции учитываются отдельно.
- **История.** Сравнивайте итоги по дням, открывайте дату из календаря, редактируйте, дублируйте и переносите записи на другой день.

<p align="center">
  <a href="docs/assets/screenshots/ru/home-dark.webp"><img src="docs/assets/screenshots/ru/home-dark.webp" width="30%" alt="Главная в тёмной теме"></a>
  <a href="docs/assets/screenshots/ru/details.webp"><img src="docs/assets/screenshots/ru/details.webp" width="30%" alt="Порции и итоги за выбранный день"></a>
  <a href="docs/assets/screenshots/ru/portion.webp"><img src="docs/assets/screenshots/ru/portion.webp" width="30%" alt="Расчёт калорий и БЖУ для 175 г яблока"></a>
</p>

### Распознавание еды

Сфотографируйте этикетку или выберите снимок через системный диалог. При необходимости поверните фото и проверьте, что таблица видна целиком.

**Встроенный OCR работает без скачивания моделей.** OpenCV готовит изображение, а PaddleOCR PP-OCRv5 через ONNX Runtime находит и читает русский и английский текст. OCR собирает названия из соседних строк заголовка или из явно напечатанного названия в описании продукта. Правила на Kotlin отделяют значения на 100 г от данных на порцию и веса упаковки. При сомнительной основе расчёта или невозможной сумме БЖУ соответствующие поля остаются пустыми для проверки.

<p align="center">
  <a href="docs/assets/screenshots/ru/add.webp"><img src="docs/assets/screenshots/ru/add.webp" width="30%" alt="Добавление еды вручную или по фото"></a>
  <a href="docs/assets/screenshots/ru/review.webp"><img src="docs/assets/screenshots/ru/review.webp" width="30%" alt="Проверка этикетки перед распознаванием"></a>
  <a href="docs/assets/screenshots/ru/result.webp"><img src="docs/assets/screenshots/ru/result.webp" width="30%" alt="Текст этикетки из встроенного PaddleOCR в AI Playground"></a>
</p>

На последнем экране виден исходный текст из AI Playground. На этой этикетке написано «Serving size 100 grams». OCR прочитал строку, но при добавлении в дневник приложение попросило уточнить значения на 100 г. [Как устроено распознавание](docs/PACKAGE_OCR.md)

**Smart Food Matching** ищет похожие продукты в локальном каталоге и истории по названию, сведениям об упаковке и пищевой ценности. Откройте подсказку, сравните данные и выберите, какие значения использовать. Дата и введённая порция сохранятся. Изменения в каталоге не пересчитывают прошлые дни.

<p align="center">
  <a href="docs/assets/screenshots/ru/editor.webp"><img src="docs/assets/screenshots/ru/editor.webp" width="30%" alt="Йогурт из истории и из сохранённых продуктов"></a>
  <a href="docs/assets/screenshots/ru/compare.webp"><img src="docs/assets/screenshots/ru/compare.webp" width="30%" alt="Сравнение пищевой ценности йогурта на 100 г"></a>
</p>

> Распознавание может ошибаться. Исправьте данные, укажите съеденный вес и нажмите **«В дневник»**. Выбор подсказки сам по себе запись не создаёт.

### Локальный ИИ

В **Настройках → AI Модели** можно скачать модель с паузой и продолжением или импортировать совместимый файл `.litertlm`. После установки отдельно выберите задачу. Google LiteRT-LM в режиме Auto подбирает доступный CPU или GPU с учётом возможностей модели и устройства.

| Задача | Что доступно сейчас |
| --- | --- |
| Этикетка | Если на этикетке однозначно указаны значения на 100 г, выбранная Gemma 4 E2B может дополнить пропущенные БЖУ. Калории, вес и уже прочитанные значения сохраняются даже при сбое ИИ. |
| Фото блюда | Gemma может предложить название. Пищевую ценность и вес порции указываете вы. |
| AI Playground | Здесь можно проверить встроенный OCR, попробовать SmolVLM2-500M или импортировать совместимую модель для изображений, изучить исходный ответ и время выполнения. Эксперименты не меняют дневник. |

Для Gemma понадобится около **2,59 ГБ**, для SmolVLM2 — **363 МБ**. При скачивании нужен запас в 512 МиБ. Для запуска также нужна свободная оперативная память. Совместимость и скорость зависят от устройства. Ранее установленная PaddleOCR-VL-1.6 по-прежнему доступна в Playground.

<p align="center">
  <a href="docs/assets/screenshots/ru/models.webp"><img src="docs/assets/screenshots/ru/models.webp" width="30%" alt="Выбор моделей для упаковки и блюда"></a>
  <a href="docs/assets/screenshots/ru/gemma.webp"><img src="docs/assets/screenshots/ru/gemma.webp" width="30%" alt="Размер, задачи и загрузка Gemma 4 E2B"></a>
  <a href="docs/assets/screenshots/ru/playground.webp"><img src="docs/assets/screenshots/ru/playground.webp" width="30%" alt="Выбор модели и фото в AI Playground"></a>
</p>

В дневнике доступны только проверенные сочетания файла модели, версии среды выполнения и задачи. Успешный запуск в Playground сам по себе такого доступа не даёт. [Каталог моделей](app/src/main/assets/ai_models.json) · [Руководство по локальному ИИ](docs/LOCAL_AI_LAB.md) · [Проверки качества](docs/AI_REDESIGN_PLAN.md)

### Оформление и язык

Выберите русский или английский язык, светлую, тёмную или системную тему. Палитра меняется независимо от яркости. Можно оставить фирменный зелёный Just Cal или использовать системные цвета Material You на Android 12 и новее. Переходы Material 3 Expressive поддерживают системный жест «Назад» с предпросмотром.

<p align="center">
  <a href="docs/assets/screenshots/ru/goals.webp"><img src="docs/assets/screenshots/ru/goals.webp" width="30%" alt="Отдельные цели по белкам, жирам и углеводам"></a>
  <a href="docs/assets/screenshots/ru/colors.webp"><img src="docs/assets/screenshots/ru/colors.webp" width="30%" alt="Системная палитра Material You и выбор языка"></a>
  <a href="docs/assets/screenshots/ru/backup.webp"><img src="docs/assets/screenshots/ru/backup.webp" width="30%" alt="Экспорт и импорт дневника и продуктов"></a>
</p>

### Приватность и работа без сети

**Дневник, обработка снимков, OCR и запуск установленных моделей работают на устройстве.** Для этого не нужны аккаунт, облачный ИИ или API-ключ.

- **Сеть** используется для проверки и загрузки обновлений с GitHub и для загрузок моделей с Hugging Face по вашему запросу. Сервисы получают обычные данные соединения, включая IP-адрес.
- **[Диагностика](docs/OCR_DIAGNOSTICS.md)** по умолчанию сохраняет локально распознанный текст, исправления и копии снимков сканирования без исходных EXIF. Историю можно очистить. Вы сами решаете, сохранять ли отчёт и кому его отправить.
- **[Резервная копия](docs/DATA_BACKUP.md)** включает дневник и сохранённые продукты. Фотографии, модели, настройки и диагностика в неё не входят. Вы выбираете место для файла. Перед восстановлением можно проверить содержимое, затем объединить данные или заменить их. Перед заменой создаётся локальная копия для восстановления.

### Как устроен Just Cal

Один модуль приложения. Интерфейс получает состояние из ViewModel, репозитории работают с локальными данными, а расчёты порций выполняются на Kotlin с точными десятичными значениями. Это позволяет вести дневник без сети и моделей ИИ.

| Область | Технологии и назначение |
| --- | --- |
| Интерфейс | Jetpack Compose, Material 3 Expressive, вариативный Roboto Flex и Navigation 3 для независимой истории вкладок |
| Состояние | Hilt для внедрения зависимостей, Coroutines и StateFlow для обновления экранов |
| Данные | Room для дневника и продуктов, DataStore для настроек, Kotlin Serialization для JSON |
| Снимки | CameraX и Photo Picker для ввода, OpenCV, ONNX Runtime и PP-OCRv5 для OCR, LiteRT-LM для локальных моделей |
| Проверки | JUnit, инструментальные тесты Android и Compose UI, [Android CI](.github/workflows/ci.yml) и [сборка релизов](.github/workflows/release.yml) в GitHub Actions |

[Архитектура](docs/ARCHITECTURE.md) · [Дизайн](DESIGN.md) · [Версии зависимостей](gradle/libs.versions.toml)

### Сборка и тесты

Откройте проект в Android Studio или используйте JDK 17. Установите Android SDK `platforms;android-37.2` и `build-tools;36.0.0`. В корне проекта выполните команды Gradle Wrapper.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Debug-версия устанавливается отдельно и использует свой дневник. Ключ релизной подписи не нужен. Для инструментальных тестов потребуется ARM64-устройство или эмулятор. Проверки с личными фото и большими моделями запускаются отдельно. [Правила проекта](AGENTS.md) · [Выпуск и подпись](docs/RELEASING.md)

### Что дальше

Хочу улучшить распознавание калорий и веса упаковки, точнее заполнять пропуски с помощью локальных моделей и развивать распознавание блюд по фото. Ещё два приоритета — снизить расход памяти и сократить число действий при записи еды.

### Лицензия и благодарности

© 2026 alexdru и участники Just Cal. [GPL-3.0-or-later](LICENSE), без гарантий. Спасибо авторам PaddleOCR, OpenCV, ONNX Runtime, LiteRT-LM и Roboto Flex. См. [NOTICE](NOTICE) и [лицензии компонентов](docs/LICENSING.md). Для скачанных и импортированных моделей действуют их собственные лицензии.

Этикетка на снимке экрана — [Wattleseed Nutrition Label](https://commons.wikimedia.org/wiki/File:Wattleseed_Nutrition_Label.png) автора Ads695, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Изображение преобразовано в JPEG и уменьшено для показа в приложении.

---

<p align="center">
  <a href="#russian"><strong>🇷🇺 Русский</strong></a>
  &nbsp;·&nbsp;
  <a href="#english"><strong>🇬🇧 English</strong></a>
</p>

<a name="english"></a>

## Why Just Cal?

I wanted a calorie tracker I’d actually enjoy opening every day. I tried plenty of apps. Some required a subscription, and others made logging a single food feel like a chore. I wanted something simple, fast and beautiful that felt at home on Android.

Most of the food I buy already has a nutrition label. Why type it all out again? That’s where Just Cal started. I take a picture of the label, check the numbers, enter how much I ate and save it. Tomorrow I can pick the same yogurt from my history and just change the portion.

Getting AI models to run right on my phone has been my favorite part. I’m exploring how they can help a traditional text reader pick up more of the label while keeping my photos on the device. I use Just Cal every day and continue to build it. Eventually, I’d love to log a home-cooked dinner just by taking a picture of my plate.

### Install and update

On an **ARM64 device running Android 11 or later**, open the [latest release](https://github.com/alexdru/Just-Cal/releases/latest). Under **Assets**, download and open the signed **.apk** file. If Android asks, allow installs from that source and confirm installation.

In **Settings → Updates**, check manually or turn off automatic checks. They’re on by default and run when you return to the app, at most once every 24 hours. You start the download and confirm installation. [How APK verification works](docs/APP_UPDATES.md)

### Daily tracking

- **Today.** See your remaining calories and how much protein, fat and carbohydrate you’ve eaten. Set a separate target for each macro or leave it blank.
- **Portions.** Enter nutrition per 100 g or pick a familiar food. Just Cal calculates calories and macros from the grams you ate, keeping package weight separate from your portion.
- **History.** Compare daily totals or jump to a date on the calendar. Edit, duplicate or move an entry to another day.

<p align="center">
  <a href="docs/assets/screenshots/en/home.webp"><img src="docs/assets/screenshots/en/home.webp" width="30%" alt="Today’s calories and macros"></a>
  <a href="docs/assets/screenshots/en/diary.webp"><img src="docs/assets/screenshots/en/diary.webp" width="30%" alt="Daily totals in the dark theme"></a>
  <a href="docs/assets/screenshots/en/settings.webp"><img src="docs/assets/screenshots/en/settings.webp" width="30%" alt="Goal, appearance and language settings"></a>
</p>

<p align="center">
  <a href="docs/assets/screenshots/en/home-dark.webp"><img src="docs/assets/screenshots/en/home-dark.webp" width="30%" alt="Home in dark mode"></a>
  <a href="docs/assets/screenshots/en/details.webp"><img src="docs/assets/screenshots/en/details.webp" width="30%" alt="Meals and totals for a previous day"></a>
  <a href="docs/assets/screenshots/en/portion.webp"><img src="docs/assets/screenshots/en/portion.webp" width="30%" alt="Nutrition calculated for 175 g of apple"></a>
</p>

### Food recognition

Take a picture of a label or use Android’s photo picker. Rotate the image if needed and check that the entire nutrition panel is visible.

**Built-in OCR works without a model download.** OpenCV prepares the image. PaddleOCR PP-OCRv5 runs through ONNX Runtime to locate and read English and Russian text. OCR assembles names from adjacent title lines or an explicitly printed name in the product description. Kotlin rules distinguish per-100-g values from serving information and package weight. An unclear basis or an impossible macro total leaves the affected fields blank for review.

<p align="center">
  <a href="docs/assets/screenshots/en/add.webp"><img src="docs/assets/screenshots/en/add.webp" width="30%" alt="Manual entry and photo options"></a>
  <a href="docs/assets/screenshots/en/review.webp"><img src="docs/assets/screenshots/en/review.webp" width="30%" alt="Reviewing a nutrition label before scanning"></a>
  <a href="docs/assets/screenshots/en/result.webp"><img src="docs/assets/screenshots/en/result.webp" width="30%" alt="Raw label text from bundled PaddleOCR in AI Playground"></a>
</p>

The last screen shows the raw text in AI Playground. OCR read “Serving size 100 grams” on this label. When logging it, Just Cal still asked for confirmation of the values per 100 g. [How label recognition works](docs/PACKAGE_OCR.md)

**Smart Food Matching** looks for similar foods in your local catalog and diary history using names, package details and nutrition. Open a suggestion, compare values and decide which to use. Your date and portion stay in place. Changes to a saved food leave past diary totals intact.

<p align="center">
  <a href="docs/assets/screenshots/en/editor.webp"><img src="docs/assets/screenshots/en/editor.webp" width="30%" alt="Greek yogurt from history and saved foods"></a>
  <a href="docs/assets/screenshots/en/compare.webp"><img src="docs/assets/screenshots/en/compare.webp" width="30%" alt="Comparing yogurt nutrition per 100 g"></a>
</p>

> Recognition can make mistakes. Correct the values, enter how much you ate and tap **Add to diary**. Choosing a suggestion alone never saves an entry.

### On-device AI

Under **Settings → AI Models**, download a model with pause and resume support or import a compatible `.litertlm` file. Choose a task separately after installation. In Auto mode, Google LiteRT-LM selects a compatible CPU or GPU backend based on the model and device.

| Task | What works today |
| --- | --- |
| Nutrition label | With a clear per-100-g basis, a selected Gemma 4 E2B model can fill missing macros. Calories, weight and values already read by OCR survive even if the model fails. |
| Meal photo | Gemma can suggest a dish name. You provide the nutrition and portion weight. |
| AI Playground | Try built-in OCR or SmolVLM2-500M, or import a compatible vision model. Inspect raw output and timings. Experiments never write to the diary. |

Allow about **2.59 GB** for Gemma or **363 MB** for SmolVLM2, plus a 512 MiB reserve when downloading. Running a model also requires available RAM. Compatibility and speed vary by device. Previously installed PaddleOCR-VL-1.6 remains available in Playground.

<p align="center">
  <a href="docs/assets/screenshots/en/models.webp"><img src="docs/assets/screenshots/en/models.webp" width="30%" alt="Model choices for packages and meals"></a>
  <a href="docs/assets/screenshots/en/gemma.webp"><img src="docs/assets/screenshots/en/gemma.webp" width="30%" alt="Gemma 4 E2B download size and supported tasks"></a>
  <a href="docs/assets/screenshots/en/playground.webp"><img src="docs/assets/screenshots/en/playground.webp" width="30%" alt="Model and image controls in AI Playground"></a>
</p>

Only tested combinations of model file, runtime version and task are eligible for the diary. A successful Playground run alone doesn’t qualify a model. [Model catalog](app/src/main/assets/ai_models.json) · [Local AI guide](docs/LOCAL_AI_LAB.md) · [Quality checks](docs/AI_REDESIGN_PLAN.md)

### Personalization

Choose English or Russian and use light, dark or system mode. Set colors independently. Keep the Just Cal greens or use Material You dynamic colors on Android 12 and later. Material 3 Expressive motion works alongside Android’s predictive Back gesture.

<p align="center">
  <a href="docs/assets/screenshots/en/goals.webp"><img src="docs/assets/screenshots/en/goals.webp" width="30%" alt="Individual protein, fat and carbohydrate targets"></a>
  <a href="docs/assets/screenshots/en/colors.webp"><img src="docs/assets/screenshots/en/colors.webp" width="30%" alt="Material You colors and app language"></a>
  <a href="docs/assets/screenshots/en/backup.webp"><img src="docs/assets/screenshots/en/backup.webp" width="30%" alt="Diary and saved food export and import"></a>
</p>

### Privacy and offline use

**Your diary, image processing, OCR and installed models work on your device.** You don’t need an account, a cloud AI service or an API key.

- **Network access** covers GitHub update checks and APK downloads, plus model downloads you request from Hugging Face. Hosts receive standard connection information, including your IP address.
- **[Diagnostics](docs/OCR_DIAGNOSTICS.md)** keep recognized text, corrections and copies of scan images without the original EXIF metadata locally by default. You can clear the history and choose whether to save or share a report.
- **[Backups](docs/DATA_BACKUP.md)** include the diary and saved foods. Photos, models, settings and diagnostics are excluded. You choose the file location. Preview a backup before merging or replacing data. Replacement creates a local recovery copy first.

### Inside Just Cal

The app uses one module. ViewModels expose screen state, repositories handle local data and Kotlin calculates portions with exact decimal arithmetic. The diary works independently of network access and AI models.

| Area | Technology and purpose |
| --- | --- |
| Interface | Jetpack Compose, Material 3 Expressive, variable Roboto Flex and Navigation 3 with independent tab histories |
| State | Hilt for dependency injection, Coroutines and StateFlow for screen updates |
| Storage | Room for diary entries and foods, DataStore for preferences, Kotlin Serialization for JSON |
| Images | CameraX and Photo Picker for input, OpenCV, ONNX Runtime and PP-OCRv5 for OCR, LiteRT-LM for local models |
| Verification | JUnit, Android instrumentation and Compose UI tests, [Android CI](.github/workflows/ci.yml) and [release builds](.github/workflows/release.yml) on GitHub Actions |

[Architecture](docs/ARCHITECTURE.md) · [Design](DESIGN.md) · [Dependency versions](gradle/libs.versions.toml)

### Build and test

Open the project in Android Studio or use JDK 17. Install Android SDK `platforms;android-37.2` and `build-tools;36.0.0`. Run the Gradle Wrapper from the project root.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Debug installs separately with its own diary and needs no release signing key. Instrumented tests require an ARM64 device or emulator. Private photo and large model tests are opt-in. [Project guidelines](AGENTS.md) · [Releases and signing](docs/RELEASING.md)

### What’s next

I want to improve calorie and package weight recognition, make local models more reliable at filling gaps and explore what else a meal photo can tell us. I’m also working toward lower memory use and fewer taps to log food.

### License and credits

© 2026 alexdru and Just Cal contributors. [GPL-3.0-or-later](LICENSE), without warranty. Thanks to the teams behind PaddleOCR, OpenCV, ONNX Runtime, LiteRT-LM and Roboto Flex. See [NOTICE](NOTICE) and [third-party licenses](docs/LICENSING.md). Downloaded and imported models keep their own licenses.

The label in the screenshot is [Wattleseed Nutrition Label](https://commons.wikimedia.org/wiki/File:Wattleseed_Nutrition_Label.png) by Ads695, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Converted to JPEG and scaled for display in the app.

---

<p align="center">
  <a href="#russian"><strong>🇷🇺 Русский</strong></a>
  &nbsp;·&nbsp;
  <a href="#english"><strong>🇬🇧 English</strong></a>
  &nbsp;·&nbsp;
  <a href="#top">↑ Наверх / Back to top</a>
</p>
