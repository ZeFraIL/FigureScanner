# وصف الفئة: DrawingView

---

## 1. معلومات عامة
- **اسم الفئة:** `DrawingView`
- **النوع:** Android Custom `View` (عنصر واجهة مخصص)
- **الدور في التطبيق:** يعمل كلوحة رسم تفاعلية ذات شبكة يرسم عليها المستخدم الأشكال بإصبعه. يرسم شبكة مكونة من 20 خطاً، ويدير إيماءات اللمس، ويحمل الصور المعالجة، ويجري تحليلاً هندسياً للشبكة ويبرز المربعات الكاملة (الخضراء) والجزئية (الصفراء) أثناء حساب المساحة.
- **التفاعل مع المكونات الأخرى:** مدمج في `activity_main.xml`. يدار من `MainActivity` لمسح اللوحة، وتحميل الصور المعالجة، وإبراز المربعات، والحصول على Bitmap لإرساله للذكاء الاصطناعي.

---

## 2. الفئات الداخلية

### `CellPos` (فئة بيانات داخلية)
تحفظ إحداثيات المربع في الشبكة: `col` (رقم العمود) و `row` (رقم السطر).

### `AreaAnalysisResult` (فئة نتائج داخلية)
تحتوي على قائمتين: `fullCells` (قائمة `CellPos` للمربعات الكاملة) و `partialCells` (قائمة `CellPos` للمربعات الجزئية الحدودية).

---

## 3. المتغيرات (حقول الفئة)

| الاسم | النوع | الغرض | أين تُستخدم |
|------|------|-------|-------------|
| `drawPath` | `Path` | يحفظ المسار النشط للمسة الإصبع الحالية. | في `onTouchEvent()` و `onDraw()`. |
| `drawPaint` | `Paint` | نمط رسم خطوط المستخدم الداكنة (#0F172A, السمك 12f). | في `init()` و `onDraw()`. |
| `canvasPaint` | `Paint` | نمط رسم صورة اللوحة. | في `onDraw()`. |
| `gridPaint` | `Paint` | نمط خطوط الشبكة (#CBD5E1, السمك 2f). | في `drawGridLines()`. |
| `fullCellPaint` | `Paint` | نمط الإبراز الأخضر شبه الشفاف للمربعات الكاملة (#A022C55E). | في `onDraw()`. |
| `partialCellPaint` | `Paint` | نمط الإبراز الأصفر شبه الشفاف للمربعات الجزئية (#A0EAB308). | في `onDraw()`. |
| `drawCanvas` | `Canvas` | لوحة رسم خلفية مرتبطة بـ `canvasBitmap`. | في `onSizeChanged()`, `drawGridBackground()`, `loadProcessedPhoto()`. |
| `canvasBitmap` | `Bitmap` | ذاكرة الصورة للخطوط والشبكة. | في `onDraw()`, `getBitmap()`, `analyzeGridArea()`. |
| `hasDrawn` | `boolean` | مؤشر يوضح ما إذا كان هناك رسم على اللوحة. | في `onTouchEvent()`, `clearCanvas()`, `analyzeGridArea()`. |
| `highlightedFullCells` | `List<CellPos>` | قائمة المربعات الكاملة المبرزة بالأخضر. | في `addFullCell()`, `resetAreaHighlights()`, `onDraw()`. |
| `highlightedPartialCells` | `List<CellPos>` | قائمة المربعات الجزئية المبرزة بالأصفر. | في `addPartialCell()`, `resetAreaHighlights()`, `onDraw()`. |

---

## 4. دوال الفئة

### اسم الدالة: `init`
- **نوع الدالة:** `private`
- **القيمة المرجعة:** `void`
- **المنطق:** تنشئ كائنات الفرش (`drawPaint`, `gridPaint`, `fullCellPaint`, `partialCellPaint`) والمسارات.

### اسم الدالة: `onSizeChanged`
- **نوع الدالة:** `protected`
- **المعلمات:** `int w`, `int h`, `int oldw`, `int oldh`.
- **المنطق:** عند تحديد أبعاد الـ View، تنشئ `canvasBitmap` خلفياً ($w \times h$) وترسم الشبكة الأولية.

### اسم الدالة: `drawGridLines`
- **نوع الدالة:** `private`
- **المعلمات:** `Canvas canvas`.
- **المنطق:** تحسب خطوة `stepY = height / 21f`. ترسم 20 خطاً أفقياً و $N = \lfloor width / stepY \rfloor$ خطاً أفقياً لتشكيل مربعات متساوية.

### اسم الدالة: `loadProcessedPhoto`
- **نوع الدالة:** `public`
- **المعلمات:** `Bitmap processedBitmap`.
- **المنطق:** تمسح الإبراز، وترسم `processedBitmap` على `drawCanvas` وتضع خطوط الشبكة فوقها، وتضبط `hasDrawn = true` وتستدعي `invalidate()`.

### اسم الدالة: `onDraw`
- **نوع الدالة:** `protected`
- **المعلمات:** `@NonNull Canvas canvas`.
- **المنطق:** ترسم `canvasBitmap` وتلون المربعات الخضراء لـ `highlightedFullCells` والصفراء لـ `highlightedPartialCells` وترسم المسار النشط `drawPath`.

### اسم الدالة: `onTouchEvent`
- **نوع الدالة:** `public`
- **المعلمات:** `MotionEvent event`.
- **المنطق:** تتعامل مع اللمسات: `ACTION_DOWN` (بداية الخط)، `ACTION_MOVE` (استمرار الخط)، `ACTION_UP` (تسجيل الخط للوحة الخلفية، إعادة ضبط المسار، `hasDrawn = true` والاستدعاء لـ `performClick()`). تستدعي `invalidate()`.

### اسم الدالة: `clearCanvas`
- **نوع الدالة:** `public`
- **المنطق:** تعيد ضبط الإبراز، وتلون اللوحة بالأبيض مع الشبكة، وتضبط `hasDrawn = false` وتستدعي `invalidate()`.

### اسم الدالة: `addFullCell` و `addPartialCell`
- **نوع الدالة:** `public`
- **المعلمات:** `CellPos cell`.
- **المنطق:** تضيف `cell` للقائمة المناسبة وتستدعي `invalidate()` مما يوفر إبرازاً فورياً للمربع أثناء الحركة.

### اسم الدالة: `analyzeGridArea`
- **نوع الدالة:** `public`
- **القيمة المرجعة:** `AreaAnalysisResult` — تحتوي قائمتي `fullCells` و `partialCells`.
- **المنطق:**
  1. تقسم اللوحة لشبكة مربعات `numCols` x `numRows`.
  2. تمسح بكسلات كل مربع: المربعات التي تحتوي خطوطاً ($\ge 4$ بكسل) تصنف كـ **جزئية** (`gridCellState = 1`).
  3. تشغل **خوارزمية تعبئة (BFS)** من الحدود الخارجية للشبكة. المربعات الفارغة الوصول إليها تصنف كـ **خارجية** (`gridCellState = 2`).
  4. المربعات المغلقة داخل حلقة المربعات الجزئية تظل `gridCellState = 0` وتصنف كـ **كاملة**!
  5. تعيد `AreaAnalysisResult(fullCells, partialCells)`.

---

## 5. دورة الحياة
عنصر View مخصص. دورة حياته مرتبطة بالواجهة الأب: `onSizeChanged()` $\rightarrow$ `onDraw()`.

---

## 6. التفاعل مع واجهة المستخدم (UI)
يتعامل مباشرة مع إيماءات اللمس بالإصبع على الشاشة (`ACTION_DOWN`, `ACTION_MOVE`, `ACTION_UP`).

---

## 7. المنطق العام للفئة
يعمل `DrawingView` كـ لوحة رسم رقمية. يسجل الرسومات بالإصبع، ويحمل حدود الصور المعالجة، ويحتفظ بشبكة مكونة من 20 خطاً ويحسب مساحة الشكل بخوارزمية تعبئة.

---

## 8. الشرح بكلمات بسيطة
تخيل `DrawingView` كـ **ورقة مربعات تفاعلية في دفتر رياضيات**:
1. عندما تحرك إصبعك، يترك أثراً.
2. مرسوم على الورقة 20 خطاً أفقياً تشكل مربعات متساوية.
3. عندما تضغط على "Calculate Area"، يجد جميع المربعات التي مر بها خطك (الجزئية — الصفراء)، ثم يجد المربعات المغلقة داخل الشكل (الكاملة — الخضراء)، ويعدها واحدة تلو الأخرى!
