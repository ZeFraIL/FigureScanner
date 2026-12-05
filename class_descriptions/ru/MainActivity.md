# Описание класса: MainActivity

---

## 1. Общая информация
- **Имя класса:** `MainActivity`
- **Тип:** Android Activity (Главный экран управления)
- **Роль в приложении:** Главный контроллер интерфейса и логики. Управляет переключением режимов (Draw, Camera, Gallery), обработкой снимков камеры и галереи, 500-миллисекундным таймером анимации площади и вызовом всплывающей шторки с ответом ИИ.
- **Взаимодействие с другими компонентами:**
  - Управляет холстом `DrawingView`.
  - Вызывает `ImageProcessor` для бинаризации фото.
  - Вызывает `GeminiService` для отправки картинок в Gemini AI.
  - Выводит результаты в `BottomSheetDialog`.

---

## 2. Переменные (поля класса)

| Имя | Тип | Назначение | Где используется |
|------|------|------------|------------------|
| `MODE_DRAW`, `MODE_CAMERA`, `MODE_GALLERY` | `int` (константы) | Идентификаторы режимов (`0`, `1`, `2`). | В `setMode()` и обработке событий. |
| `currentMode` | `int` | Активный режим (`MODE_DRAW` по умолчанию). | В логике режимов, расчете площади и распознавании. |
| `btnModeDraw`, `btnModeCamera`, `btnModeGallery` | `MaterialButton` | Кнопки переключения режимов. | В `initViews()`, `setupListeners()`, `updateModeButtonStyles()`. |
| `drawingView` | `DrawingView` | Интерактивный холст с сеткой. | В `initViews()`, расчете площади, загрузке фото. |
| `ivPhoto` | `ImageView` | Контейнер предпросмотра оригинальных фото. | В `initViews()`, `displayOriginalPhoto()`, переключении режимов. |
| `tvImagePlaceholder` | `TextView` | Текст-подсказка, если холст пуст. | В `setMode()`, отображении фото. |
| `btnClearCanvas` | `MaterialButton` | Кнопка очистки холста. | В `setupListeners()`, очистке холста. |
| `cardAreaStats`, `tvFullCount`, `tvPartialCount`, `tvTotalArea` | `CardView`, `TextView` | Панель счетчиков площади. | В `resetAreaCounters()`, `runAreaCalculationAnimation()`. |
| `tvSettingsToggle`, `layoutSettings`, `etApiKey`, `etModelName` | `TextView`, `LinearLayout`, `EditText` | Раскрывающаяся панель настроек API. | В `initViews()`, `setupListeners()`, `recognizeFigure()`. |
| `cameraBitmap`, `galleryBitmap` | `Bitmap` | Буферы снимков камеры и галереи. | При съемке, переключении режимов, распознавании. |
| `photoUri` | `Uri` | Временный Uri FileProvider для съемки фото. | В `launchCamera()`, `takePictureLauncher`. |
| `resultBottomSheetDialog`, `pbBottomSheet`, `tvBottomSheetResult`, `btnBottomSheetClose` | `BottomSheetDialog`, `ProgressBar`, `TextView`, `Button` | Нижняя всплывающая шторка вывода результатов ИИ. | В `initBottomSheetDialog()`, `recognizeFigure()`. |
| `animationHandler`, `animationRunnable` | `Handler`, `Runnable` | Таймер 500 мс пошаговой анимации клеток площади. | В `stopAreaAnimation()`, `runAreaCalculationAnimation()`. |
| `takePictureLauncher` | `ActivityResultLauncher<Uri>` | Лаунчер съемки фото на камеру. | В `launchCamera()`, обрабатывает результат фото. |
| `requestPermissionLauncher` | `ActivityResultLauncher<String>` | Лаунчер запроса разрешения CAMERA. | В `checkPermissionAndLaunchCamera()`. |
| `galleryLauncher` | `ActivityResultLauncher<String>` | Лаунчер выбора фото из галереи. | В `setupListeners()`, обрабатывает результат галереи. |

---

## 3. Методы класса

### Имя метода: `onCreate`
- **Тип метода:** `protected`
- **Параметры:** `Bundle savedInstanceState`.
- **Логика:** Включает EdgeToEdge, загружает `activity_main.xml`, настраивает отступы, вызывает `initViews()`, `setupListeners()` и устанавливает режим `setMode(MODE_DRAW)`.

### Имя метода: `initViews`
- **Тип метода:** `private`
- **Логика:** Связывает элементы UI через `findViewById()`, устанавливает ключи по умолчанию и инициализирует `BottomSheetDialog`.

### Имя метода: `initBottomSheetDialog`
- **Тип метода:** `private`
- **Логика:** Загружает `dialog_result_bottom_sheet.xml`, создает `BottomSheetDialog`, связывает ProgressBar, TextView и кнопку закрытия.

### Имя метода: `setupListeners`
- **Тип метода:** `private`
- **Логика:** Подключает слушатели кликов к кнопкам режимов, очистки, настроек, расчета площади и распознавания ИИ.

### Имя метода: `setMode`
- **Тип метода:** `private`
- **Параметры:** `int mode`.
- **Логика:** Останавливает анимацию, обновляет стили кнопок режимов, показывает/скрывает холст или фото в зависимости от `mode`.

### Имя метода: `displayOriginalPhoto`
- **Тип метода:** `private`
- **Параметры:** `Bitmap rawBitmap`.
- **Логика:** Отображает оригинальное цветное фото в `ivPhoto`, скрывая подсказку и холст.

### Имя метода: `startAreaCalculation`
- **Тип метода:** `private`
- **Логика:**
  - В `MODE_DRAW`: проверяет рисунок и запускает `runAreaCalculationAnimation()`.
  - В `MODE_CAMERA` / `MODE_GALLERY`: выполняет `ImageProcessor.binarizeAdaptive()` в фоновом режиме, загружает контур в `drawingView` и запускает `runAreaCalculationAnimation()`.

### Имя метода: `runAreaCalculationAnimation`
- **Тип метода:** `private`
- **Логика:**
  1. Останавливает прошлую анимацию и сбрасывает счетчики.
  2. Вызывает `drawingView.analyzeGridArea()` для получения `fullCells` и `partialCells`.
  3. Передает `animationRunnable` в `animationHandler`:
     - Каждые 500 мс добавляет 1 **Целую клетку** (Зеленую) и обновляет `tvFullCount`.
     - Затем добавляет 1 **Частичную клетку** (Желтую) каждые 500 мс и обновляет `tvPartialCount`.
     - Вычисляет общую площадь: $Area = Целые + \frac{Частичные}{2}$ и выводит результат в `tvTotalArea`.

### Имя метода: `recognizeFigure`
- **Тип метода:** `private`
- **Логика:** Берет активный Bitmap, открывает `BottomSheetDialog` с индикатором загрузки, берет API-ключ и имя модели и вызывает `GeminiService.analyzeFigureImage()`. При успехе/ошибке обновляет `tvBottomSheetResult` форматированным текстом.

### Имя метода: `checkPermissionAndLaunchCamera` и `launchCamera`
- **Тип метода:** `private`
- **Логика:** Проверяет разрешение `CAMERA`. Если да — создает временный файл в `getCacheDir()`, берет Uri FileProvider и запускает `takePictureLauncher`.

---

## 4. Жизненный цикл
- **`onCreate()`:** Инициализирует элементы UI, слушатели и нижнюю шторку.
- **`onDestroy()`:** Вызывает `stopAreaAnimation()` для отмены запущенных таймеров Handler и предотвращения утечек памяти.

---

## 5. Взаимодействие с интерфейсом (UI)
- Кнопки режимов (`btnModeDraw`, `btnModeCamera`, `btnModeGallery`).
- Холст (`DrawingView`) и фото-превью (`ImageView`).
- Кнопка очистки (`btnClearCanvas`).
- Панель счетчиков площади (`tvFullCount`, `tvPartialCount`, `tvTotalArea`).
- Главные кнопки (`btnCalculateArea`, `btnRecognize`).
- Шторка `BottomSheetDialog`.

---

## 6. Взаимодействие с другими компонентами
- Камера через `ActivityResultContracts.TakePicture()`.
- Галерея через `ActivityResultContracts.GetContent()`.
- Интеграция с `ImageProcessor` для бинаризации и `GeminiService` для ИИ.

---

## 7. Общая логика класса
`MainActivity` работает как дирижер оркестра: направляет ввод пользователя (Рисование, Камера, Галерея) на рабочую область, управляет анимацией площади, обрабатывает фото и общается с Gemini AI.

---

## 8. Объяснение простыми словами
Представьте `MainActivity` как **режиссера фильма**:
1. Когда вы нажимаете кнопку (Draw, Camera, Gallery), режиссер меняет декорации на сцене.
2. Когда вы нажимаете "Calculate Area", режиссер запускает секундомер на 500 мс, давая команду чертежной доске зажигать по одной зеленой клетке, затем желтой, параллельно обновляя счет на табло!
3. Когда вы нажимаете "Recognize Figure", режиссер отправляет кадр профессору ИИ, открывает всплывающее окошко ("Bottom Sheet") и показывает вам ответ!
