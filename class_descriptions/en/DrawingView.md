# Class Description: DrawingView

---

## 1. General Information
- **Class Name:** `DrawingView`
- **Type:** Custom Android `View`
- **Role in Application:** Serves as the interactive grid canvas where users draw geometric shapes with finger touches. It renders a 20-line grid, captures touch drawing paths, loads binarized photo contours, performs topological cell flood fill analysis, and highlights Full (Green) and Partial (Yellow) cells during step-by-step area calculation animations.
- **Interaction with Other Components:** Embedded in `activity_main.xml`. Controlled by `MainActivity` to clear canvas, load processed photos, highlight cells, and obtain canvas Bitmaps for Gemini AI.

---

## 2. Inner Classes

### `CellPos` (Static Data Class)
Stores grid cell coordinates `col` (column index) and `row` (row index).

### `AreaAnalysisResult` (Static Data Class)
Data holder containing two lists: `fullCells` (List of `CellPos` for interior full cells) and `partialCells` (List of `CellPos` for boundary partial cells).

---

## 3. Variables (Class Fields)

| Name | Type | Purpose | Where Used |
|------|------|---------|------------|
| `drawPath` | `Path` | Stores current active touch stroke path. | In `onTouchEvent()` and `onDraw()`. |
| `drawPaint` | `Paint` | Style settings for drawing dark navy user strokes (#0F172A, width 12f). | In `init()` and `onDraw()`. |
| `canvasPaint` | `Paint` | Style settings for rendering `canvasBitmap`. | In `onDraw()`. |
| `gridPaint` | `Paint` | Style settings for grid lines (#CBD5E1, width 2f). | In `drawGridLines()`. |
| `fullCellPaint` | `Paint` | Style settings for semi-transparent green full cell highlights (#A022C55E). | In `onDraw()`. |
| `partialCellPaint` | `Paint` | Style settings for semi-transparent yellow partial cell highlights (#A0EAB308). | In `onDraw()`. |
| `drawCanvas` | `Canvas` | Off-screen Canvas attached to `canvasBitmap`. | In `onSizeChanged()`, `drawGridBackground()`, `loadProcessedPhoto()`. |
| `canvasBitmap` | `Bitmap` | Memory bitmap buffer storing drawn strokes and grid. | In `onDraw()`, `getBitmap()`, `analyzeGridArea()`. |
| `hasDrawn` | `boolean` | Flag indicating if user has drawn or loaded a shape. | In `onTouchEvent()`, `clearCanvas()`, `analyzeGridArea()`. |
| `highlightedFullCells` | `List<CellPos>` | List of full cells currently highlighted in Green. | In `addFullCell()`, `resetAreaHighlights()`, `onDraw()`. |
| `highlightedPartialCells` | `List<CellPos>` | List of partial cells currently highlighted in Yellow. | In `addPartialCell()`, `resetAreaHighlights()`, `onDraw()`. |

---

## 4. Class Methods

### Method Name: `init`
- **Type:** `private`
- **Return Value:** `void`
- **Parameters:** None.
- **Logic:** Instantiates paints (`drawPaint`, `gridPaint`, `fullCellPaint`, `partialCellPaint`) and path objects.

### Method Name: `onSizeChanged`
- **Type:** `protected`
- **Return Value:** `void`
- **Parameters:** `int w`, `int h`, `int oldw`, `int oldh`.
- **Logic:** When view dimensions are established, creates off-screen `canvasBitmap` ($w \times h$) and draws initial grid background.

### Method Name: `drawGridLines`
- **Type:** `private`
- **Return Value:** `void`
- **Parameters:** `Canvas canvas`.
- **Logic:** Calculates step `stepY = height / 21f`. Draws 20 horizontal grid lines and $N = \lfloor width / stepY \rfloor$ vertical grid lines to create square grid cells.

### Method Name: `loadProcessedPhoto`
- **Type:** `public`
- **Return Value:** `void`
- **Parameters:** `Bitmap processedBitmap`.
- **Logic:** Clears highlights, draws `processedBitmap` onto `drawCanvas`, redraws grid lines on top, sets `hasDrawn = true`, and calls `invalidate()`.

### Method Name: `onDraw`
- **Type:** `protected`
- **Return Value:** `void`
- **Parameters:** `@NonNull Canvas canvas`.
- **Logic:** Renders `canvasBitmap`, draws green rectangles for `highlightedFullCells`, yellow rectangles for `highlightedPartialCells`, and renders active `drawPath`.

### Method Name: `onTouchEvent`
- **Type:** `public`
- **Return Value:** `boolean` (`true` to consume event).
- **Parameters:** `MotionEvent event`.
- **Logic:** Handles `ACTION_DOWN` (moves path to touch), `ACTION_MOVE` (adds lines), `ACTION_UP` (draws path to off-screen canvas, resets path, sets `hasDrawn = true`, calls `performClick()`). Triggers `invalidate()`.

### Method Name: `clearCanvas`
- **Type:** `public`
- **Return Value:** `void`.
- **Parameters:** None.
- **Logic:** Resets cell highlights, redraws white background and grid, sets `hasDrawn = false`, calls `invalidate()`.

### Method Name: `addFullCell` & `addPartialCell`
- **Type:** `public`
- **Return Value:** `void`.
- **Parameters:** `CellPos cell`.
- **Logic:** Appends `cell` to highlighted lists and calls `invalidate()`, triggering instant on-screen cell highlighting during animation.

### Method Name: `analyzeGridArea`
- **Type:** `public`
- **Return Value:** `AreaAnalysisResult` — contains `fullCells` and `partialCells` lists.
- **Parameters:** None.
- **Logic:**
  1. Divides canvas into `numCols` x `numRows` grid cells.
  2. Scans pixels in each cell: cells containing dark line strokes ($\ge 4$ pixels) are marked as **Partial Cells** (`gridCellState = 1`).
  3. Runs **Grid-Level BFS Flood Fill** starting from outer grid borders. Reachable empty cells are marked **Outside** (`gridCellState = 2`).
  4. Cells blocked inside the loop of Partial Cells remain `gridCellState = 0` and are classified as **Full Cells**!
  5. Returns `AreaAnalysisResult(fullCells, partialCells)`.

---

## 5. Lifecycle
`DrawingView` is a custom Android View. Its lifecycle is tied to parent layout inflation: `onSizeChanged()` $\rightarrow$ `onDraw()`.

---

## 6. Interface Interaction (UI)
Responds directly to finger touches on the screen (`ACTION_DOWN`, `ACTION_MOVE`, `ACTION_UP`).

---

## 7. Overall Class Logic
`DrawingView` acts as a digital drawing board. It captures hand drawings, loads cleaned photo contours, renders a 20-line grid, and calculates shape area using topological flood fill.

---

## 8. Explanation in Simple Words
Think of `DrawingView` as an **interactive sheet of math grid paper**:
1. When you draw with your finger, it records your pencil marks.
2. The grid paper has 20 horizontal lines forming square cells.
3. When you tap "Calculate Area", it finds all cells crossed by your line (Partial Cells - Yellow), and then finds all cells trapped inside your closed loop (Full Cells - Green), counting them one by one!
