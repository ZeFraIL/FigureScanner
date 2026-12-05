# Architecture Overview: Figure Scanner

Welcome to the architecture guide for **Figure Scanner**! This document explains how the application is organized and how its components work together.

---

## 1. Big Picture

**Figure Scanner** is an educational Android application designed for learning geometry and mobile programming. It allows students to draw geometric shapes on an interactive grid canvas, capture photos of figures drawn on paper, or select images from the gallery. The app step-by-step calculates the figure's area in grid cells with a 500 ms animation and sends the drawing to Google's Gemini AI to identify the shape (from triangles to heptagons or general polygons).

### Real-Life Analogy: A Math Workshop
Think of this project as a **Math Workshop**:
* **The Showroom (Activities & Layouts):** Displays buttons, titles, and controls to the user.
* **The Workbench (DrawingView):** The interactive grid paper where students draw or view figures.
* **The Assistant (ImageProcessor & GeminiService):** Cleans up camera shadows and communicates with the AI expert in the cloud.

Separating code into these parts keeps the project clean, organized, and easy to maintain!

---

## 2. Folders and Files Overview

All main Java source files are located in `zeev.fraiman.figurescanner`:

* **`SplashActivity.java` (Welcome Screen):**
  Displays the app logo and title on launch for 4 seconds before transitioning to the main screen.
* **`MainActivity.java` (Main Control Center):**
  Manages user interactions, mode switching (Draw, Camera, Gallery), button clicks, timer animations, and displays AI results in a bottom sheet.
* **`DrawingView.java` (Interactive Grid Canvas):**
  A custom View component that draws a 20-line grid, captures finger touches, performs topological area analysis, and highlights full and partial cells.
* **`ImageProcessor.java` (Image Processing Utility):**
  Applies adaptive local thresholding to photos from the camera or gallery, removing paper shadows and isolating high-contrast figure outlines.
* **`GeminiService.java` (Cloud AI Network Service):**
  Sends figure images to the Gemini AI REST API (`gemini-3.5-flash`) in a background thread and parses the response.
* **`res/layout/` (User Interface Layouts):**
  XML files defining screen arrangements (`activity_splash.xml`, `activity_main.xml`, `dialog_result_bottom_sheet.xml`).
* **`res/values/strings.xml` (Text Resources):**
  Contains all user-facing text strings in English.

---

## 3. Component Connections & Interactions

### Flow 1: Step-by-Step Area Calculation Animation
```text
User Taps "Calculate Area"
   │
   ▼
[MainActivity.java]  ──▶  Calls analyzeGridArea() on [DrawingView.java]
   │                                   │
   │                                   ▼
   │                         Performs Grid Topological Flood Fill
   │                                   │
   │  ◀────────────────────────────────┘ Returns Full & Partial cells
   │
   ▼
[MainActivity.java]  ──▶  Schedules Handler Runnable (500 ms delay)
   │                                   │
   ▼                                   ▼
Updates counters on screen   Calls addFullCell() & addPartialCell()
🟩 Full: N                   Highlights cells Green & Yellow on Canvas!
🟨 Partial: M
```

### Flow 2: AI Shape Recognition
```text
User Taps "Recognize Figure (AI)"
   │
   ▼
[MainActivity.java]  ──▶  Extracts Bitmap from [DrawingView.java]
   │
   ▼
Displays Bottom Sheet Dialog with Loading Spinner
   │
   ▼
[GeminiService.java]  ──▶  Encodes Bitmap to Base64 & sends HTTP POST to Gemini API
   │
   ▼
Receives JSON Response from Gemini AI
   │
   ▼
[MainActivity.java]  ──▶  Updates Bottom Sheet with formatted AI Answer!
```

---

## 4. Code Example Walkthrough

### Scenario: Calculating Area on the Grid Canvas

1. **User Action:** The user taps the **"Calculate Area"** button in `MainActivity.java`.
2. **Triggering Analysis:** `MainActivity.java` calls `drawingView.analyzeGridArea()`:

```java
private void startAreaCalculation() {
    DrawingView.AreaAnalysisResult result = drawingView.analyzeGridArea();
    runAreaCalculationAnimation();
}
```

3. **Topological Cell Classification:** In `DrawingView.java`, `analyzeGridArea()` classifies cells containing strokes as **Partial Cells**, runs a grid-level BFS from the outer borders, and marks trapped interior cells as **Full Cells**:

```java
public AreaAnalysisResult analyzeGridArea() {
    // 1. Identify Partial Cells (cells containing stroke pixels)
    // 2. Perform Grid BFS Flood Fill from outer edges
    // 3. Trapped interior cells -> Full Cells
    return new AreaAnalysisResult(fullCells, partialCells);
}
```

4. **500 ms Animation:** `MainActivity.java` uses a `Handler` to add cells one by one every 500 ms:

```java
animationRunnable = new Runnable() {
    @Override
    public void run() {
        if (fullIndex < result.fullCells.size()) {
            drawingView.addFullCell(result.fullCells.get(fullIndex++));
            animationHandler.postDelayed(this, 500);
        } else if (partialIndex < result.partialCells.size()) {
            drawingView.addPartialCell(result.partialCells.get(partialIndex++));
            animationHandler.postDelayed(this, 500);
        }
    }
};
```

---

## 5. Glossary of Terms

1. **Activity:** A single screen in an Android app where users interact with the UI.
2. **View:** A UI building block, such as a button, text label, or custom drawing surface.
3. **Bitmap:** A digital image stored as a grid of pixel colors.
4. **Flood Fill:** A graph traversal algorithm used to determine connected regions in a grid or matrix.
5. **Handler:** An Android mechanism used to schedule actions or run code after a time delay.
6. **API (Application Programming Interface):** A set of rules that enables our app to communicate with cloud services like Gemini AI.
7. **Bottom Sheet:** An interactive panel that slides up from the bottom of the screen to present details.
