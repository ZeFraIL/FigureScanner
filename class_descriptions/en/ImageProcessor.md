# Class Description: ImageProcessor

---

## 1. General Information
- **Class Name:** `ImageProcessor`
- **Type:** Utility Class
- **Role in Application:** Provides high-performance local adaptive image binarization algorithms. It processes camera photos or gallery images of hand-drawn geometric figures on paper, automatically eliminating shadows, lighting gradients, and factory-printed blue notebook grid lines, leaving a crisp black outline on a white background.
- **Interaction with Other Components:** Called by `MainActivity` when the user taps "Calculate Area" on a camera photo or gallery image, passing the processed Bitmap to `DrawingView`.

---

## 2. Variables (Class Fields)
`ImageProcessor` is a pure utility class containing static methods and no instance fields.

---

## 3. Class Methods

### Method Name: `binarizeAdaptive`
- **Type:** `public static`
- **Return Value:** `Bitmap` — a high-contrast black-and-white Bitmap containing only the figure outline.
- **Parameters:**
  | Name | Type | Description |
  |------|------|-------------|
  | `src` | `Bitmap` | The raw source photo from the camera or gallery. |
  | `targetWidth` | `int` | The target canvas width in pixels. |
  | `targetHeight` | `int` | The target canvas height in pixels. |

- **What the Method Does (Step-by-Step):**
  1. Validates input parameters (`src != null`, dimensions $> 0$).
  2. Scales `src` Bitmap to `targetWidth` x `targetHeight`.
  3. Extracts pixel array from the scaled Bitmap.
  4. Converts pixels to grayscale using the luminance formula `0.299*R + 0.587*G + 0.114*B`.
  5. Filters out light blue/cyan notebook grid lines: if a pixel has a blue tone (`b > r + 10 && g > r`), its luminance is set to pure white (`255`).
  6. Builds an **Integral Image (Summed Area Table)** over the grayscale array. This allows calculating the local average brightness of any $25 \times 25$ pixel box in constant $O(1)$ time.
  7. Performs **Local Adaptive Thresholding**: for each pixel $(x, y)$, calculates the average brightness `mean` of its surrounding $25 \times 25$ window using the integral image.
  8. If the pixel is significantly darker than its local window (`pixelVal < mean - 12` and `pixelVal < 150`), it is classified as part of the drawn stroke (`#0F172A`); otherwise, it becomes white background (`#FFFFFF`).
  9. Creates and returns the final binarized `Bitmap`.

- **When Called:** Called from `MainActivity.startAreaCalculation()` when processing a photo in Camera or Gallery mode.
- **Important Considerations:** Using an Integral Image reduces local thresholding time from $O(W \cdot H \cdot r^2)$ to $O(W \cdot H)$, executing in under 15 milliseconds on mobile devices.

---

## 4. Lifecycle
`ImageProcessor` is a static helper class and does not have an Android Activity lifecycle.

---

## 5. Interface Interaction (UI)
Does not interact directly with UI components. It receives a `Bitmap` and returns a processed `Bitmap`.

---

## 6. Interaction with Other Components
Processes Bitmaps created by Camera (`takePictureLauncher`) or Gallery (`galleryLauncher`) and returns the clean Bitmap to `DrawingView`.

---

## 7. Overall Class Logic
`ImageProcessor` acts as a digital document scanner filter. It converts a raw photo into a clean line drawing by analyzing local pixel contrast, ignoring smooth shadows, and erasing light blue notebook grid lines.

---

## 8. Explanation in Simple Words
Imagine taking a photo of a drawing on paper where one corner is in a shadow. If you try to trace it with a single dark/light rule, the shadow turns into a giant black stain. `ImageProcessor` works like a smart magnifying glass: for every tiny spot on the paper, it compares a point to its immediate neighbors. If a point is darker than the paper right around it, it's a drawn pen stroke! If it's just a shadow, the paper around it is equally dark, so it stays white.
