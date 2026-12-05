# Image Processing & Grid Topological Analysis Diagram

---

## 1. Local Adaptive Binarization Pipeline

```mermaid
flowchart TD
    A[Raw Photo from Camera / Gallery] --> B[Scale Bitmap to Target Canvas Size]
    B --> C[Convert Pixels to Grayscale & Filter Blue Grid Lines]
    C --> D[Construct Integral Image / Summed Area Table]
    D --> E[Compute 25x25 Local Box Mean in O 1 Time]
    E --> F{Pixel < Local Mean - 12?}
    F -- Yes --> G[Mark Pixel as Dark Stroke #0F172A]
    F -- No --> H[Mark Pixel as Background #FFFFFF]
    G --> I[Clean High-Contrast Contour Bitmap]
    H --> I
```

---

## 2. Grid Topological Flood Fill Algorithm

```mermaid
flowchart TD
    A[20-Line Grid Cells numCols x 21] --> B[Identify Partial Cells containing line stroke]
    B --> C[Initialize Grid Cell Matrix: 0=Empty, 1=Partial]
    C --> D[Start Grid BFS Flood Fill from 4 Outer Borders]
    D --> E[Propagate BFS through connected empty cells]
    E --> F[BFS Stops at Loop of Partial Cells]
    F --> G[Classify Cells:]
    G --> H[Reached Cells = OUTSIDE]
    G --> I[Partial Loop = PARTIAL CELLS 🟨]
    G --> J[Trapped Cells = FULL CELLS 🟩]
```
