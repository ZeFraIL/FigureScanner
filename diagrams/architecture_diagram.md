# Architecture & Component Diagram

This document illustrates the class structure and component interactions in **Figure Scanner**.

---

## Class Dependency Diagram

```mermaid
classDiagram
    class SplashActivity {
        -long SPLASH_DELAY_MS
        -Handler handler
        -Runnable transitionRunnable
        #onCreate(Bundle)
        #onDestroy()
    }

    class MainActivity {
        -int currentMode
        -DrawingView drawingView
        -ImageView ivPhoto
        -CardView cardAreaStats
        -BottomSheetDialog resultBottomSheetDialog
        -Handler animationHandler
        #onCreate(Bundle)
        -setMode(int)
        -startAreaCalculation()
        -runAreaCalculationAnimation()
        -recognizeFigure()
    }

    class DrawingView {
        -Path drawPath
        -Canvas drawCanvas
        -Bitmap canvasBitmap
        -List~CellPos~ highlightedFullCells
        -List~CellPos~ highlightedPartialCells
        +loadProcessedPhoto(Bitmap)
        +clearCanvas()
        +addFullCell(CellPos)
        +addPartialCell(CellPos)
        +analyzeGridArea() AreaAnalysisResult
    }

    class ImageProcessor {
        +binarizeAdaptive(Bitmap, int, int)$ Bitmap
    }

    class GeminiService {
        +DEFAULT_API_KEY String$
        +DEFAULT_MODEL String$
        +analyzeFigureImage(Bitmap, String, String, GeminiCallback)$
    }

    class GeminiCallback {
        <<interface>>
        +onSuccess(String)
        +onError(String)
    }

    SplashActivity ..> MainActivity : Launches via Intent
    MainActivity "1" *-- "1" DrawingView : Owns UI Canvas
    MainActivity ..> ImageProcessor : Calls static binarization
    MainActivity ..> GeminiService : Sends figure bitmap
    GeminiService ..> GeminiCallback : Delivers response
```
