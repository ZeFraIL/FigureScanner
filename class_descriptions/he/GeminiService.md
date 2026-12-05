# תיאור המחלקה: GeminiService

---

## 1. מידע כללי
- **שם המחלקה:** `GeminiService`
- **סוג:** מחלקת שירות רשת (Network Service)
- **תפקיד באפליקציה:** אחראית על תקשורת רשת אסינכרונית מול ה-AI של גוגל, Gemini (`gemini-3.5-flash`), דרך REST API. היא ממירה את תמונת הצורה לטקסט Base64 JPEG, בונה בקשת JSON, שולחת בקשת HTTP POST באמצעות OkHttp3 בתהליך רקע ומפענחת את תשובת ה-AI לזיהוי הצורה הגיאומטרית.
- **אינטראקציה עם רכיבים אחרים:** נקראת מ-`MainActivity` בעת לחיצה על "Recognize Figure (AI)". התוצאות או השגיאות מועברות בחזרה ל-`MainActivity` דרך הממשק `GeminiCallback`.

---

## 2. משתנים (שדות המחלקה)

| שם | סוג | תפקיד | היכן בשימוש |
|-----|-----|-------|-------------|
| `DEFAULT_API_KEY` | `String` (קבוע) | שומר את מפתח ה-API ברירת המחדל של Gemini. | בשימוש אם המשתמש לא הזין מפתח משלו בהגדרות. |
| `DEFAULT_MODEL` | `String` (קבוע) | שומר את שם הדגם (`gemini-3.5-flash`). | בשימוש בכתובת ה-URL של בקשת הרשת. |

---

## 3. ממשק פנימי: `GeminiCallback`

```java
public interface GeminiCallback {
    void onSuccess(String responseText);
    void onError(String errorMessage);
}
```
- **תפקיד:** ממשק החזרה (Callback) להעברת תשובת הטקסט של ה-AI או הודעת שגיאה לשרשור ה-UI הראשי ב-`MainActivity`.

---

## 4. מתודות המחלקה

### שם המתודה: `analyzeFigureImage`
- **סוג המתודה:** `public static`
- **ערך החזרה:** `void`
- **פרמטרים:**
  | שם | סוג | תיאור |
  |-----|-----|-------|
  | `bitmap` | `Bitmap` | תמונת הצורה לניתוח ב-Gemini AI. |
  | `apiKey` | `String` | מפתח API (אם ריק, נלקח `DEFAULT_API_KEY`). |
  | `modelName` | `String` | שם הדגם (אם ריק, נלקח `DEFAULT_MODEL`). |
  | `callback` | `GeminiCallback` | ממשק להעברת התוצאה ל-UI. |

- **מה המתודה עושה (שלב אחר שלב):**
  1. יוצרת `ExecutorService` בעל שרשור יחיד ו-`Handler(Looper.getMainLooper())`.
  2. מפעילה משימת רקע בשרשור הנפרד.
  3. מקטינה את ה-Bitmap לגודל מרבי של 1024 פיקסלים וממירה אותו למחרוזת Base64 JPEG דרך `bitmapToBase64()`.
  4. בונה הנחיה (Prompt) לסיווג צורות: משולש (3), מרובע (4), מחומש (5), משושה (6), משובע (7) או מצולע כללי (8+).
  5. בונה מטען JSON עם ההנחיה והתמונה בפורמט Base64.
  6. מגדירה לקוח `OkHttpClient` עם השהיה מרבית של 30 שניות ויוצרת בקשת HTTP POST ל-API של Gemini.
  7. מבצעת את בקשת הרשת. בהצלחה, מפענחת את מועמדי ה-JSON ומעבירה את הטקסט דרך `callback.onSuccess()`.
  8. בשגיאת רשת או תשובה, מפענחת את הטקסט ומעבירה הודעה דרך `callback.onError()`.
  9. בבלוק `finally` סוגרת את ה-`ExecutorService`.

- **מתי מופעלת:** בעת לחיצה על הכפתור "Recognize Figure (AI)" ב-`MainActivity`.
- **חשוב להבין:** ביצוע בקשת הרשת בתוך `ExecutorService` מונע את קפיאת הממשק (ANR). השימוש ב-`Handler.post()` מבטיח עדכון בטוח של ה-UI בשרשור הראשי.

---

### שם המתודה: `bitmapToBase64`
- **סוג המתודה:** `private static`
- **ערך החזרה:** `String` — מחרוזת Base64 JPEG.
- **פרמטרים:** `Bitmap bitmap`.
- **לוגיקה:** משנה את גודל ה-Bitmap ל-1024 פיקסלים, דוחסת לפורמט JPEG (איכות 85) לתוך `ByteArrayOutputStream` וממירה ל-Base64.

---

### שם המתודה: `resizeBitmap`
- **סוג המתודה:** `private static`
- **ערך החזרה:** `Bitmap` — Bitmap מוקטן.
- **פרמטרים:** `Bitmap original`, `int maxDimension`.
- **לוגיקה:** שומרת על פרופורציות בעת הקטנת תמונות הגדולות מ-`maxDimension`.

---

### שם המתודה: `parseErrorMessage`
- **סוג המתודה:** `private static`
- **ערך החזרה:** `String` — טקסט שגיאה מובן.
- **פרמטרים:** `String rawJson`.
- **לוגיקה:** מחלצת את השדה `error.message` מתוך תשובת ה-JSON של ה-API.

---

## 5. מחזור חיים
מחלקת עזר סטטית, ללא מחזור חיים של אנדרואיד.

---

## 6. אינטראקציה עם הממשק (UI)
אינה מתקשרת ישירות עם רכיבי UI. משתמשת ב-`GeminiCallback` להעברת התשובה ל-`MainActivity`, שמעדכנת את הלוח התחתון `BottomSheetDialog`.

---

## 7. אינטראקציה עם רכיבים אחרים
שולחת בקשות HTTP POST דרך האינטרנט ל-REST API של Google Gemini באמצעות ספריית OkHttp3.

---

## 8. לוגיקה כללית של המחלקה
`GeminiService` מקבלת תמונה, אורזת אותה בבקשת JSON עם הנחיות גיאומטריות, שולחת ל-Gemini AI דרך האינטרנט, מקבלת תשובה ומעבירה אותה בחזרה ל-`MainActivity`.

---

## 9. הסבר במילים פשוטות
דמיינו את `GeminiService` כעל **שליח בינלאומי**:
1. אתם מוסרים לו ציור של צורה (`Bitmap`).
2. הוא אורז את הציור במעטפה חתומה (`Base64 JSON`) ושולח אותה לפרופסור במעבדות גוגל (`Gemini API`).
3. השליח טס במטוס בתהליך רקע, בזמן שאתם ממשיכים להשתמש באפליקציה ללא עיכובים.
4. כשהפרופסור מחזיר תשובה, השליח מביא את המכתב ומוסר אותו ישירות למסך שלכם (`MainActivity`).
