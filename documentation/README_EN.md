# 📱 Android App Documentation: Figure Scanner

---

## 🧾 General Information
- **Project Name:** Figure Scanner
- **Author(s):** Zeev Fraiman & High School Students
- **Date:** February 2025
- **Language:** Java
- **Development Environment:** Android Studio (2026.1.4 / Ladybug)
- **Android Version:** `minSdk = 28` (Android 9.0) / `targetSdk = 37`

---

## 🎯 Project Goal
- **Problem Solved:** Connects geometry education with mobile software development and artificial intelligence. It solves the difficulty students face when trying to visualize polygon area calculations using grid cell methods, while offering hands-on experience with Android Java and AI APIs.
- **Why Important:** Combines mathematics (geometry, grid cell area formula $Area = Full + \frac{Partial}{2}$) and computer science (image binarization, graph flood fill algorithms, REST API network calls).
- **Target Audience:** High school students, geometry teachers, and introductory Android development learners.

---

## 📌 App Requirements

### Functional Requirements
1. **Welcome Screen (Splash):** Displays a 4-second animated welcome screen with the app logo and title before loading the main screen.
2. **Three Input Modes:**
   - **`✏️ Draw`:** Freehand drawing on an interactive 20-line grid canvas with an "Clear" button.
   - **`📷 Camera`:** Captures photos of figures drawn on paper using system camera and `FileProvider`.
   - **`🖼️ Gallery`:** Picks images from device gallery storage.
3. **Adaptive Image Processing:** Automatically converts paper photos into clean, high-contrast line drawings using Integral Image Local Adaptive Thresholding, removing paper shadows and factory-printed grid lines.
4. **Interactive Area Calculation:**
   - Runs a 2D topological grid flood fill to classify interior cells as **Full Cells** and border cells as **Partial Cells**.
   - Animates cell filling step-by-step with a 500 ms delay: Full cells fill **Green** (`🟩`), Partial cells fill **Yellow** (`🟨`).
   - Updates live counters for Full and Partial cells, then computes the total area: $Area = Full + \frac{Partial}{2}$.
5. **AI Shape Recognition (Gemini AI):**
   - Sends the cleaned figure bitmap to Google's Gemini AI (`gemini-3.5-flash`) via REST API.
   - Classifies shapes according to strict rules: Triangles (3), Quadrangles (4), Pentagons (5), Hexagons (6), Heptagons (7), and general Polygons (8+).
   - Displays the result in an interactive Bottom Sheet panel.
6. **API Settings:** Expandable panel allowing users to inspect or customize the Gemini API key and model name.

### Non-Functional Requirements
- **Performance:** Local image binarization runs in under 15 milliseconds using Integral Image $O(1)$ calculations.
- **Usability:** Intuitive, clean interface designed specifically for classroom instruction.
- **Reliability:** Smooth UI thread execution with zero ANRs (Application Not Responding) through `ExecutorService` and `Handler`.

---

## 🧠 Overall Architecture
- **Chosen Approach:** Event-Driven / Procedural Java (No MVVM).
- **Why Chosen:** Aligns directly with high school computer science curricula, avoiding unnecessary boilerplate frameworks like ViewModel, LiveData, or Coroutines, while keeping code direct, readable, and easy to debug.
- **Main System Components:**
  - `SplashActivity`: Startup screen.
  - `MainActivity`: UI controller and event handler.
  - `DrawingView`: Custom View for user touches, grid rendering, and topological flood fill.
  - `ImageProcessor`: Image processing utility for local adaptive thresholding.
  - `GeminiService`: Asynchronous HTTP network client for Google Gemini REST API.

---

## 🧩 System Flow & Component Diagram

```text
[SplashActivity] (4s Timer)
       │
       ▼
[MainActivity]  ◄────▶  [DrawingView] (Custom Canvas & Grid)
   │     │                    │
   │     ├────────┐           ▼
   │     │        │     [ImageProcessor] (Local Adaptive Binarization)
   ▼     ▼        ▼
[Camera] [Gallery] [Area Calculation Animation] (500 ms Handler Steps)
   │
   ▼
[GeminiService]  ──▶  [Google Gemini REST API (gemini-3.5-flash)]
   │
   ▼
[BottomSheetDialog] (Formats and Displays AI Recognition Result)
```

---

## 🧩 Detailed Class Descriptions

### 📌 Class: `SplashActivity`
- **Role:** Launch screen handler.
- **Responsibility:** Displays logo and title for 4 seconds, then transitions to `MainActivity` and finishes.
- **Main Methods:** `onCreate()` — sets up layout and schedules delayed transition with `Handler.postDelayed(..., 4000)`.

### 📌 Class: `MainActivity`
- **Role:** Primary Activity and UI controller.
- **Responsibility:** Manages mode buttons (Draw, Camera, Gallery), launches camera/gallery intents, handles `BottomSheetDialog` display, and coordinates 500 ms area animation timer.
- **Main Methods:** `onCreate()`, `initViews()`, `setupListeners()`, `setMode()`, `startAreaCalculation()`, `recognizeFigure()`.

### 📌 Class: `DrawingView`
- **Role:** Custom View for drawing and topological grid analysis.
- **Responsibility:** Renders 20-line grid, captures touch gestures (`onTouchEvent`), draws green/yellow cell highlights, and performs grid topological flood fill (`analyzeGridArea()`).
- **Main Methods:** `onDraw()`, `onTouchEvent()`, `clearCanvas()`, `loadProcessedPhoto()`, `analyzeGridArea()`.

### 📌 Class: `ImageProcessor`
- **Role:** Image binarization utility.
- **Responsibility:** Converts raw photos into clean line drawings using Integral Image Local Adaptive Thresholding, removing paper shadows and blue notebook grid lines.
- **Main Method:** `binarizeAdaptive(Bitmap src, int width, int height)`.

### 📌 Class: `GeminiService`
- **Role:** Async network manager for Gemini AI.
- **Responsibility:** Encodes Bitmap to Base64 JPEG, constructs JSON payload, sends HTTP POST request via OkHttp3, parses JSON response, and posts results back to UI thread via callback.
- **Main Method:** `analyzeFigureImage(Bitmap, apiKey, modelName, callback)`.

---

## 🔄 App Workflow Diagram

```text
User Sequence:
1. App Launch -> SplashActivity (4s) -> MainActivity
2. Select Mode:
   a. Draw -> Touch canvas in DrawingView
   b. Camera -> Capture photo -> Display original -> Process
   c. Gallery -> Select image -> Display original -> Process
3. Click "Calculate Area":
   - DrawingView identifies Full & Partial cells
   - Green cells animate 1-by-1 (500ms)
   - Yellow cells animate 1-by-1 (500ms)
   - Total Area displayed
4. Click "Recognize Figure (AI)":
   - GeminiService sends request to Gemini API
   - Bottom Sheet slides up showing AI classification
```

---

## 🎨 UI/UX Analysis
- **Simplicity:** Clean 3-button mode switcher at the top.
- **Visual Feedback:** Live counter badges (`🟩 Full`, `🟨 Partial`, `📐 Area`) update dynamically during 500 ms cell animation.
- **Space Saving:** Recognition results are displayed in a Bottom Sheet, keeping the main workspace uncluttered.

---

## ⚙️ Working with Threads
- **Background Execution:** `Executors.newSingleThreadExecutor()` handles network requests in `GeminiService` to prevent UI freezing (ANR).
- **UI Thread Updates:** `Handler(Looper.getMainLooper())` is used to post AI results back to the main thread and drive the 500 ms step-by-step area animation.

---

## 💾 Working with Data
- **In-Memory Bitmaps:** Drawings and photos are managed as `Bitmap` instances in RAM.
- **Cache Storage:** Temporary camera photo files are saved in `getCacheDir()` and accessed securely via `FileProvider`.

---

## 🌐 Working with the Network
- **OkHttp3 Library:** Executes HTTP POST requests to `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent`.
- **Error Handling:** Catches connection timeouts, 4xx/5xx HTTP codes, and returns user-friendly error messages in the Bottom Sheet.

---

## 🔐 Security
- **API Key Protection:** Key is stored as a default constant and can be updated at runtime in the UI settings panel.
- **FileProvider:** Secure file URI sharing for camera capture without granting broad storage permissions.

---

## 🧪 Testing
- **Unit Testing:** `ExampleUnitTest.java` verifies core math logic.
- **Instrumented Testing:** `ExampleInstrumentedTest.java` checks Android context initialization.
- **Manual QA:** Tested with drawn triangles, quadrangles, pentagons, hexagons, heptagons, and photos on paper under various lighting conditions.

---

## 🐞 Error Handling
- **No Image/Drawing Error:** Toast warning if user attempts recognition on an empty canvas.
- **Network Failure:** Friendly error message displayed inside the Bottom Sheet with retry capability.
- **Unclosed Shape Warning:** Toast notification prompting the user to draw a closed figure if area calculation finds zero enclosed cells.

---

## ⚡ Performance
- **Integral Image SAT (Summed Area Table):** Computes 25x25 local box averages in $O(1)$ time.
- **Bitmap Resizing:** Images are scaled down to $1024 \times 1024$ max dimension before Base64 encoding to minimize network payload (~150 KB).

---

## 🚀 Extension Possibilities
- **Perimeter Calculation:** Measure shape perimeter in grid units.
- **3D Shape Modes:** Extend AI recognition to 3D geometric solids (cubes, pyramids, spheres).
- **Export Reports:** Allow saving geometry exercise results as PDF reports for classroom submission.
