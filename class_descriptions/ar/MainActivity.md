# وصف الفئة: MainActivity

---

## 1. معلومات عامة
- **اسم الفئة:** `MainActivity`
- **النوع:** Android Activity (شاشة التحكم الرئيسية)
- **الدور في التطبيق:** متحكم الواجهة والمنطق الرئيسي. يدير التبديل بين الأوضاع (الرسم، الكاميرا، المعرض)، ومعالجة صور الكاميرا والمعرض، ومؤقت حركة المساحة (500 ميلي ثانية) وعرض اللوحة السفلية المنزلقة مع إجابة الذكاء الاصطناعي.
- **التفاعل مع المكونات الأخرى:**
  - يدير لوحة الرسم `DrawingView`.
  - يستدعي `ImageProcessor` للتحويل الثنائي للصور.
  - يستدعي `GeminiService` لإرسال الصور لـ Gemini AI.
  - يعرض النتائج في `BottomSheetDialog`.

---

## 2. المتغيرات (حقول الفئة)

| الاسم | النوع | الغرض | أين تُستخدم |
|------|------|-------|-------------|
| `MODE_DRAW`, `MODE_CAMERA`, `MODE_GALLERY` | `int` (ثوابت) | معرفات الأوضاع (`0`, `1`, `2`). | في `setMode()` ومعالجة الأحداث. |
| `currentMode` | `int` | الوضع النشط (`MODE_DRAW` افتراضياً). | في منطق الأوضاع، حساب المساحة والتعرف. |
| `btnModeDraw`, `btnModeCamera`, `btnModeGallery` | `MaterialButton` | أزرار التبديل بين الأوضاع. | في `initViews()`, `setupListeners()`, `updateModeButtonStyles()`. |
| `drawingView` | `DrawingView` | لوحة الرسم التفاعلية ذات الشبكة. | في `initViews()`, حساب المساحة، تحميل الصور. |
| `ivPhoto` | `ImageView` | حاوية معاينة الصور الأصلية. | في `initViews()`, `displayOriginalPhoto()`, تبديل الأوضاع. |
| `tvImagePlaceholder` | `TextView` | نص التوجيه عند فراغ اللوحة. | في `setMode()`, عرض الصور. |
| `btnClearCanvas` | `MaterialButton` | زر مسح اللوحة. | في `setupListeners()`, مسح اللوحة. |
| `cardAreaStats`, `tvFullCount`, `tvPartialCount`, `tvTotalArea` | `CardView`, `TextView` | لوحة عدادات المساحة. | في `resetAreaCounters()`, `runAreaCalculationAnimation()`. |
| `tvSettingsToggle`, `layoutSettings`, `etApiKey`, `etModelName` | `TextView`, `LinearLayout`, `EditText` | لوحة إعدادات API القابلة للتوسيع. | في `initViews()`, `setupListeners()`, `recognizeFigure()`. |
| `cameraBitmap`, `galleryBitmap` | `Bitmap` | ذاكرة صور الكاميرا والمعرض. | عند الالتقاط، تبديل الأوضاع، والتعرف. |
| `photoUri` | `Uri` | مسار Uri مؤقت من FileProvider لالتقاط الصور. | في `launchCamera()`, `takePictureLauncher`. |
| `resultBottomSheetDialog`, `pbBottomSheet`, `tvBottomSheetResult`, `btnBottomSheetClose` | `BottomSheetDialog`, `ProgressBar`, `TextView`, `Button` | اللوحة السفلية المنزلقة لعرض نتائج الذكاء الاصطناعي. | في `initBottomSheetDialog()`, `recognizeFigure()`. |
| `animationHandler`, `animationRunnable` | `Handler`, `Runnable` | مؤقت 500 ميلي ثانية لحركة المربعات لحساب المساحة. | في `stopAreaAnimation()`, `runAreaCalculationAnimation()`. |
| `takePictureLauncher` | `ActivityResultLauncher<Uri>` | مشغل التقاط الصور بالكاميرا. | في `launchCamera()`, يعالج نتيجة الصورة. |
| `requestPermissionLauncher` | `ActivityResultLauncher<String>` | مشغل طلب إذن CAMERA. | في `checkPermissionAndLaunchCamera()`. |
| `galleryLauncher` | `ActivityResultLauncher<String>` | مشغل اختيار الصور من المعرض. | في `setupListeners()`, يعالج نتيجة المعرض. |

---

## 3. دوال الفئة

### اسم الدالة: `onCreate`
- **نوع الدالة:** `protected`
- **المعلمات:** `Bundle savedInstanceState`.
- **المنطق:** يفعل EdgeToEdge، ويحمل `activity_main.xml` ويضبط الهوامش، ويستدعي `initViews()`, `setupListeners()` ويضبط الوضع `setMode(MODE_DRAW)`.

### اسم الدالة: `initViews`
- **نوع الدالة:** `private`
- **المنطق:** يربط عناصر الواجهة عبر `findViewById()`، ويضبط المفاتيح الافتراضية ويهيئ `BottomSheetDialog`.

### اسم الدالة: `initBottomSheetDialog`
- **نوع الدالة:** `private`
- **المنطق:** يحمل `dialog_result_bottom_sheet.xml` وينشئ `BottomSheetDialog` ويربط ProgressBar و TextView وزر الإغلاق.

### اسم الدالة: `setupListeners`
- **نوع الدالة:** `private`
- **المنطق:** يوصل مستمعي الضغط بأزرار الأوضاع والمسح والإعدادات وحساب المساحة والتعرف.

### اسم الدالة: `setMode`
- **نوع الدالة:** `private`
- **المعلمات:** `int mode`.
- **المنطق:** يوقف الحركة، ويحدث أنماط الأزرار، ويعرض/يخفي اللوحة أو الصورة حسب `mode`.

### اسم الدالة: `displayOriginalPhoto`
- **نوع الدالة:** `private`
- **المعلمات:** `Bitmap rawBitmap`.
- **المنطق:** يعرض الصورة الملونة الأصلية في `ivPhoto` مخفياً النص واللوحة.

### اسم الدالة: `startAreaCalculation`
- **نوع الدالة:** `private`
- **المنطق:**
  - في `MODE_DRAW`: يفحص الرسم ويشغل `runAreaCalculationAnimation()`.
  - في `MODE_CAMERA` / `MODE_GALLERY`: ينفذ `ImageProcessor.binarizeAdaptive()` في الخلفية، ويحمل الحدود لـ `drawingView` ويشغل `runAreaCalculationAnimation()`.

### اسم الدالة: `runAreaCalculationAnimation`
- **نوع الدالة:** `private`
- **المنطق:**
  1. يوقف الحركة السابقة ويعيد ضبط العدادات.
  2. يستدعي `drawingView.analyzeGridArea()` للحصول على `fullCells` و `partialCells`.
  3. يمرر `animationRunnable` إلى `animationHandler`:
     - كل 500 ميلي ثانية يضيف 1 **مربع كامل** (أخضر) ويحدث `tvFullCount`.
     - ثم يضيف 1 **مربع جزئي** (أصفر) كل 500 ميلي ثانية ويحدث `tvPartialCount`.
     - يحسب المساحة الإجمالية: $Area = Full + \frac{Partial}{2}$ ويعرض النتيجة في `tvTotalArea`.

### اسم الدالة: `recognizeFigure`
- **نوع الدالة:** `private`
- **المنطق:** يأخذ الـ Bitmap النشط، ويفتح `BottomSheetDialog` مع مؤشر التحميل، ويستخرج مفتاح API واسم النموذج ويستدعي `GeminiService.analyzeFigureImage()`. عند النجاح/الخطأ يحدث `tvBottomSheetResult` بنص منسق.

### اسم الدالة: `checkPermissionAndLaunchCamera` و `launchCamera`
- **نوع الدالة:** `private`
- **المنطق:** يفحص إذن `CAMERA`. إذا تم منحه — ينشئ ملفاً مؤقتاً في `getCacheDir()` ويحصل على Uri من FileProvider ويشغل `takePictureLauncher`.

---

## 4. دورة الحياة
- **`onCreate()`:** يهيئ عناصر الواجهة، والمستمعين والإعدادات واللوحة السفلية.
- **`onDestroy()`:** يستدعي `stopAreaAnimation()` لإلغاء مؤشرات Handler المفعلة وتجنب تسريب الذاكرة.

---

## 5. التفاعل مع واجهة المستخدم (UI)
- أزرار الأوضاع (`btnModeDraw`, `btnModeCamera`, `btnModeGallery`).
- لوحة الرسم (`DrawingView`) ومعاينة الصورة (`ImageView`).
- زر المسح (`btnClearCanvas`).
- لوحة عدادات المساحة (`tvFullCount`, `tvPartialCount`, `tvTotalArea`).
- الأزرار الرئيسية (`btnCalculateArea`, `btnRecognize`).
- اللوحة السفلية `BottomSheetDialog`.

---

## 6. التفاعل مع المكونات الأخرى
- الكاميرا عبر `ActivityResultContracts.TakePicture()`.
- المعرض عبر `ActivityResultContracts.GetContent()`.
- التكامل مع `ImageProcessor` للتحويل الثنائي و `GeminiService` للذكاء الاصطناعي.

---

## 7. المنطق العام للفئة
يعمل `MainActivity` كـ مخرج العرض: يوجه مدخلات المستخدم (الرسم، الكاميرا، المعرض) للوحة العمل، ويدير حركة حساب المساحة، ويعالج الصور ويتواصل مع Gemini AI.

---

## 8. الشرح بكلمات بسيطة
تخيل `MainActivity` كـ **مخرج الفيلم**:
1. عندما تضغط على زر (Draw, Camera, Gallery)، يغير المخرج الديكور على المسرح.
2. عندما تضغط على "Calculate Area"، يشغل المخرج ساعة إيقاف كل 500 ميلي ثانية، ويعطي أمراً للوحة الرسم بإضاءة مربع أخضر واحد في كل مرة، ثم المربعات الصفراء، مع تحديث العدادات على الشاشة!
3. عندما تضغط على "Recognize Figure"، يرسل المخرج اللقطة لبروفيسور الذكاء الاصطناعي، ويفتح نافذة سفلية ("Bottom Sheet") ويظهر لك إجابة البروفيسور!
