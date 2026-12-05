# User Workflow & Sequence Diagrams

---

## 1. 500 ms Step-by-Step Area Calculation Sequence

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant MA as MainActivity
    participant DV as DrawingView
    participant IP as ImageProcessor

    User->>MA: Taps "Calculate Area"
    alt Camera or Gallery Mode
        MA->>IP: binarizeAdaptive(rawBitmap, W, H)
        IP-->>MA: Returns clean binarized contour Bitmap
        MA->>DV: loadProcessedPhoto(contourBitmap)
    end

    MA->>DV: analyzeGridArea()
    DV-->>MA: Returns AreaAnalysisResult (fullCells, partialCells)

    loop Every 500 ms (Full Cells)
        MA->>DV: addFullCell(cell)
        DV-->>User: Highlights Cell in GREEN 🟩
        MA-->>User: Updates "Full: N" counter
    end

    loop Every 500 ms (Partial Cells)
        MA->>DV: addPartialCell(cell)
        DV-->>User: Highlights Cell in YELLOW 🟨
        MA-->>User: Updates "Partial: M" counter
    end

    MA-->>User: Displays Total Area = Full + (Partial / 2)
```

---

## 2. Gemini AI Shape Recognition Sequence

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant MA as MainActivity
    participant DV as DrawingView
    participant GS as GeminiService
    participant API as Google Gemini REST API

    User->>MA: Taps "Recognize Figure (AI)"
    MA->>DV: getBitmap()
    DV-->>MA: Returns canvas Bitmap
    MA->>MA: Shows Bottom Sheet Dialog (Loading)
    MA->>GS: analyzeFigureImage(bitmap, apiKey, model)

    activate GS
    GS->>GS: Resize Bitmap & Encode to Base64
    GS->>API: HTTP POST /v1beta/models/gemini-3.5-flash
    activate API
    API-->>GS: Returns JSON Response with Shape Description
    deactivate API
    GS-->>MA: onSuccess(responseText) via Handler
    deactivate GS

    MA-->>User: Renders Formatted AI Answer in Bottom Sheet!
```
