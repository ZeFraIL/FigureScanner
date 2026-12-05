# סקירת ארכיטקטורה: סורק הצורות (Figure Scanner)

ברוכים הבאים למדריך הארכיטקטורה של אפליקציית **סורק הצורות** (Figure Scanner)! מסמך זה מסביר כיצד האפליקציה בנויה וכיצד רכיביה עובדים יחד.

---

## 1. התמונה הכללית

**סורק הצורות** היא אפליקציית Android לימודית המיועדת להוראת גיאומטריה ותכנות נייד. היא מאפשרת לתלמידים לצייר צורות גיאומטריות על משטח רשת אינטראקטיבי, לצלם צורות שמצוירות על נייר או לבחור תמונה מהגלריה. האפליקציה מחשבת שלב אחר שלב את שטח הצורה במשבצות בעזרת אנימציה של 500 מילי-שניות ושולחת את הציור לבינה המלאכותית Gemini של גוגל כדי לזהות את סוג הצורה (משולש, מרובע, מחומש, משושה, משובע או מצולע כללי).

### אנלוגיה מהחיים: סדנת מתמטיקה
חשבו על הפרויקט כעל **סדנת מתמטיקה**:
* **אולם התצוגה (Activities ו-Layouts):** מציג למשתמש כפתורים, כותרות ופקדים.
* **שולחן השרטוט (DrawingView):** מחברת משבצות אינטראקטיבית שבה התלמיד מצייר או צופה בצורות.
* **העוזר (ImageProcessor ו-GeminiService):** מנקה צללים מתמונות ומקשר אל מומחה ה-AI בענן.

חלוקת הקוד לחלקים אלה שומרת על הפרויקט נקי, מסודר וקל לתחזוקה!

---

## 2. סקירת תיקיות וקבצים

כל קבצי ה-Java המרכזיים נמצאים בחבילה `zeev.fraiman.figurescanner`:

* **`SplashActivity.java` (מסך פתיחה):**
  מציג את לוגו ושם האפליקציה בבהפעלה למשך 4 שניות לפני המעבר למסך המרכזי.
* **`MainActivity.java` (מרכז השליטה הראשי):**
  מנהל את פעולות המשתמש, מעבר בין מצבים (ציור, מצלמה, גלריה), לחיצות כפתורים, אנימציות ותצוגת תוצאות ה-AI בלוח תחתון נשלף.
* **`DrawingView.java` (משטח ציור אינטראקטיבי עם רשת):**
  רכיב View מותאם אישית שמצייר רשת של 20 קווים, קולט נגיעות אצבע, מבצע ניתוח טופולוגי של השטח ומדגיש משבצות שלמות וחלקיות.
* **`ImageProcessor.java` (רכיב עיבוד תמונות):**
  מפעיל בינריזציה אדפטיבית מקומית על תמונות מהמצלמה או מהגלריה, מסיר צללים מהנייר ומבודד את קווי המתווה של הצורה.
* **`GeminiService.java` (שירות תקשורת ענן עם ה-AI):**
  שולח תמונות של הצורה ל-REST API של Gemini (`gemini-3.5-flash`) בתהליך רקע ומפענח את התשובה.
* **`res/layout/` (עיצובי ממשק משתמש):**
  קבצי XML המגדירים את סידור הרכיבים על המסך (`activity_splash.xml`, `activity_main.xml`, `dialog_result_bottom_sheet.xml`).
* **`res/values/strings.xml` (משאבי טקסט):**
  מכיל את כל הטקסטים של האפליקציה בשפה האנגלית.

---

## 3. קשרים ואינטראקציות בין הרכיבים

### תרחיש 1: אנימציית חישוב שטח שלב אחר שלב
```text
המשתמש לוחץ על "Calculate Area"
   │
   ▼
[MainActivity.java]  ──▶  קורא ל-analyzeGridArea() ב-[DrawingView.java]
   │                                   │
   │                                   ▼
   │                         מבצע הצפה לפי רשת (Flood Fill)
   │                                   │
   │  ◀────────────────────────────────┘ מחזיר משבצות שלמות וחלקיות
   │
   ▼
[MainActivity.java]  ──▶  מפעיל טיימר Handler (השהיה של 500 מילי-שניות)
   │                                   │
   ▼                                   ▼
מעדכן מונים על המסך           קורא ל-addFullCell() ול-addPartialCell()
🟩 Full: N                   מדגיש משבצות בירוק וצהוב על המשטח!
🟨 Partial: M
```

### תרחיש 2: זיהוי צורה בעזרת בינה מלאכותית (AI)
```text
המשתמש לוחץ על "Recognize Figure (AI)"
   │
   ▼
[MainActivity.java]  ──▶  מחלץ Bitmap מ-[DrawingView.java]
   │
   ▼
מציג לוח תחתון Bottom Sheet עם מחוון טעינה
   │
   ▼
[GeminiService.java]  ──▶  ממיר Bitmap ל-Base64 ושולח בקשת POST ל-Gemini API
   │
   ▼
מקבל תשובת JSON מ-Gemini AI
   │
   ▼
[MainActivity.java]  ──▶  מעדכן את הטקסט בלוח התחתון בתשובת ה-AI!
```

---

## 4. דוגמת קוד מעשית

### תרחיש: חישוב שטח הצורה על הרשת

1. **פעולת המשתמש:** המשתמש לוחץ על הכפתור **"Calculate Area"** ב-`MainActivity.java`.
2. **הפעלת הניתוח:** `MainActivity.java` קורא למתודה `drawingView.analyzeGridArea()`:

```java
private void startAreaCalculation() {
    DrawingView.AreaAnalysisResult result = drawingView.analyzeGridArea();
    runAreaCalculationAnimation();
}
```

3. **סיווג טופולוגי של משבצות:** ב-`DrawingView.java`, המתודה `analyzeGridArea()` מסווגת משבצות שכוללות קווים כ**חלקיות**, מפעילה אלגוריתם הצפה מקצוות המסך ומזהה משבצות פנימיות כלואות כ**שלמות**:

```java
public AreaAnalysisResult analyzeGridArea() {
    // 1. זיהוי משבצות חלקיות עם קווי מתווה
    // 2. אלגוריתם הצפה BFS מקצוות הרשת
    // 3. משבצות פנימיות כלואות -> משבצות שלמות
    return new AreaAnalysisResult(fullCells, partialCells);
}
```

4. **אנימציה של 500 מילי-שניות:** `MainActivity.java` משתמש ב-`Handler` כדי להוסיף משבצות אחת אחרי השנייה בכל 500 מילי-שניות:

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

## 5. מילון מונחים

1. **Activity (אקטיביטי):** מסך יחיד באפליקציית אנדרואיד שבו המשתמש פועל.
2. **View (רכיב תצוגה):** אלמנט יסוד בממשק המשתמש (כפתור, טקסט או משטח ציור).
3. **Bitmap (מפת סיביות):** תמונה דיגיטלית המיוצגת כרשת של פיקסלים צבעוניים.
4. **Flood Fill (אלגוריתם הצפה):** אלגוריתם לסריקת גרף המשמש לזיהוי אזורים רציפים ברשת.
5. **Handler (מנהל אירועים בדחייה):** מנגנון באנדרואיד להרצת קוד לאחר השהיית זמן.
6. **API (ממשק תכנות יישומים):** אוסף חוקים המאפשר לאפליקציה לתקשר עם שירותי ענן (Gemini AI).
7. **Bottom Sheet (לוח תחתון נשלף):** חלונית נשלפת מתחתית המסך להצגת מידע.
