# Class Description: LanguageActivity

---

## 1. General Information
- **Class Name:** `LanguageActivity`
- **Type:** Android Activity (Language Selection Screen)
- **Role in Application:** Manages interface language selection immediately after the Splash screen. Displays a 6-second countdown timer (`CountDownTimer`) defaulting to English if the user makes no selection. Allows switching between English, Russian, Ukrainian, Polish, and Czech.
- **Interaction with Other Components:** Receives transition from `SplashActivity`. Uses `LocaleHelper` to persist selected locale in `SharedPreferences`, then transitions to `MainActivity`.

---

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where Used |
|------|------|---------|------------|
| `COUNTDOWN_DURATION_MS` | `long` (constant) | Duration of countdown timer (`6000` ms = 6 seconds). | In `startCountdown()`. |
| `COUNTDOWN_INTERVAL_MS` | `long` (constant) | Interval for timer tick updates (`1000` ms = 1 second). | In `startCountdown()`. |
| `tvCountdown` | `TextView` | Displays live countdown timer message. | In `initViews()`, `startCountdown()`. |
| `countDownTimer` | `CountDownTimer` | Manages 6-second countdown. | In `startCountdown()`, `selectLanguage()`, `onDestroy()`. |
| `hasSelectedLanguage` | `boolean` | Flag preventing duplicate language selections or race conditions. | In `selectLanguage()`, `onFinish()`. |

---

## 3. Class Methods

### Method Name: `onCreate`
- **Type:** `protected`
- **Return Value:** `void`
- **Parameters:** `Bundle savedInstanceState`.
- **Logic:** Enables EdgeToEdge layout, sets content view `R.layout.activity_language`, binds views in `initViews()`, attaches listeners in `setupListeners()`, and starts the 6-second countdown timer.

### Method Name: `startCountdown`
- **Type:** `private`
- **Return Value:** `void`.
- **Logic:** Instantiates `CountDownTimer` for 6000 ms. Every second (`onTick`), updates `tvCountdown` with remaining time (`secondsLeft`). Upon completion (`onFinish`), if no language was selected, auto-selects English.

### Method Name: `selectLanguage`
- **Type:** `private`
- **Return Value:** `void`.
- **Parameters:** `String langCode` (e.g., `"en"`, `"ru"`, `"uk"`, `"pl"`, `"cs"`).
- **Logic:** Cancels `countDownTimer`, invokes `LocaleHelper.setLocale(this, langCode)` to update `SharedPreferences` and app resources, launches `MainActivity` via `Intent`, and finishes `LanguageActivity`.

---

## 4. Lifecycle
- **`onCreate()`:** Initializes UI, listeners, and starts countdown timer.
- **`onDestroy()`:** Cancels `countDownTimer` to prevent memory leaks or background callbacks.

---

## 5. Explanation in Simple Words
Think of `LanguageActivity` as an **airport info desk**:
When you arrive, it asks which language you want to speak. It gives you 6 seconds to tap your language (English, Russian, Ukrainian, Polish, Czech). If you don't choose, it defaults to English and welcomes you into the main hall (`MainActivity`).
