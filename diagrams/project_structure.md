# Документация структуры проекта: Figure Scanner

Проект: **Figure Scanner** (Сканер геометрических фигур). Язык: **Java**. Модулей: **1** (`app`). Целевая аудитория: старшеклассники, изучающие Android-разработку и информатику.

---

# ЭТАП 1. Схема файловой структуры

```text
FigureScanner2/                                      # корень проекта Figure Scanner
├── app/                                             # основной модуль Android-приложения
│   ├── keepRules/
│   │   └── rules.keep                               # правила сохранения кода при сборке R8
│   ├── src/
│   │   ├── androidTest/java/zeev/fraiman/figurescanner/
│   │   │   └── ExampleInstrumentedTest.java         # инструментальные UI-тесты на устройстве
│   │   ├── test/java/zeev/fraiman/figurescanner/
│   │   │   └── ExampleUnitTest.java                 # локальные юнит-тесты логики
│   │   └── main/
│   │       ├── AndroidManifest.xml                  # главный манифест приложения и компоненты
│   │       ├── java/zeev/fraiman/figurescanner/     # исходный код приложения на Java
│   │       │   ├── SplashActivity.java              # стартовый экран приветствия (заставка)
│   │       │   ├── MainActivity.java                # главный экран и контроллер UI
│   │       │   ├── DrawingView.java                 # кастомный холст с сеткой и анимацией
│   │       │   ├── ImageProcessor.java              # локальная адаптивная обработка фото
│   │       │   └── GeminiService.java               # сетевой клиент ИИ Google Gemini
│   │       └── res/                                 # ресурсы приложения (макеты, стили)
│   │           ├── drawable/                        # векторная графика и логотип
│   │           │   ├── ic_splash_logo.xml           # логотип для стартового экрана
│   │           │   ├── ic_launcher_background.xml   # задний план иконки
│   │           │   └── ic_launcher_foreground.xml   # передний план иконки
│   │           ├── layout/                          # XML-макеты интерфейсов
│   │           │   ├── activity_splash.xml          # макет стартового экрана заставки
│   │           │   ├── activity_main.xml            # макет главного экрана с холстом
│   │           │   └── dialog_result_bottom_sheet.xml # макет нижней шторки с ответом ИИ
│   │           ├── mipmap-*/                        # растровые иконки приложения (6 папок)
│   │           ├── values/                          # текстовые ресурсы, цвета и темы
│   │           │   ├── strings.xml                  # текстовые строки приложения (English)
│   │           │   ├── colors.xml                   # палитра цветов приложения
│   │           │   └── themes.xml                   # тема оформления приложения (светлая)
│   │           ├── values-night/
│   │           │   └── themes.xml                   # тема оформления приложения (темная)
│   │           └── xml/                             # конфигурационные файлы XML
│   │               ├── file_paths.xml               # пути доступа для FileProvider
│   │               ├── backup_rules.xml             # правила резервного копирования
│   │               └── data_extraction_rules.xml    # правила извлечения данных
│   ├── .gitignore                                   # исключения Git для модуля app
│   └── build.gradle.kts                             # настройки сборки модуля app и зависимости
├── gradle/
│   ├── wrapper/
│   │   ├── gradle-wrapper.jar                       # исполняемый архив обертки Gradle
│   │   └── gradle-wrapper.properties                # версия и настройки Gradle Wrapper
│   └── libs.versions.toml                           # каталог версий зависимостей и плагинов
├── class_descriptions/                              # детальные описания всех классов (EN, RU, HE, AR)
├── documentation/                                   # отченая документация уровня 10/10 (4 языка)
├── diagrams/                                        # визуальные Mermaid-диаграммы архитектуры
├── structure_docs/                                  # руководства по архитектуре на 4 языках
├── .gitignore                                       # корневой файл исключений Git
├── build.gradle.kts                                 # общие настройки сборки проекта
├── gradle.properties                                # параметры производительности сборки
└── settings.gradle.kts                              # глобальные настройки и имя проекта
```

---

# ЭТАП 2. Подробное описание папок и файлов

## 📁 FigureScanner2/ (Корневая папка проекта)

**Назначение папки:** Корневая директория всего Android-проекта. Содержит глобальные конфигурации сборки Gradle, каталог зависимостей, папки с пользовательской документацией и модуль приложения `app/`.

### 📄 build.gradle.kts
- **Назначение:** Корневой скрипт конфигурации Gradle для всего проекта.
- **Содержимое:** Подключает главный Gradle-плагин Android Application (`com.android.application`) без непосредственного применения к корню (`apply false`).
- **Как работает:** Определяет общие версии плагинов для всех подмодулей проекта при запуске сборки.
- **Связи:** Взаимодействует с `settings.gradle.kts`, `gradle/libs.versions.toml` и `app/build.gradle.kts`.

### 📄 settings.gradle.kts
- **Назначение:** Файл глобальных настроек структуры Gradle.
- **Содержимое:** Задает имя проекта (`FigureScanner`), настраивает репозитории зависимостей (`google()`, `mavenCentral()`) и подключает модуль `:app`.
- **Как работает:** Выполняется в первую очередь при инициализации сборки Gradle.
- **Связи:** Связывает корневой проект с модулем `app/`.

### 📄 gradle.properties
- **Назначение:** Конфигурация параметров производительности и памяти виртуальной машины Gradle JVM.
- **Содержимое:** Настройки параллельной сборки, кэширования и выделения памяти JVM.

### 📄 .gitignore
- **Назначение:** Задает список файлов и папок, которые не должны попадать в систему контроля версий Git (служебные каталоги `.gradle/`, `.idea/`, `build/`).

---

## 📁 gradle/ (Папка обертки и каталога версий)

**Назначение папки:** Хранит файлы Gradle Wrapper, обеспечивающие сборку проекта фиксированной версией Gradle без необходимости её ручной установки на ПК, а также централизованный каталог версий библиотек.

### 📄 libs.versions.toml
- **Назначение:** Централизованный каталог версий (Version Catalog) зависимостей и плагинов.
- **Содержимое:** Версии библиотеки Android Gradle Plugin (`agp = 9.4.1`), `appcompat`, `material`, `constraintlayout`, `activity-ktx`, `okhttp = 4.12.0`, `junit`, `espresso`.
- **Как работает:** Позволяет безопасно подключать библиотеки в скриптах `build.gradle.kts` по их псевдонимам (`libs.okhttp`, `libs.material`).
- **Связи:** Ипользуется в `app/build.gradle.kts` и корневом `build.gradle.kts`.

### 📄 gradle-wrapper.properties & gradle-wrapper.jar
- **Назначение:** Настройки и исполняемый код обертки Gradle.
- **Содержимое:** Ссылка на скачивание нужного дистрибутива Gradle и служебный архив.

---

## 📁 app/ (Модуль приложения)

**Назначение папки:** Главный функциональный модуль Android-приложения. Содержит правила оптимизации сборки, исходный код Java, пользовательские XML-макеты и ресурсы.

### 📄 app/build.gradle.kts
- **Назначение:** Конфигурация сборки конкретного модуля `app`.
- **Содержимое:** 
  - `namespace = "zeev.fraiman.figurescanner"`
  - `compileSdk = 35`, `minSdk = 28` (Android 9.0), `targetSdk = 37`
  - Зависимости: `appcompat`, `material`, `constraintlayout`, `activity-ktx`, `okhttp` (для сети).
- **Как работает:** Инструктирует Gradle, как компилировать код Java 11, какие разрешения и библиотеки упаковывать в итоговый APK-файл.
- **Связи:** Использует библиотеки из `gradle/libs.versions.toml`.

### 📄 app/keepRules/rules.keep
- **Назначение:** Правила сохранения имён и классов для оптимизатора кода R8 (ProGuard).
- **Содержимое:** Инструкции по сохранению ключевых классов от удаления и переименования при оптимизации и сжатии кода.

---

## 📁 app/src/main/ (Основной исходный код и ресурсы)

**Назначение папки:** Главный каталог рабочей версии приложения. Содержит файл манифеста `AndroidManifest.xml`, пакет с кодом Java и директорию ресурсов `res/`.

### 📄 AndroidManifest.xml
- **Назначение:** Главный конфигурационный файл Android-приложения.
- **Содержимое:**
  - **Разрешения (`uses-permission`):**
    - `android.permission.INTERNET` — доступ к сети для отправки запросов в ИИ Gemini.
    - `android.permission.CAMERA` — доступ к физической камере устройства для съемки фигур на бумаге.
  - **Аппаратные функции (`uses-feature`):** `android.hardware.camera` (`required="false"`), чтобы приложение устанавливалось и на устройства без камеры.
  - **Компоненты:**
    - `SplashActivity` — с фильтром `android.intent.action.MAIN` и `android.intent.category.LAUNCHER` (стартовый экран).
    - `MainActivity` — главный экран работы с фигурами.
    - `FileProvider` (`androidx.core.content.FileProvider`) — провайдер для безопасного обмена временными файлами фотографий камеры через Uri (`zeev.fraiman.figurescanner.fileprovider`).
  - **Тема и иконка:** `@style/Theme.FigureScanner`, `@mipmap/ic_launcher`.

---

## 📁 app/src/main/java/zeev/fraiman/figurescanner/ (Пакет исходного кода Java)

**Назначение папки:** Содержит весь исполняемый код приложения на языке **Java**. Код организован по событийно-ориентированной схеме без фреймворка MVVM, что упрощает понимание для учащихся.

### 📄 SplashActivity.java
- **Назначение:** Экран приветствия (Splash Screen).
- **Содержимое:** Класс наследует `AppCompatActivity`.
  - Поля: `SPLASH_DELAY_MS = 4000`, `handler`, `transitionRunnable`.
  - Методы: `onCreate()`, `onDestroy()`.
- **Как работает:** При запуске показывает логотип на темном фоне, включат EdgeToEdge и запускает таймер `Handler` на 4 секунды (4000 мс). По истечении времени вызывает `MainActivity` через `Intent` и завершает себя вызовом `finish()`. В `onDestroy()` отменяет незавершенный таймер.
- **Связи:** Использует макет `activity_splash.xml`, запускает `MainActivity.class`.

### 📄 MainActivity.java
- **Назначение:** Главная Activity и центральный контроллер интерфейса.
- **Содержимое:** Класс наследует `AppCompatActivity`.
  - Поля: константы режимов (`MODE_DRAW`, `MODE_CAMERA`, `MODE_GALLERY`), кнопки переключения `btnModeDraw`, `btnModeCamera`, `btnModeGallery`, `drawingView`, `ivPhoto`, `tvImagePlaceholder`, `btnClearCanvas`, карточка счетчиков площади (`tvFullCount`, `tvPartialCount`, `tvTotalArea`), кнопка расчета `btnCalculateArea`, кнопка ИИ `btnRecognize`, панель настроек ключа `layoutSettings`, объекты Bitmaps, `takePictureLauncher`, `galleryLauncher`, `requestPermissionLauncher`, `BottomSheetDialog`, `animationHandler`.
  - Методы: `onCreate()`, `initViews()`, `initBottomSheetDialog()`, `setupListeners()`, `setMode()`, `displayOriginalPhoto()`, `startAreaCalculation()`, `runAreaCalculationAnimation()`, `checkPermissionAndLaunchCamera()`, `launchCamera()`, `recognizeFigure()`, `displayFormattedResult()`, `onDestroy()`.
- **Как работает:**
  1. При старте связывает UI через `findViewById()` и устанавливает режим `MODE_DRAW`.
  2. Управляет переключением между рисованием на холсте, съемкой на камеру и выбором из галереи.
  3. При нажатии «Calculate Area» выполняет локальную адаптивную бинаризацию фото при необходимости, переключает холст и запускает пошаговую 500 мс анимацию с закрашиванием целых (зеленый `🟩`) и частичных (желтый `🟨`) клеток.
  4. При нажатии «Recognize Figure (AI)» отправляет активный Bitmap в `GeminiService` и открывает всплывающую снизу шторку `BottomSheetDialog` с форматированным ответом ИИ.
- **Связи:** Макет `activity_main.xml`, шторка `dialog_result_bottom_sheet.xml`, классы `DrawingView`, `ImageProcessor`, `GeminiService`.

### 📄 DrawingView.java
- **Назначение:** Кастомный элемент интерфейса (`View`) для рисования пальцем, отображения сетки из 20 линий и топологического анализа площади.
- **Содержимое:** Наследует `View`.
  - Вложенные классы: `CellPos` (координаты клетки), `AreaAnalysisResult` (списки целых и частичных клеток).
  - Поля: кисти `drawPaint` (#0F172A), `gridPaint` (#CBD5E1), `fullCellPaint` (#A022C55E), `partialCellPaint` (#A0EAB308), `drawCanvas`, `canvasBitmap`, списки подсвеченных клеток `highlightedFullCells`, `highlightedPartialCells`.
  - Методы: `onSizeChanged()`, `drawGridLines()`, `loadProcessedPhoto()`, `onDraw()`, `onTouchEvent()`, `clearCanvas()`, `addFullCell()`, `addPartialCell()`, `analyzeGridArea()`.
- **Как работает:**
  1. Чертит ровную сетку из 20 горизонтальных линий и квадратных вертикальных клеток.
  2. Записывает жесты пальца в `drawPath` и переносит их на закадровый `canvasBitmap`.
  3. Выполняет топологический волновой алгоритм (Grid BFS Flood Fill): клетки с линией помечаются как **Частичные**, волна с внешних границ определяет внешние клетки, а все клетки, оказавшиеся запертыми внутри кольца частичных клеток, классифицируются как **Целые**!
  4. Анимированно подсвечивает клетки зеленым и желтым цветом в методе `onDraw()`.
- **Связи:** Внедрен в `activity_main.xml`, управляется из `MainActivity`.

### 📄 ImageProcessor.java
- **Назначение:** Вспомогательный класс утилит для быстрой обработки фотографий с камеры и из галереи.
- **Содержимое:** Статический класс.
  - Метод: `binarizeAdaptive(Bitmap src, int targetWidth, int targetHeight)`.
- **Как работает:**
  1. Переводит фотографию в оттенки серого.
  2. Фильтрует сине-голубые заводские линии тетрадных листов (`b > r + 10`).
  3. Строит **Интегральное изображение (Summed Area Table)** для вычисления среднего значения локальной окрестности $25 \times 25$ за константное время $O(1)$.
  4. Применяет **локальную адаптивную бинаризацию**: если пиксель существенно темнее своего окружения, он признается линией рисунка (`#0F172A`), а любые плавные тени и перепады освещения превращаются в чисто белый фон (`#FFFFFF`).
- **Связи:** Вызывается из `MainActivity` при расчете площади на фотографиях.

### 📄 GeminiService.java
- **Назначение:** Сетевой сервис для связи с облачным ИИ Google Gemini.
- **Содержимое:**
  - Вложенный интерфейс: `GeminiCallback` (`onSuccess()`, `onError()`).
  - Поля: `DEFAULT_API_KEY`, `DEFAULT_MODEL = "gemini-3.5-flash"`.
  - Методы: `analyzeFigureImage()`, `bitmapToBase64()`, `resizeBitmap()`, `parseErrorMessage()`.
- **Как работает:**
  1. Выполняет задачу в фоновом потоке через `ExecutorService`.
  2. Уменьшает Bitmap до 1024 px и кодирует его в Base64 JPEG.
  3. Формирует JSON-запрос с английским промптом классификации фигур от треугольника до семиугольника и многоугольника.
  4. Выполняет HTTP POST запрос через `OkHttpClient` к API Gemini (`gemini-3.5-flash`).
  5. Разбирает ответ JSON и передает результат в главный поток UI через `Handler(Looper.getMainLooper())` и `GeminiCallback`.
- **Связи:** Вызывается из `MainActivity`, отправляет запросы к серверу Google Gemini в Интернете.

---

## 📁 app/src/main/res/ (Ресурсы приложения)

**Назначение папки:** Содержит графику, макеты экранов, тексты, цветовые палитры и XML-конфигурации Android.

### 📁 res/layout/ (XML-макеты экранов)
- **`activity_splash.xml`:** Корневой `ConstraintLayout`. Содержит темный фон (`#0F172A`), логотип `ivSplashLogo`, заголовки и круговой индикатор загрузки `ProgressBar`. Относится к `SplashActivity`.
- **`activity_main.xml`:** Корневой `ScrollView` с `ConstraintLayout`. Содержит кнопки переключения 3 режимов (`btnModeDraw`, `btnModeCamera`, `btnModeGallery`), карточку рабочей области (`DrawingView`, `ImageView`, `btnClearCanvas`), панель счетчиков площади (`cardAreaStats`), кнопки действий (`btnCalculateArea`, `btnRecognize`) и раскрывающуюся панель настроек API. Относится к `MainActivity`.
- **`dialog_result_bottom_sheet.xml`:** Вертикальный `LinearLayout`. Содержит индикатор перетаскивания, заголовок, круговой индикатор загрузки `ProgressBar`, прокручиваемый `TextView` ответа ИИ и кнопку закрытия `btnCloseBottomSheet`. Относится к нижней шторке `BottomSheetDialog` в `MainActivity`.

### 📁 res/drawable/ (Графические векторные ресурсы)
- **`ic_splash_logo.xml`:** Векторный логотип приложения с синей карточкой и геометрий треугольника. Используется на стартовом экране.
- **`ic_launcher_background.xml` & `ic_launcher_foreground.xml`:** Векторные слои адаптивной иконки приложения.

### 📁 res/mipmap-*/ (Растровые иконки приложения)
- Группа из 6 папок разных разрешений (`hdpi`, `mdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`, `anydpi`), содержащих варианты стандартной и круглой иконки приложения (`ic_launcher.png`, `ic_launcher_round.png`).

### 📁 res/values/ & res/values-night/ (Значения, тексты и темы)
- **`strings.xml`:** Содержит все текстовые строки интерфейса на английском языке (названия кнопок, подсказки, шаблоны счетчиков).
- **`colors.xml`:** Определяет базовые цвета темы.
- **`themes.xml` (в `values` и `values-night`):** Настраивает стиль Material3 для светлой и темной темы оформления (`Theme.FigureScanner`).

### 📁 res/xml/ (Конфигурационные XML-файлы)
- **`file_paths.xml`:** Определяет доступные кэш-пути (`<cache-path>`) для FileProvider при сохранении временных снимков камеры.
- **`backup_rules.xml` & `data_extraction_rules.xml`:** Стандартные правила Android для облачного резервного копирования данных.

---

## 📁 app/src/src/ (Тесты приложения)

**Назначение папки:** Хранит модульные юнит-тесты и инструментальные тесты.

- **`test/java/.../ExampleUnitTest.java`:** Локальные юнит-тесты JUnit для проверки выполнения на JVM.
- **`androidTest/java/.../ExampleInstrumentedTest.java`:** Инструментальные тесты AndroidJUnit4, запускаемые на реальном устройстве или эмуляторе.

---

## 📁 Вспомогательные папки документации в корне проекта

- **📁 `class_descriptions/`:** Детальные описания всех 5 классов проекта на 4 языках (`en/`, `ru/`, `he/`, `ar/`).
- **📁 `documentation/`:** Сводные отчеты по проекту уровня 10/10 на 4 языках (`README_EN.md`, `README_RU.md`, `README_HE.md`, `README_AR.md`).
- **📁 `diagrams/`:** Визуальные Mermaid-диаграммы архитектуры, процессов работы и алгоритмов обработчиков (`README.md`, `architecture_diagram.md`, `user_workflow_diagram.md`, `image_processing_diagram.md`, `project_structure.md`).
- **📁 `structure_docs/`:** Руководства по архитектуре системы для учащихся на 4 языках (`structure_EN.md`, `structure_RU.md`, `structure_HE.md`, `structure_AR.md`).

*(Примечание: Служебные папки `.gradle/`, `.idea/`, `build/` и файл `local.properties` генерируются Android Studio автоматически и исключены из рассмотрения).*

---

# ЭТАП 3. Итоговая сводка («Общая картина»)

### 1. Архитектура
В проекте использован **событийно-ориентированный (Event-Driven) / процедурный подход на чистом Java** без использования архитектурных паттернов MVVM или MVP.
- **Признаки:** Прямая инициализация и связывание UI через `findViewById()` в `MainActivity`, отсутствие ViewModel, LiveData и DataBinding, прямая передача данных через методы классов и интерфейсы обратного вызова (`GeminiCallback`).
- **Зачем выбpано:** Подход идеально соответствует школьной программе по информатике, делая код максимально прозрачным, наглядным и простым для отладки старшеклассниками.

### 2. Поток работы приложения (User Flow)
1. **Запуск:** `SplashActivity` запускает EdgeToEdge, показывает логотип на 4 секунды и переходит в `MainActivity`.
2. **Выбор режима:** В `MainActivity` пользователь выбирает один из 3 режимов (`✏️ Draw`, `📷 Camera`, `🖼️ Gallery`).
3. **Ввод фигуры:**
   - В режиме `Draw` пользователь рисует пальцем на сетке `DrawingView`.
   - В режиме `Camera` пользователь делает фото на камеру через `FileProvider`.
   - В режиме `Gallery` пользователь выбирает фото из памяти устройства.
4. **Расчет площади («Calculate Area»):**
   - Для фото `ImageProcessor.binarizeAdaptive()` с помощью Интегрального изображения за 15 мс устраняет тени и синие клетки тетрадей, накладывая контур на холст `DrawingView`.
   - `DrawingView.analyzeGridArea()` выполняет топологический волновой алгоритм (Grid BFS Flood Fill), разделяя клетки на **Целые** (`🟩`) и **Частичные** (`🟨`).
   - `MainActivity` запускает пошаговый таймер `Handler` (500 мс на клетку) с динамическим обновлением счетчиков на экране.
5. **Распознавание фигуры ИИ («Recognize Figure (AI)»):**
   - `MainActivity` передает контур в `GeminiService.analyzeFigureImage()`.
   - `GeminiService` уменьшает изображение, кодирует в Base64 и отправляет HTTP POST запрос в Google Gemini REST API (`gemini-3.5-flash`) в фоновом потоке `ExecutorService`.
   - `MainActivity` открывает всплывающую шторку `BottomSheetDialog` и выводит отформатированный ответ ИИ с классификацией фигуры.

### 3. Используемые технологии и библиотеки
- **Язык:** Java 11
- **Android SDK:** `minSdk = 28` (Android 9.0), `targetSdk = 37`, `compileSdk = 35`
- **UI & Layouts:** Material Components 3 (`MaterialButton`, `MaterialCardView`, `BottomSheetDialog`), ConstraintLayout, Custom View (`DrawingView`).
- **Сетевое взаимодействие:** OkHttp3 (`4.12.0`), `org.json` (встроенный парсер JSON).
- **Облачный ИИ:** Google Gemini REST API (`gemini-3.5-flash`).
- **Асинхронность:** `ExecutorService` (однопоточный фоновый) + `Handler(Looper.getMainLooper())`.
- **Безопасная передача файлов:** `FileProvider`.

### 4. Замечания и особенности реализации
1. **API-ключ в коде:** В `GeminiService.java` задан константный API-ключ по умолчанию. Пользователь также может ввести свой ключ во встроенной панели настроек в UI.
2. **Локальная адаптивная обработка теней:** Использование Integral Image (Summed Area Table) в `ImageProcessor` вычисляет локальное среднее $25 \times 25$ за константное время $O(1)$, что полностью решает проблему затененных краев на фото.
3. **Топологический расчет площади:** Волновой алгоритм `analyzeGridArea()` работает на уровне клеток сетки (не пикселей), благодаря чему запертые внутри контура клетки всегда безошибочно классифицируются как **Целые**.
4. **Безопасная отмена таймеров:** В `onDestroy()` для обоих Activity сбрасываются все запущенные задачи `Handler.removeCallbacks()`, что гарантирует отсутствие утечек памяти при закрытии экрана.
