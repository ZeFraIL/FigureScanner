# תיעוד מבנה הפרויקט: סורק הצורות (Figure Scanner)

פרויקט: **Figure Scanner** (סורק צורות גיאומטריות). שפה: **Java**. מודולים: **1** (`app`). קהל יעד: תלמידי תיכון הלומדים פיתוח אנדרואיד ומדעי המחשב.

---

# שלב 1. תרשים מבנה הקבצים

```text
FigureScanner2/                                      # תיקיית השורש של פרויקט Figure Scanner
├── app/                                             # המודול הראשי של אפליקציית האנדרואיד
│   ├── keepRules/
│   │   └── rules.keep                               # חוקי שמירת קוד עבור אופטימיזציית R8
│   ├── src/
│   │   ├── androidTest/java/zeev/fraiman/figurescanner/
│   │   │   └── ExampleInstrumentedTest.java         # בדיקות UI מכשוריות על המכשיר
│   │   ├── test/java/zeev/fraiman/figurescanner/
│   │   │   └── ExampleUnitTest.java                 # בדיקות יחידה לוגיות מקומיות
│   │   └── main/
│   │       ├── AndroidManifest.xml                  # מניפסט האפליקציה הראשי, רכיבים והרשאות
│   │       ├── java/zeev/fraiman/figurescanner/     # קוד המקור של האפליקציה ב-Java
│   │       │   ├── SplashActivity.java              # מסך פתיחה מונפש (פתיח ל-4 שניות)
│   │       │   ├── MainActivity.java                # המסך הראשי ובקר ממשק המשתמש
│   │       │   ├── DrawingView.java                 # משטח ציור מותאם אישית עם רשת ואנימציה
│   │       │   ├── ImageProcessor.java              # רכיב עיבוד תמונה אדפטיבי מקומי
│   │       │   └── GeminiService.java               # לקוח רשת עבור Google Gemini AI API
│   │       └── res/                                 # משאבי האפליקציה (עיצובים, טקסטים, צבעים)
│   │           ├── drawable/                        # גרפיקה וקטורית ולוגו
│   │           │   ├── ic_splash_logo.xml           # לוגו וקטורי למסך הפתיחה
│   │           │   ├── ic_launcher_background.xml   # רקע האייקון
│   │           │   └── ic_launcher_foreground.xml   # חזית האייקון
│   │           ├── layout/                          # עיצובי ממשק משתמש ב-XML
│   │           │   ├── activity_splash.xml          # עיצוב מסך הפתיחה
│   │           │   ├── activity_main.xml            # עיצוב המסך הראשי עם המשטח
│   │           │   └── dialog_result_bottom_sheet.xml # עיצוב הלוח התחתון הנשלף
│   │           ├── mipmap-*/                        # אייקונים מבוססי מפת סיביות (6 תיקיות)
│   │           ├── values/                          # משאבי טקסט, צבעים וערכות נושא
│   │           │   ├── strings.xml                  # מחרוזות טקסט של האפליקציה (אנגלית)
│   │           │   ├── colors.xml                   # פלטת הצבעים של האפליקציה
│   │           │   └── themes.xml                   # ערכת נושא בהירה
│   │           ├── values-night/
│   │           │   └── themes.xml                   # ערכת נושא כהה
│   │           └── xml/                             # קבצי תצורה ב-XML
│   │               ├── file_paths.xml               # נתיבי גישה עבור FileProvider
│   │               ├── backup_rules.xml             # חוקי גיבוי ענן
│   │               └── data_extraction_rules.xml    # חוקי חילוץ נתונים
│   ├── .gitignore                                   # החרגות Git עבור מודול app
│   └── build.gradle.kts                             # הגדרות בנייה ותלויות של מודול app
├── gradle/
│   ├── wrapper/
│   │   ├── gradle-wrapper.jar                       # קובץ הפעלה של מעטפת Gradle
│   │   └── gradle-wrapper.properties                # הגדרות גרסת Gradle Wrapper
│   └── libs.versions.toml                           # קטלוג גרסאות של ספריות ותוספים
├── class_descriptions/                              # תיאורים מפורטים של כל המחלקות (EN, RU, HE, AR)
├── documentation/                                   # דוחות תיעוד מקיפים ברמה 10/10 (4 שפות)
├── diagrams/                                        # דיאגרמות ויזואליות של הארכיטקטורה והתהליכים
├── structure_docs/                                  # מדריכי ארכיטקטורה לתלמידים ב-4 שפות
├── .gitignore                                       # החרגות Git ראשיות
├── build.gradle.kts                                 # הגדרות בנייה ראשיות של הפרויקט
├── gradle.properties                                # הגדרות ביצועים של Gradle
└── settings.gradle.kts                              # הגדרות גלובליות ושם הפרויקט
```

---

# שלב 2. תיאור מפורט של תיקיות וקבצים

## 📁 FigureScanner2/ (תיקיית השורש של הפרויקט)

**מטרת התיקייה:** תיקיית השורש הראשית של כל פרויקט האנדרואיד. מכילה הגדרות בנייה גלובליות של Gradle, קטלוג תלויות, תיקיות תיעוד ועיצובים ומודול האפליקציה `app/`.

### 📄 build.gradle.kts
- **ייעוד:** סקריפט תצורת Gradle הראשי של הפרויקט כולו.
- **תוכן:** מחבר את תוסף האנדרואיד הראשי (`com.android.application`) ללא הפעלה ישירה בשורש (`apply false`).
- **כיצד זה עובד:** קובע גרסאות תוספים משותפות לכל תתי-המודולים בפרויקט בעת תחילת הבנייה.
- **קשרים:** מתקשר עם `settings.gradle.kts`, `gradle/libs.versions.toml` ו-`app/build.gradle.kts`.

### 📄 settings.gradle.kts
- **ייעוד:** קובץ הגדרות מבנה ה-Gradle הגלובלי.
- **תוכן:** קובע את שם הפרויקט (`FigureScanner`), מגדיר מאגרי תלויות (`google()`, `mavenCentral()`) ומחבר את המודול `:app`.
- **כיצד זה עובד:** מופעל ראשון בעת אתחול בניית ה-Gradle.
- **קשרים:** מקשר בין פרויקט השורש למודול `app/`.

### 📄 gradle.properties
- **ייעוד:** הגדרת פרמטרי ביצועים וזיכרון עבור המכונה הווירטואלית של Gradle JVM.
- **תוכן:** הגדרות בנייה מקבילית, זיכרון מטמון והקצאת זיכרון.

### 📄 .gitignore
- **ייעוד:** מגדיר רשימת קבצים ותיקיות שלא ייכנסו למערכת ניהול הגרסאות Git (תיקיות שירות כמו `.gradle/`, `.idea/`, `build/`).

---

## 📁 gradle/ (תיקיית מעטפת וקטלוג גרסאות)

**מטרת התיקייה:** מחזיקה את קבצי Gradle Wrapper המבטיחים בנייה בגרסת Gradle קבועה, וכן קטלוג מרכזי של גרסאות ספריות.

### 📄 libs.versions.toml
- **ייעוד:** קטלוג גרסאות מרכזי (Version Catalog) לתלויות ותוספים.
- **תוכן:** גרסאות של תוסף אנדרואיד (`agp = 9.4.1`), `appcompat`, `material`, `constraintlayout`, `activity-ktx`, `okhttp = 4.12.0`, `junit`, `espresso`.
- **כיצד זה עובד:** מאפשר לחבר ספריות באופן בטוח בסקריפטי `build.gradle.kts` לפי כינויים (`libs.okhttp`, `libs.material`).
- **קשרים:** בשימוש ב-`app/build.gradle.kts` וב-`build.gradle.kts` הראשי.

### 📄 gradle-wrapper.properties & gradle-wrapper.jar
- **ייעוד:** הגדרות וקוד הפעלה של מעטפת Gradle.
- **תוכן:** קישור להורדת גרסת ה-Gradle המתאימה וקובץ שירות.

---

## 📁 app/ (מודול האפליקציה)

**מטרת התיקייה:** המודול התפקודי הראשי של אפליקציית האנדרואיד. מכיל חוקי אופטימיזציה, קוד מקור ב-Java, עיצובי XML ומשאבים.

### 📄 app/build.gradle.kts
- **ייעוד:** תצורת בנייה של המודול הספציפי `app`.
- **תוכן:** 
  - `namespace = "zeev.fraiman.figurescanner"`
  - `compileSdk = 35`, `minSdk = 28` (Android 9.0), `targetSdk = 37`
  - תלויות: `appcompat`, `material`, `constraintlayout`, `activity-ktx`, `okhttp` (לרשת).
- **כיצד זה עובד:** מורה ל-Gradle כיצד להדר קוד Java 11, אילו הרשאות וספריות לארוז בקובץ ה-APK הסופי.
- **קשרים:** משתמש בספריות מ-`gradle/libs.versions.toml`.

### 📄 app/keepRules/rules.keep
- **ייעוד:** חוקי שמירת שמות ומחלקות עבור אופטימיזטור הקוד R8 (ProGuard).
- **תוכן:** הנחיות לשמירת מחלקות מפתח משינוי שמות או מחיקה בעת דחיסת הקוד.

---

## 📁 app/src/main/ (קוד מקור ומשאבים ראשיים)

**מטרת התיקייה:** התיקייה הראשית של גרסת העבודה של האפליקציה. מכילה את קובץ המניפסט `AndroidManifest.xml`, חבילת קוד Java ותיקיית משאבים `res/`.

### 📄 AndroidManifest.xml
- **ייעוד:** קובץ התצורה הראשי של אפליקציית אנדרואיד.
- **תוכן:**
  - **הרשאות (`uses-permission`):**
    - `android.permission.INTERNET` — גישה לרשת לשליחת בקשות ל-Gemini AI.
    - `android.permission.CAMERA` — גישה למצלמת המכשיר לצילום צורות על נייר.
  - **תכונות חומרה (`uses-feature`):** `android.hardware.camera` (`required="false"`), כדי שהאפליקציה תותקן גם במכשירים ללא מצלמה.
  - **רכיבים:**
    - `SplashActivity` — עם מסנן `android.intent.action.MAIN` ו-`android.intent.category.LAUNCHER` (מסך פתיחה).
    - `MainActivity` — המסך הראשי לעבודה עם צורות.
    - `FileProvider` (`androidx.core.content.FileProvider`) — ספק לשיתוף מאובטח של קבצי תמונות זמניים מהמצלמה דרך Uri (`zeev.fraiman.figurescanner.fileprovider`).
  - **ערכת נושא ואייקון:** `@style/Theme.FigureScanner`, `@mipmap/ic_launcher`.

---

## 📁 app/src/main/java/zeev/fraiman/figurescanner/ (חבילת קוד מקור Java)

**Назначение папки:** מכילה את כל הקוד המבוצע של האפליקציה בשפת **Java**. הקוד מאורגן במבנה המונחה אירועים ללא שילוב MVVM, מה שמקל על ההבנה עבור תלמידים.

### 📄 SplashActivity.java
- **ייעוד:** מסך פתיחה (Splash Screen).
- **תוכן:** המחלקה יורשת מ-`AppCompatActivity`.
  - שדות: `SPLASH_DELAY_MS = 4000`, `handler`, `transitionRunnable`.
  - מתודות: `onCreate()`, `onDestroy()`.
- **כיצד זה עובד:** בעת הפעלה מציגה את הלוגו על רקע כהה, מפעילה EdgeToEdge ומפעילה טיימר `Handler` ל-4 שניות (4000 מילי-שניות). בתום הזמן קוראת ל-`MainActivity` דרך `Intent` ומסיימת את עצמה בקריאה ל-`finish()`. ב-`onDestroy()` מבטלת טיימרים פעילים.
- **קשרים:** משתמשת בעיצוב `activity_splash.xml`, מפעילה את `MainActivity.class`.

### 📄 MainActivity.java
- **ייעוד:** Activity ראשית ובקר ממשק המשתמש המרכזי.
- **תוכן:** המחלקה יורשת מ-`AppCompatActivity`.
  - שדות: קבועי מצבים (`MODE_DRAW`, `MODE_CAMERA`, `MODE_GALLERY`), כפתורי מעבר, `drawingView`, `ivPhoto`, `tvImagePlaceholder`, `btnClearCanvas`, כרטיסיית מוני שטח (`tvFullCount`, `tvPartialCount`, `tvTotalArea`), כפתור חישוב, כפתור AI, פאנל הגדרות, אובייקטי Bitmaps, משגרי תוצאות, `BottomSheetDialog`, `animationHandler`.
  - מתודות: `onCreate()`, `initViews()`, `initBottomSheetDialog()`, `setupListeners()`, `setMode()`, `displayOriginalPhoto()`, `startAreaCalculation()`, `runAreaCalculationAnimation()`, `checkPermissionAndLaunchCamera()`, `launchCamera()`, `recognizeFigure()`, `displayFormattedResult()`, `onDestroy()`.
- **כיצד זה עובד:**
  1. בהפעלה מקשרת רכיבי UI דרך `findViewById()` ומגדירה מצב `MODE_DRAW`.
  2. מנהלת מעבר בין ציור על משטח, צילום במצלמה وبחירה מגלריה.
  3. בלחיצה על "Calculate Area" מבצעת בינריזציה אדפטיבית מקומית במידת הצורך, מעבירה משטח ומפעילה אנימציה של 500 מילי-שניות לצביעת משבצות שלמות (ירוק `🟩`) וחלקיות (צהוב `🟨`).
  4. בלחיצה על "Recognize Figure (AI)" שולחת Bitmap פעיל ל-`GeminiService` ופותחת לוח תחתון נשלף `BottomSheetDialog` עם תשובת AI מעוצבת.
- **קשרים:** עיצוב `activity_main.xml`, לוח תחתון `dialog_result_bottom_sheet.xml`, מחלקות `DrawingView`, `ImageProcessor`, `GeminiService`.

### 📄 DrawingView.java
- **ייעוד:** רכיב ממשק מותאם אישית (`View`) לציור באצבע, הצגת רשת של 20 קווים וניתוח טופולוגי של השטח.
- **תוכן:** יורש מ-`View`.
  - מחלקות פנימיות: `CellPos` (קואורדינטות משבצת), `AreaAnalysisResult` (רשימות משבצות שלמות וחלקיות).
  - שדות: מברשות `drawPaint`, `gridPaint`, `fullCellPaint`, `partialCellPaint`, `drawCanvas`, `canvasBitmap`, רשימות משבצות מודגשות.
  - מתודות: `onSizeChanged()`, `drawGridLines()`, `loadProcessedPhoto()`, `onDraw()`, `onTouchEvent()`, `clearCanvas()`, `addFullCell()`, `addPartialCell()`, `analyzeGridArea()`.
- **כיצד זה עובד:**
  1. מצייר רשת ישרה של 20 קווים אופקיים ומשבצות ריבועיות.
  2. רושם מחוות אצבע ב-`drawPath` ומעביר אותן ל-`canvasBitmap` האחורי.
  3. מבצע אלגוריתם הצפה טופולוגי ברשת (Grid BFS Flood Fill): משבצות עם קו מסומנות כ**חלקיות**, גל מקצוות המסך מזהה משבצות חיצוניות, וכל המשבצות הכלואות בתוך טבעת המשבצות החלקיות מסווגות כ**שלמות**!
  4. מדגיש באנימציה משבצות בירוק וצהוב במתודה `onDraw()`.
- **קשרים:** מוטמע ב-`activity_main.xml`, מנוהל מ-`MainActivity`.

### 📄 ImageProcessor.java
- **ייעוד:** מחלקת עזר לעיבוד מהיר של תמונות מהמצלמה והגלריה.
- **תוכן:** מחלקה סטטית.
  - מתודה: `binarizeAdaptive(Bitmap src, int targetWidth, int targetHeight)`.
- **כיצד זה עובד:**
  1. ממירה תמונה לגווני אפור.
  2. מסננת קווי משבצות כחולים של מחברות (`b > r + 10`).
  3. בונה **תמונת אינטגרל (Summed Area Table)** לחישוב ממוצע מקומי של $25 \times 25$ בזמן קבוע $O(1)$.
  4. מפעילה **בינריזציה אדפטיבית מקומית**: אם פיקסל כהה מסביבתו, הוא מוגדר כקו שרטוט (`#0F172A`), וכל הצללים והפרשי התאורה הופכים לרקע לבן נקי (`#FFFFFF`).
- **קשרים:** נקראת מ-`MainActivity` בעת חישוב שטח בתמונות.

### 📄 GeminiService.java
- **ייעוד:** שירות רשת לתקשורת מול ה-AI של גוגל, Gemini.
- **תוכן:**
  - ממשק פנימי: `GeminiCallback` (`onSuccess()`, `onError()`).
  - שדות: `DEFAULT_API_KEY`, `DEFAULT_MODEL = "gemini-3.5-flash"`.
  - מתודות: `analyzeFigureImage()`, `bitmapToBase64()`, `resizeBitmap()`, `parseErrorMessage()`.
- **כיצד זה עובד:**
  1. מבצעת משימה בשרשור רקע דרך `ExecutorService`.
  2. מקטינה Bitmap ל-1024 פיקסלים וממירה ל-Base64 JPEG.
  3. בונה בקשת JSON עם הנחיית סיווג צורות באנגלית ממשולש ועד מצולע.
  4. מבצעת בקשת HTTP POST דרך `OkHttpClient` ל-API של Gemini (`gemini-3.5-flash`).
  5. מפענחת תשובת JSON ומעבירה את התוצאה לשרשור ה-UI הראשי דרך `Handler(Looper.getMainLooper())` ו-`GeminiCallback`.
- **קשרים:** נקראת מ-`MainActivity`, שולחת בקשות לשרת Google Gemini באינטרנט.

---

## 📁 app/src/main/res/ (משאבי האפליקציה)

**מטרת התיקייה:** מכילה גרפיקה, עיצובי מסכים, טקסטים, פלטות צבעים ותצורות XML של אנדרואיד.

### 📁 res/layout/ (עיצובי מסכים ב-XML)
- **`activity_splash.xml`:** `ConstraintLayout` ראשי. מכיל רקע כהה (`#0F172A`), לוגו `ivSplashLogo`, כותרות ומחוון טעינה `ProgressBar`. שייך ל-`SplashActivity`.
- **`activity_main.xml`:** `ScrollView` ראשי עם `ConstraintLayout`. מכיל כפתורי מעבר ל-3 מצבים, כרטיסיית משטח עבודה, פאנל מונים, כפתורי פעולה ופאנל הגדרות נפתח. שייך ל-`MainActivity`.
- **`dialog_result_bottom_sheet.xml`:** `LinearLayout` אנכי. מכיל מחוון גרירה, כותרת, מחוון טעינה, טקסט נגלל של תשובת ה-AI וכפתור סגירה. שייך ללוח התחתון `BottomSheetDialog` ב-`MainActivity`.

### 📁 res/drawable/ (משאבים וקטוריים)
- **`ic_splash_logo.xml`:** לוגו וקטורי עם כרטיסייה ומשולש גיאומטרי. בשימוש במסך הפתיחה.
- **`ic_launcher_background.xml` & `ic_launcher_foreground.xml`:** שכבות וקטוריות של אייקון האפליקציה.

### 📁 res/mipmap-*/ (אייקונים מבוססי מפת סיביות)
- קבוצה של 6 תיקיות ברזולוציות שונות (`hdpi`, `mdpi`, `xhdpi`, `xxhdpi`, `xxxhdpi`, `anydpi`), המכילות גרסאות אייקונים (`ic_launcher.png`, `ic_launcher_round.png`).

### 📁 res/values/ & res/values-night/ (ערכים, טקסטים וערכות נושא)
- **`strings.xml`:** מכיל את כל מחרוזות הטקסט של הממשק באנגלית.
- **`colors.xml`:** מגדיר את צבעי היסוד של ערכת הנושא.
- **`themes.xml` (ב-`values` וב-`values-night`):** מגדיר סגנון Material3 לערכות נושא בהירה וכהה (`Theme.FigureScanner`).

### 📁 res/xml/ (קבצי תצורה ב-XML)
- **`file_paths.xml`:** מגדיר נתיבי מטמון מורשים (`<cache-path>`) עבור FileProvider בעת שמירת תמונות זמניות.
- **`backup_rules.xml` & `data_extraction_rules.xml`:** חוקי אנדרואיד תקניים לגיבוי נתונים בענן.

---

## 📁 app/src/src/ (בדיקות אפליקציה)

**מטרת התיקייה:** מחזיקה בדיקות יחידה ובדיקות מכשוריות.

- **`test/java/.../ExampleUnitTest.java`:** בדיקות יחידה מקומיות ב-JUnit לבדיקת ריצה על JVM.
- **`androidTest/java/.../ExampleInstrumentedTest.java`:** בדיקות מכשוריות ב-AndroidJUnit4 הרצות על מכשיר אמיתי או סימולטור.

---

## 📁 תיקיות תיעוד עזר בשורש הפרויקט

- **📁 `class_descriptions/`:** תיאורים מפורטים של כל 5 המחלקות ב-4 שפות (`en/`, `ru/`, `he/`, `ar/`).
- **📁 `documentation/`:** דוחות מסכמים ברמה 10/10 ב-4 שפות (`README_EN.md`, `README_RU.md`, `README_HE.md`, `README_AR.md`).
- **📁 `diagrams/`:** דיאגרמות Mermaid ויזואליות של הארכיטקטורה והתהליכים (`README.md`, `architecture_diagram.md`, `user_workflow_diagram.md`, `image_processing_diagram.md`, `project_structure.md`, `project_structure_HE.md`).
- **📁 `structure_docs/`:** מדריכי ארכיטקטורה לתלמידים ב-4 שפות (`structure_EN.md`, `structure_RU.md`, `structure_HE.md`, `structure_AR.md`).

*(הערה: תיקיות שירות `.gradle/`, `.idea/`, `build/` והקובץ `local.properties` מופקים אוטומטית על ידי Android Studio והוחרגו מתאר זה).*

---

# שלב 3. התמונה הכללית (סיכום)

### 1. ארכיטקטורה
בפרויקט נעשה שימוש ב**גישה מונחית אירועים (Event-Driven) / פרוצדורלית ב-Java נקי** ללא שימוש בתבניות ארכיטקטורה מורכבות כגון MVVM או MVP.
- **מאפיינים:** אתחול וקישור ישיר של UI דרך `findViewById()` ב-`MainActivity`, היעדר ViewModel או LiveData, העברת נתונים ישירה דרך מתודות וממשקי החזרה (`GeminiCallback`).
- **סיבת הבחירה:** הגישה תואמת באופן מושלם את תכנית הלימודים במדעי המחשב בתיכון, מה שהופך את הקוד לשקוף, ברור וקל לניפוי שגיאות על ידי תלמידים.

### 2. זרימת עבודת האפליקציה (User Flow)
1. **הפעלה:** `SplashActivity` מפעילה EdgeToEdge, מציגה לוגו ל-4 שניות ועוברת ל-`MainActivity`.
2. **בחירת מצב:** ב-`MainActivity` המשתמש בוחר אחד מ-3 מצבים (`✏️ Draw`, `📷 Camera`, `🖼️ Gallery`).
3. **הזנת צורה:**
   - במצב `Draw` המשתמש מצייר באצבע על הרשת ב-`DrawingView`.
   - במצב `Camera` המשתמש מצלם במצלמה דרך `FileProvider`.
   - במצב `Gallery` המשתמש בוחר תמונה מזיכרון המכשיר.
4. **חישוב שטח ("Calculate Area"):**
   - עבור תמונות, `ImageProcessor.binarizeAdaptive()` מנקה צללים ומשבצות מחברת כחולות תוך 15 מילי-שניות בעזרת תמונת אינטגרל, ומלבישה את המתווה על `DrawingView`.
   - `DrawingView.analyzeGridArea()` מריצה אלגוריתם הצפה טופולוגי ברשת (Grid BFS Flood Fill), ומחלקת משבצות ל**שלמות** (`🟩`) ו**חלקיות** (`🟨`).
   - `MainActivity` מפעילה טיימר `Handler` שלב אחר שלב (500 מילי-שניות למשבצת) עם עדכון מונים חי על המסך.
5. **זיהוי צורה ב-AI ("Recognize Figure (AI)"):**
   - `MainActivity` מעבירה מתווה ל-`GeminiService.analyzeFigureImage()`.
   - `GeminiService` מקטינה תמונה, ממירה ל-Base64 ושולחת בקשת HTTP POST ל-Google Gemini REST API (`gemini-3.5-flash`) בשרשור רקע ב-`ExecutorService`.
   - `MainActivity` פותחת לוח תחתון נשלף `BottomSheetDialog` ומציגה את תשובת ה-AI המעוצבת.

### 3. טכנולוגיות וספריות בשימוש
- **שפה:** Java 11
- **Android SDK:** `minSdk = 28` (Android 9.0), `targetSdk = 37`, `compileSdk = 35`
- **UI & Layouts:** Material Components 3 (`MaterialButton`, `MaterialCardView`, `BottomSheetDialog`), ConstraintLayout, Custom View (`DrawingView`).
- **תקשורת רשת:** OkHttp3 (`4.12.0`), `org.json` (מפענח JSON מובנה).
- **AI בענן:** Google Gemini REST API (`gemini-3.5-flash`).
- **אסינכרוניות:** `ExecutorService` (שרשור רקע יחיד) + `Handler(Looper.getMainLooper())`.
- **העברת קבצים מאובטחת:** `FileProvider`.

### 4. הערות ודגשי יישום
1. **מפתח API בקוד:** ב-`GeminiService.java` מוגדר מפתח API קבוע כברירת מחדל. המשתמש יכול לעדכן מפתח משלו בפאנל ההגדרות ב-UI.
2. **עיבוד צללים אדפטיבי מקומי:** שימוש בתמונת אינטגרל (Summed Area Table) ב-`ImageProcessor` מחשב ממוצע מקומי של $25 \times 25$ בזמן קבוע $O(1)$, מה שפתור לחלוטין בעיית קצוות מוצללים בתמונות.
3. **חישוב שטח טופולוגי:** אלגוריתם ההצפה `analyzeGridArea()` פועל ברמת משבצות הרשת (ולא פיקסלים), כך שמשבצות הכלואות בתוך מתווה תמיד מסווגות בדיוק כ**שלמות**.
4. **ביטול טיימרים בטוח:** ב-`onDestroy()` של שתי ה-Activities מבוטלות כל משימות ה-Handler הפעילות (`removeCallbacks()`), מה שמבטיח מניעת דליפות זיכרון בעת סגירת מסך.
