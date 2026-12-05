# תיאור המחלקה: MainActivity

---

## 1. מידע כללי
- **שם המחלקה:** `MainActivity`
- **סוג:** Android Activity (מסך השליטה הראשי)
- **תפקיד באפליקציה:** בקר הממשק והלוגיקה הראשי. מנהל מעבר בין מצבים (ציור, מצלמה, גלריה), עיבוד תמונות מצלמה וגלריה, טיימר אנימציה של 500 מילי-שניות לחישוב השטח והצגת הלוח התחתון עם תשובת ה-AI.
- **אינטראקציה עם רכיבים אחרים:**
  - מנהל את משטח הציור `DrawingView`.
  - קורא ל-`ImageProcessor` לבינריזציה של תמונות.
  - קורא ל-`GeminiService` לשליחת תמונות ל-Gemini AI.
  - מציג תוצאות ב-`BottomSheetDialog`.

---

## 2. משתנים (שדות המחלקה)

| שם | סוג | תפקיד | היכן בשימוש |
|-----|-----|-------|-------------|
| `MODE_DRAW`, `MODE_CAMERA`, `MODE_GALLERY` | `int` (קבועים) | מזהי מצבים (`0`, `1`, `2`). | ב-`setMode()` ובטיפול באירועים. |
| `currentMode` | `int` | המצב הפעיל (`MODE_DRAW` ברירת מחדל). | בלוגיקת המצבים, חישוב השטח והזיהוי. |
| `btnModeDraw`, `btnModeCamera`, `btnModeGallery` | `MaterialButton` | כפתורי מעבר בין מצבים. | ב-`initViews()`, `setupListeners()`, `updateModeButtonStyles()`. |
| `drawingView` | `DrawingView` | משטח ציור אינטראקטיבי עם רשת. | ב-`initViews()`, חישוב שטח, טעינת תמונות. |
| `ivPhoto` | `ImageView` | רכיב תצוגה מקדימה לתמונות מקוריות. | ב-`initViews()`, `displayOriginalPhoto()`, מעבר מצבים. |
| `tvImagePlaceholder` | `TextView` | טקסט הנחיה כשהמשטח ריק. | ב-`setMode()`, תצוגת תמונות. |
| `btnClearCanvas` | `MaterialButton` | כפתור ניקוי המשטח. | ב-`setupListeners()`, ניקוי משטח. |
| `cardAreaStats`, `tvFullCount`, `tvPartialCount`, `tvTotalArea` | `CardView`, `TextView` | פאנל מוני חישוב השטח. | ב-`resetAreaCounters()`, `runAreaCalculationAnimation()`. |
| `tvSettingsToggle`, `layoutSettings`, `etApiKey`, `etModelName` | `TextView`, `LinearLayout`, `EditText` | פאנל הגדרות API נפתח. | ב-`initViews()`, `setupListeners()`, `recognizeFigure()`. |
| `cameraBitmap`, `galleryBitmap` | `Bitmap` | חוצצי תמונות מצלמה וגלריה. | בצילום, מעבר מצבים, זיהוי. |
| `photoUri` | `Uri` | נתיב Uri זמני מ-FileProvider לצילום. | ב-`launchCamera()`, `takePictureLauncher`. |
| `resultBottomSheetDialog`, `pbBottomSheet`, `tvBottomSheetResult`, `btnBottomSheetClose` | `BottomSheetDialog`, `ProgressBar`, `TextView`, `Button` | לוח תחתון נשלף להצגת תוצאות ה-AI. | ב-`initBottomSheetDialog()`, `recognizeFigure()`. |
| `animationHandler`, `animationRunnable` | `Handler`, `Runnable` | טיימר של 500 מילי-שניות לאנימציית חישוב השטח. | ב-`stopAreaAnimation()`, `runAreaCalculationAnimation()`. |
| `takePictureLauncher` | `ActivityResultLauncher<Uri>` | מפעיל צילום תמונה במצלמה. | ב-`launchCamera()`, מטפל בתוצאת הצילום. |
| `requestPermissionLauncher` | `ActivityResultLauncher<String>` | מפעיל בקשת הרשאת CAMERA. | ב-`checkPermissionAndLaunchCamera()`. |
| `galleryLauncher` | `ActivityResultLauncher<String>` | מפעיל בחירת תמונה מגלריה. | ב-`setupListeners()`, מטפל בתוצאת הגלריה. |

---

## 3. מתודות המחלקה

### שם המתודה: `onCreate`
- **סוג המתודה:** `protected`
- **פרמטרים:** `Bundle savedInstanceState`.
- **לוגיקה:** מפעילה EdgeToEdge, טוענת את `activity_main.xml`, מגדירה מרווחים, קוראת ל-`initViews()`, `setupListeners()` ומגדירה מצב `setMode(MODE_DRAW)`.

### שם המתודה: `initViews`
- **סוג המתודה:** `private`
- **לוגיקה:** מקשרת רכיבי UI דרך `findViewById()`, מגדירה מפתחות ברירת מחדל ומאתחלת את `BottomSheetDialog`.

### שם המתודה: `initBottomSheetDialog`
- **סוג המתודה:** `private`
- **לוגיקה:** טוענת את `dialog_result_bottom_sheet.xml`, יוצרת `BottomSheetDialog`, מקשרת ProgressBar, TextView וכפתור סגירה.

### שם המתודה: `setupListeners`
- **סוג המתודה:** `private`
- **לוגיקה:** מחברת מאזיני לחיצה לכפתורי המצבים, ניקוי, הגדרות, חישוב שטח וזיהוי AI.

### שם המתודה: `setMode`
- **סוג המתודה:** `private`
- **פרמטרים:** `int mode`.
- **לוגיקה:** עוצרת אנימציה, מעדכנת סגנונות כפתורים, מציגה/מסתירה משטח או תמונה לפי `mode`.

### שם המתודה: `displayOriginalPhoto`
- **סוג המתודה:** `private`
- **פרמטרים:** `Bitmap rawBitmap`.
- **לוגיקה:** מציגה תמונה צבעונית מקורית ב-`ivPhoto`, תוך הסתרת הנחיה ומשטח.

### שם המתודה: `startAreaCalculation`
- **סוג המתודה:** `private`
- **לוגיקה:**
  - ב-`MODE_DRAW`: בודקת ציור ומפעילה את `runAreaCalculationAnimation()`.
  - ב-`MODE_CAMERA` / `MODE_GALLERY`: מפעילה `ImageProcessor.binarizeAdaptive()` ברקע, טוענת מתווה ל-`drawingView` ומפעילה את `runAreaCalculationAnimation()`.

### שם המתודה: `runAreaCalculationAnimation`
- **סוג המתודה:** `private`
- **לוגיקה:**
  1. עוצרת אנימציה קודמת ומאפסת מונים.
  2. קוראת ל-`drawingView.analyzeGridArea()` לקבלת `fullCells` ו-`partialCells`.
  3. מעבירה `animationRunnable` ל-`animationHandler`:
     - בכל 500 מילי-שניות מוסיפה **משבצת שלמה** 1 (ירוקה) ומעדכנת את `tvFullCount`.
     - לאחר מכן מוסיפה **משבצת חלקית** 1 (צהובה) בכל 500 מילי-שניות ומעדכנת את `tvPartialCount`.
     - מחשבת שטח כולל: $Area = Full + \frac{Partial}{2}$ ומציגה תוצאה ב-`tvTotalArea`.

### שם המתודה: `recognizeFigure`
- **סוג המתודה:** `private`
- **לוגיקה:** לוקחת Bitmap פעיל, פותחת `BottomSheetDialog` עם מחוון טעינה, מחלצת מפתח API ושם דגם וקוראת ל-`GeminiService.analyzeFigureImage()`. בהצלחה/שגיאה מעדכנת את `tvBottomSheetResult` בטקסט מעוצב.

### שם המתודה: `checkPermissionAndLaunchCamera` ו-`launchCamera`
- **סוג המתודה:** `private`
- **לוגיקה:** בודקת הרשאת `CAMERA`. אם מאושרת — יוצרת קובץ זמני ב-`getCacheDir()`, מקבלת Uri מ-FileProvider ומפעילה את `takePictureLauncher`.

---

## 4. מחזור חיים
- **`onCreate()`:** מאתחלת רכיבי UI, מאזינים, הגדרות ולוח תחתון.
- **`onDestroy()`:** קוראת ל-`stopAreaAnimation()` לביטול טיימרים פעילים ולמניעת דליפות זיכרון.

---

## 5. אינטראקציה עם הממשק (UI)
- כפתורי מצבים (`btnModeDraw`, `btnModeCamera`, `btnModeGallery`).
- משטח ציור (`DrawingView`) ותצוגת תמונה (`ImageView`).
- כפתור ניקוי (`btnClearCanvas`).
- פאנל מוני שטח (`tvFullCount`, `tvPartialCount`, `tvTotalArea`).
- כפתורים ראשיים (`btnCalculateArea`, `btnRecognize`).
- חלונית תחתית `BottomSheetDialog`.

---

## 6. אינטראקציה עם רכיבים אחרים
- מצלמה דרך `ActivityResultContracts.TakePicture()`.
- גלריה דרך `ActivityResultContracts.GetContent()`.
- שילוב עם `ImageProcessor` לבינריזציה ו-`GeminiService` ל-AI.

---

## 7. לוגיקה כללית של המחלקה
`MainActivity` פועלת כמו מנצח על תזמורת: מנתבת את קלט המשתמש (ציור, מצלמה, גלריה) למשטח העבודה, מנהלת את אנימציית חישוב השטח, מעבדת תמונות ומתקשרת עם Gemini AI.

---

## 8. הסבר במילים פשוטות
דמיינו את `MainActivity` כעל **במאי של סרט**:
1. כשאתם לוחצים על כפתור (Draw, Camera, Gallery), הבמאי מחליף את התפאורה על הבמה.
2. כשאתם לוחצים על "Calculate Area", הבמאי מפעיל שעון עצר של 500 מילי-שניות, ונותן הוראה ללוח להדליק משבצת ירוקה אחת בכל פעם, ואז צהובה, תוך עדכון הניקוד על המסך!
3. כשאתם לוחצים על "Recognize Figure", הבמאי שולח את התמונה לפרופסור ה-AI, פותח חלונית נשלפת מלמטה ("Bottom Sheet") ומציג לכם את התשובה!
