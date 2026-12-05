# Class Description: LocaleHelper

---

## 1. General Information
- **Class Name:** `LocaleHelper`
- **Type:** Helper Utility Class
- **Role in Application:** Manages locale configurations and language persistence across the application. Saves the user's selected language in `SharedPreferences` and dynamically updates the Android `Configuration` context so string resources adapt to the chosen language.
- **Interaction with Other Components:** Called by `LanguageActivity` when a user selects a language, and by `SplashActivity` and `MainActivity` inside `attachBaseContext()` to apply saved locale on startup.

---

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where Used |
|------|------|---------|------------|
| `PREFS_NAME` | `String` (static constant) | Name of `SharedPreferences` file (`"app_settings"`). | In `getSavedLanguage()` and `persistLanguage()`. |
| `KEY_LANGUAGE` | `String` (static constant) | Key for stored language code (`"selected_language"`). | In `getSavedLanguage()` and `persistLanguage()`. |
| `LANG_ENGLISH`, `LANG_RUSSIAN`, `LANG_UKRAINIAN`, `LANG_POLISH`, `LANG_CZECH` | `String` (static constants) | Supported language codes (`"en"`, `"ru"`, `"uk"`, `"pl"`, `"cs"`). | Across app for language identification. |

---

## 3. Class Methods

### Method Name: `setLocale`
- **Type:** `public static`
- **Return Value:** `Context` — context updated with the new `Locale`.
- **Parameters:** `Context context`, `String language`.
- **Logic:** Persists selected language to `SharedPreferences` via `persistLanguage()`, then updates app resources via `updateResources()`.

### Method Name: `getSavedLanguage`
- **Type:** `public static`
- **Return Value:** `String` — stored language code (defaults to `"en"`).
- **Parameters:** `Context context`.
- **Logic:** Reads `"selected_language"` key from `SharedPreferences`.

### Method Name: `updateResources`
- **Type:** `public static`
- **Return Value:** `Context` — context updated with new locale.
- **Parameters:** `Context context`, `String language`.
- **Logic:** Creates a `Locale` object for `language`, updates `Configuration.setLocales()`, and returns a new configuration context (`createConfigurationContext`).

---

## 4. Explanation in Simple Words
`LocaleHelper` is like a **translator assistant**:
It remembers which language you chose (`SharedPreferences`) and makes sure every sign and button in the app speaks that language whenever you open a new screen.
