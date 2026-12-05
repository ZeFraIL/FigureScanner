# תיאור המחלקה: DrawingView

---

## 1. מידע כללי
- **שם המחלקה:** `DrawingView`
- **סוג:** Android Custom `View` (רכיב ממשק מותאם אישית)
- **תפקיד באפליקציה:** משמש כמשטח ציור אינטראקטיבי עם רשת, שבו המשתמש מצייר צורות באצבעו. הוא מצייר רשת של 20 קווים, מטפל במחוות מגע, טוען תמונות מעובדות, מבצע ניתוח טופולוגי של הרשת ומדגיש משבצות שלמות (ירוקות) וחלקיות (צהובות) בעת חישוב השטח.
- **אינטראקציה עם רכיבים אחרים:** מוטמע ב-`activity_main.xml`. מנוהל מ-`MainActivity` לניקוי המשטח, טעינת תמונות מעובדות, הדגשת משבצות וקבלת Bitmap להעברה ל-AI.

---

## 2. מחלקות פנימיות

### `CellPos` (מחלקה פנימית לנתונים)
שומרת את קואורדינטות המשבצת ברשת: `col` (מספר עמודה) ו-`row` (מספר שורה).

### `AreaAnalysisResult` (מחלקה פנימית לתוצאות)
מכילה שתי רשימות: `fullCells` (רשימת `CellPos` של משבצות שלמות) ו-`partialCells` (רשימת `CellPos` של משבצות חלקיות).

---

## 3. משתנים (שדות המחלקה)

| שם | סוג | תפקיד | היכן בשימוש |
|-----|-----|-------|-------------|
| `drawPath` | `Path` | שומר את הנתיב הפעיל של מגע האצבע הנוכחי. | ב-`onTouchEvent()` וב-`onDraw()`. |
| `drawPaint` | `Paint` | סגנון ציור קווי המשתמש הכהים (#0F172A, עובי 12f). | ב-`init()` וב-`onDraw()`. |
| `canvasPaint` | `Paint` | סגנון ציור של ה-Bitmap של המשטח. | ב-`onDraw()`. |
| `gridPaint` | `Paint` | סגנון קווי הרשת (#CBD5E1, עובי 2f). | ב-`drawGridLines()`. |
| `fullCellPaint` | `Paint` | סגנון הדגשה ירוקה שקופה למחצה של משבצות שלמות (#A022C55E). | ב-`onDraw()`. |
| `partialCellPaint` | `Paint` | סגנון הדגשה צהובה שקופה למחצה של משבצות חלקיות (#A0EAB308). | ב-`onDraw()`. |
| `drawCanvas` | `Canvas` | משטח ציור אחורי המחובר ל-`canvasBitmap`. | ב-`onSizeChanged()`, `drawGridBackground()`, `loadProcessedPhoto()`. |
| `canvasBitmap` | `Bitmap` | חוצץ תמונה בזיכרון עבור הקווים והרשת. | ב-`onDraw()`, `getBitmap()`, `analyzeGridArea()`. |
| `hasDrawn` | `boolean` | דגל המציין אם קיים ציור על המשטח. | ב-`onTouchEvent()`, `clearCanvas()`, `analyzeGridArea()`. |
| `highlightedFullCells` | `List<CellPos>` | רשימת משבצות שלמות מודגשות בירוק. | ב-`addFullCell()`, `resetAreaHighlights()`, `onDraw()`. |
| `highlightedPartialCells` | `List<CellPos>` | רשימת משבצות חלקיות מודגשות בצהוב. | ב-`addPartialCell()`, `resetAreaHighlights()`, `onDraw()`. |

---

## 4. מתודות המחלקה

### שם המתודה: `init`
- **סוג המתודה:** `private`
- **ערך החזרה:** `void`
- **לוגיקה:** יוצרת אובייקטי מברשות (`drawPaint`, `gridPaint`, `fullCellPaint`, `partialCellPaint`) ונתיבים.

### שם המתודה: `onSizeChanged`
- **סוג המתודה:** `protected`
- **פרמטרים:** `int w`, `int h`, `int oldw`, `int oldh`.
- **לוגיקה:** בעת קביעת ממידי ה-View, יוצרת `canvasBitmap` אחורי ($w \times h$) ומציירת את הרשת הראשונית.

### שם המתודה: `drawGridLines`
- **סוג המתודה:** `private`
- **פרמטרים:** `Canvas canvas`.
- **לוגיקה:** מחשבת גודל צעד `stepY = height / 21f`. מציירת 20 קווים אופקיים ו-$N = \lfloor width / stepY \rfloor$ קווים אנכיים ליצירת משבצות ריבועיות.

### שם המתודה: `loadProcessedPhoto`
- **סוג המתודה:** `public`
- **פרמטרים:** `Bitmap processedBitmap`.
- **לוגיקה:** מנקה הדגשות, מציירת את `processedBitmap` על `drawCanvas`, מוסיפה קווי רשת למעלה, מגדירה `hasDrawn = true` וקוראת ל-`invalidate()`.

### שם המתודה: `onDraw`
- **סוג המתודה:** `protected`
- **פרמטרים:** `@NonNull Canvas canvas`.
- **לוגיקה:** מציירת את `canvasBitmap`, צובעת מלבנים ירוקים עבור `highlightedFullCells`, מלבנים צהובים עבור `highlightedPartialCells` ומציירת את הנתיב הפעיל `drawPath`.

### שם המתודה: `onTouchEvent`
- **סוג המתודה:** `public`
- **פרמטרים:** `MotionEvent event`.
- **לוגיקה:** מטפלת בנגיעות: `ACTION_DOWN` (תחילת קו), `ACTION_MOVE` (המשך קו), `ACTION_UP` (רישום הקו למשטח האחורי, איפוס הנתיב, `hasDrawn = true`, קריאה ל-`performClick()`). קוראת ל-`invalidate()`.

### שם המתודה: `clearCanvas`
- **סוג המתודה:** `public`
- **לוגיקה:** מאפסת הדגשות, צובעת את המשטח בלבן עם רשת, מגדירה `hasDrawn = false`, קוראת ל-`invalidate()`.

### שם המתודה: `addFullCell` ו-`addPartialCell`
- **סוג המתודה:** `public`
- **פרמטרים:** `CellPos cell`.
- **לוגיקה:** מוסיפה את `cell` לרשימה המתאימה וקוראת ל-`invalidate()`, מה שמבטיח הדגשה מיידית של המשבצת במהלך האנימציה.

### שם המתודה: `analyzeGridArea`
- **סוג המתודה:** `public`
- **ערך החזרה:** `AreaAnalysisResult` — מכיל רשימות `fullCells` ו-`partialCells`.
- **לוגיקה:**
  1. מחלקת את המשטח לרשת משבצות בגודל `numCols` x `numRows`.
  2. סורקת פיקסלים בכל משבצת: משבצות עם קווי מתווה ($\ge 4$ פיקסלים) מסומנות כ**חלקיות** (`gridCellState = 1`).
  3. מפעילה **אלגוריתם הצפה (BFS)** מקצוות הרשת החיצוניים. משבצות ריקות נגישות מסומנות כ**חיצוניות** (`gridCellState = 2`).
  4. משבצות הכלואות בתוך טבעת המשבצות החלקיות נשארות `gridCellState = 0` ומסווגות כ**שלמות**!
  5. מחזירה `AreaAnalysisResult(fullCells, partialCells)`.

---

## 5. מחזור חיים
רכיב View מותאם אישית. מחזור החיים מחובר לעיצוב ההורה: `onSizeChanged()` $\rightarrow$ `onDraw()`.

---

## 6. אינטראקציה עם הממשק (UI)
מטפל ישירות במחוות מגע על המסך (`ACTION_DOWN`, `ACTION_MOVE`, `ACTION_UP`).

---

## 7. לוגיקה כללית של המחלקה
`DrawingView` פועל כמו לוח שרטוט דיגיטלי. הוא רושם ציורי אצבע, טוען מתווי תמונות מעובדים, מציג רשת של 20 קווים ומחשב את שטח הצורה בעזרת אלגוריתם הצפה.

---

## 8. הסבר במילים פשוטות
דמיינו את `DrawingView` כעל **דף משבצות אינטראקטיבי של מחברת חשבון**:
1. כשאתם מעבירים אצבע, הוא מותיר עקבות.
2. על הדף משורטטים 20 קווים אופקיים היוצרים משבצות ריבועיות.
3. כשאתם לוחצים על "Calculate Area", הוא מוצא את כל המשבצות שהקו שלכם עבר דרכן (חלקיות — צהובות), ואז מוצא את כל המשבצות הכלואות בתוך הצורה הסגורה שלכם (שלמות — ירוקות), וסופר אותן אחת-אחת!
