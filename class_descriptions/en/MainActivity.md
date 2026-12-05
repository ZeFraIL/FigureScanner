# Class Description: MainActivity

---

## 1. General Information
- **Class Name:** `MainActivity`
- **Type:** Android Activity (Primary Control Center Screen)
- **Role in Application:** Serves as the primary user interface and application controller. It manages mode switches (Draw, Camera, Gallery), button clicks, photo capture/picker results, 500 ms step-by-step area animation timer, and bottom sheet AI display.
- **Interaction with Other Components:**
  - Manages `DrawingView` canvas.
  - Calls `ImageProcessor` to binarize photos.
  - Calls `GeminiService` to send images to Gemini AI.
  - Displays results inside `BottomSheetDialog`.

---

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where Used |
|------|------|---------|------------|
| `MODE_DRAW`, `MODE_CAMERA`, `MODE_GALLERY` | `int` (static constants) | Mode identifiers (`0`, `1`, `2`). | In `setMode()` and event handling. |
| `currentMode` | `int` | Stores currently active mode (`MODE_DRAW` by default). | In mode logic, area calculation, recognition. |
| `btnModeDraw`, `btnModeCamera`, `btnModeGallery` | `MaterialButton` | Mode selector buttons. | In `initViews()`, `setupListeners()`, `updateModeButtonStyles()`. |
| `drawingView` | `DrawingView` | Interactive grid drawing canvas. | In `initViews()`, area calculation, photo loading. |
| `ivPhoto` | `ImageView` | Photo preview container for Camera/Gallery modes. | In `initViews()`, `displayOriginalPhoto()`, mode switching. |
| `tvImagePlaceholder` | `TextView` | Placeholder message shown when workspace is empty. | In `setMode()`, photo display. |
| `btnClearCanvas` | `MaterialButton` | Floating canvas clear button. | In `setupListeners()`, canvas clearing. |
| `cardAreaStats`, `tvFullCount`, `tvPartialCount`, `tvTotalArea` | `CardView`, `TextView` | Area calculation live counters panel. | In `resetAreaCounters()`, `runAreaCalculationAnimation()`. |
| `tvSettingsToggle`, `layoutSettings`, `etApiKey`, `etModelName` | `TextView`, `LinearLayout`, `EditText` | Expandable API key/model settings panel. | In `initViews()`, `setupListeners()`, `recognizeFigure()`. |
| `cameraBitmap`, `galleryBitmap` | `Bitmap` | Memory buffers holding camera photo and gallery image. | In photo capture, mode switching, recognition. |
| `photoUri` | `Uri` | Temporary FileProvider Uri for camera photo capture. | In `launchCamera()`, `takePictureLauncher`. |
| `resultBottomSheetDialog`, `pbBottomSheet`, `tvBottomSheetResult`, `btnBottomSheetClose` | `BottomSheetDialog`, `ProgressBar`, `TextView`, `Button` | Bottom sheet UI for displaying AI recognition results. | In `initBottomSheetDialog()`, `recognizeFigure()`. |
| `animationHandler`, `animationRunnable` | `Handler`, `Runnable` | Timer handler for 500 ms step-by-step area cell animation. | In `stopAreaAnimation()`, `runAreaCalculationAnimation()`. |
| `takePictureLauncher` | `ActivityResultLauncher<Uri>` | Launcher for camera photo capture intent. | In `launchCamera()`, handles photo result. |
| `requestPermissionLauncher` | `ActivityResultLauncher<String>` | Launcher for requesting CAMERA runtime permission. | In `checkPermissionAndLaunchCamera()`. |
| `galleryLauncher` | `ActivityResultLauncher<String>` | Launcher for gallery image picker contract (`GetContent`). | In `setupListeners()`, handles gallery result. |

---

## 3. Class Methods

### Method Name: `onCreate`
- **Type:** `protected`
- **Return Value:** `void`
- **Parameters:** `Bundle savedInstanceState`.
- **Logic:** Enables edge-to-edge layout, inflates `activity_main.xml`, sets window insets padding, calls `initViews()`, `setupListeners()`, and sets default mode `setMode(MODE_DRAW)`.

### Method Name: `initViews`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:** Connects layout views via `findViewById()`, sets default API key/model text, and initializes `BottomSheetDialog`.

### Method Name: `initBottomSheetDialog`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:** Inflates `dialog_result_bottom_sheet.xml`, creates `BottomSheetDialog`, binds progress bar, text view, and close button.

### Method Name: `setupListeners`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:** Attaches click listeners to mode buttons, clear button, settings toggle, calculate area button, and recognize button.

### Method Name: `setMode`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** `int mode`.
- **Logic:** Stops active animation, updates mode button highlight styles, shows/hides canvas or photo preview according to `mode`.

### Method Name: `displayOriginalPhoto`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** `Bitmap rawBitmap`.
- **Logic:** Displays the raw, unbinarized photo in `ivPhoto`, hiding placeholder and canvas.

### Method Name: `startAreaCalculation`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:**
  - If in `MODE_DRAW`: validates drawing and calls `runAreaCalculationAnimation()`.
  - If in `MODE_CAMERA` or `MODE_GALLERY`: calls `ImageProcessor.binarizeAdaptive()` in background, loads processed contour into `drawingView`, and invokes `runAreaCalculationAnimation()`.

### Method Name: `runAreaCalculationAnimation`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:**
  1. Stops running animation and resets counters.
  2. Calls `drawingView.analyzeGridArea()` to get `fullCells` and `partialCells`.
  3. Posts delayed `animationRunnable` to `animationHandler`:
     - Every 500 ms, adds 1 **Full Cell** (Green) and updates `tvFullCount`.
     - Once all full cells are filled, adds 1 **Partial Cell** (Yellow) every 500 ms and updates `tvPartialCount`.
     - Computes final area: $Area = Full + \frac{Partial}{2}$ and displays total in `tvTotalArea`.

### Method Name: `recognizeFigure`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:** Gets active Bitmap, displays `BottomSheetDialog` with loading spinner, extracts API key and model name, and calls `GeminiService.analyzeFigureImage()`. On success/error, updates `tvBottomSheetResult` with formatted HTML text.

### Method Name: `checkPermissionAndLaunchCamera` & `launchCamera`
- **Type:** `private`
- **Return Value:** `void`.
- **Logic:** Checks `Manifest.permission.CAMERA`. If granted, creates temporary file in `getCacheDir()`, obtains FileProvider Uri, and launches `takePictureLauncher`.

---

## 4. Lifecycle
- **`onCreate()`:** Initializes UI views, listeners, default settings, and bottom sheet.
- **`onDestroy()`:** Calls `stopAreaAnimation()` to clear pending Handler callbacks and prevent memory leaks.

---

## 5. Interface Interaction (UI)
- Mode Buttons (`btnModeDraw`, `btnModeCamera`, `btnModeGallery`).
- Canvas Workspace (`DrawingView`) and Photo Preview (`ImageView`).
- Clear Button (`btnClearCanvas`).
- Area Stats Card (`tvFullCount`, `tvPartialCount`, `tvTotalArea`).
- Primary Buttons (`btnCalculateArea`, `btnRecognize`).
- Bottom Sheet Dialog (`dialog_result_bottom_sheet.xml`).

---

## 6. Interaction with Other Components
- Launches Camera via `ActivityResultContracts.TakePicture()`.
- Launches Gallery via `ActivityResultContracts.GetContent()`.
- Integrates with `ImageProcessor` for binarization and `GeminiService` for AI recognition.

---

## 7. Overall Class Logic
`MainActivity` acts as the conductor of an orchestra. It routes user inputs (Draw, Camera, Gallery) to the workspace, manages area calculation animations, processes images, and communicates with Gemini AI.

---

## 8. Explanation in Simple Words
Think of `MainActivity` as the **director of a movie**:
1. When you tap a button (Draw, Camera, Gallery), the director changes the stage scenery.
2. When you tap "Calculate Area", the director starts a 500ms stopwatch, telling the drawing board to light up one green cell at a time, then yellow cells, while updating scoreboards on screen!
3. When you tap "Recognize Figure", the director sends the picture to the AI professor, opens a popup window ("Bottom Sheet"), and shows you the AI's explanation!
