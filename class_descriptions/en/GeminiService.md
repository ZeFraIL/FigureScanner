# Class Description: GeminiService

---

## 1. General Information
- **Class Name:** `GeminiService`
- **Type:** Network Service Utility Class
- **Role in Application:** Manages asynchronous REST API communication with Google's Gemini AI (`gemini-3.5-flash`). It encodes the figure Bitmap into Base64 JPEG, constructs JSON requests, executes HTTP POST requests via OkHttp3 in a background thread, and parses AI responses to identify geometric shapes (from triangles to heptagons or polygons).
- **Interaction with Other Components:** Called by `MainActivity` when the user taps "Recognize Figure (AI)". Results or errors are communicated back to `MainActivity` via `GeminiCallback`.

---

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where Used |
|------|------|---------|------------|
| `DEFAULT_API_KEY` | `String` (static constant) | Stores the default Gemini API Key. | Fallback key if the user does not enter a custom key in UI settings. |
| `DEFAULT_MODEL` | `String` (static constant) | Stores the default model string (`gemini-3.5-flash`). | Used as the API endpoint model identifier. |

---

## 3. Inner Interface: `GeminiCallback`

```java
public interface GeminiCallback {
    void onSuccess(String responseText);
    void onError(String errorMessage);
}
```
- **Purpose:** Asynchronous callback interface used to deliver the AI text response or error message back to the UI thread in `MainActivity`.

---

## 4. Class Methods

### Method Name: `analyzeFigureImage`
- **Type:** `public static`
- **Return Value:** `void`
- **Parameters:**
  | Name | Type | Description |
  |------|------|-------------|
  | `bitmap` | `Bitmap` | The figure image to be analyzed by Gemini AI. |
  | `apiKey` | `String` | The API Key (if empty, `DEFAULT_API_KEY` is used). |
  | `modelName` | `String` | The model name (if empty, `DEFAULT_MODEL` is used). |
  | `callback` | `GeminiCallback` | Callback to deliver the result to the UI. |

- **What the Method Does (Step-by-Step):**
  1. Creates a single-thread `ExecutorService` and a `Handler(Looper.getMainLooper())`.
  2. Submits a background task to the executor thread.
  3. Resizes the Bitmap to a maximum dimension of 1024 px and converts it to a Base64 JPEG string via `bitmapToBase64()`.
  4. Prepares a detailed English classification prompt instructing Gemini to identify 3-sided (Triangle), 4-sided (Quadrangle/Square/Rectangle/etc.), 5-sided (Pentagon), 6-sided (Hexagon), 7-sided (Heptagon), or 8+ sided (Polygon) figures.
  5. Constructs a JSON payload containing the prompt text and inline image Base64 data.
  6. Configures an `OkHttpClient` with 30-second timeouts and builds an HTTP POST Request to `https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={apiKey}`.
  7. Executes the HTTP request. If successful, parses JSON candidate response text and posts `callback.onSuccess(resultText)` to the main UI thread.
  8. If unsuccessful or an exception occurs, parses error JSON and posts `callback.onError(errorMessage)` to the main UI thread.
  9. Shuts down the executor in the `finally` block.

- **When Called:** Called from `MainActivity.recognizeFigure()` when the user taps "Recognize Figure (AI)".
- **Important Considerations:** Running the HTTP request inside `ExecutorService` prevents ANR (Application Not Responding) freezes. Using `Handler.post()` ensures UI updates happen safely on the main thread.

---

### Method Name: `bitmapToBase64`
- **Type:** `private static`
- **Return Value:** `String` — Base64 encoded JPEG string.
- **Parameters:** `Bitmap bitmap`.
- **Logic:** Resizes Bitmap to max 1024 px, compresses to JPEG format (quality 85) into a `ByteArrayOutputStream`, and encodes bytes to Base64 `NO_WRAP`.

---

### Method Name: `resizeBitmap`
- **Type:** `private static`
- **Return Value:** `Bitmap` — scaled Bitmap.
- **Parameters:** `Bitmap original`, `int maxDimension`.
- **Logic:** Maintains aspect ratio while scaling down Bitmaps larger than `maxDimension`.

---

### Method Name: `parseErrorMessage`
- **Type:** `private static`
- **Return Value:** `String` — human-readable error message.
- **Parameters:** `String rawJson`.
- **Logic:** Extracts the `error.message` field from Gemini API error JSON responses.

---

## 5. Lifecycle
`GeminiService` is a utility class and does not have an Android Activity lifecycle.

---

## 6. Interface Interaction (UI)
Does not manipulate UI elements directly. It uses `GeminiCallback` to pass results to `MainActivity`, which updates the `BottomSheetDialog`.

---

## 7. Interaction with Other Components
Sends network HTTP POST requests to Google's Gemini AI REST API over the Internet using OkHttp3.

---

## 8. Overall Class Logic
`GeminiService` takes an image, packages it into a JSON request with a geometric prompt, sends it over the Internet to Gemini AI, receives the answer, and passes the formatted text back to `MainActivity`.

---

## 9. Explanation in Simple Words
Think of `GeminiService` as an **international postal worker**:
1. You hand it a drawing of a shape (`Bitmap`).
2. It translates the drawing into a letter (`Base64 JSON`) and addresses it to the AI professor at Google (`Gemini API`).
3. It travels over the Internet in the background without making you wait or freeze.
4. When the professor replies, the postal worker brings the letter back and hands it directly to your screen (`MainActivity`).
