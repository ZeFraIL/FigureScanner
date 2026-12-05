# Class Description: SplashActivity

---

## 1. General Information
- **Class Name:** `SplashActivity`
- **Type:** Android Activity (Screen)
- **Role in Application:** Acts as the welcome launch screen. It displays the application logo, title, and a loading spinner for 4 seconds when the app starts, giving the user a polished, professional entry experience before transitioning to `MainActivity`.
- **Interaction with Other Components:** Interacts with `MainActivity` by launching it via an `Intent` after a 4-second delay.

---

## 2. Variables (Class Fields)

| Name | Type | Purpose | Where Used |
|------|------|---------|------------|
| `SPLASH_DELAY_MS` | `long` (static constant) | Stores the splash screen duration in milliseconds (`4000` ms = 4 seconds). | In `onCreate()` when posting the delayed transition to the Handler. |
| `handler` | `Handler` | Schedules delayed execution of the screen transition task on the main UI thread. | Initialized in `onCreate()`, cleared in `onDestroy()`. |
| `transitionRunnable` | `Runnable` | Contains the code block that starts `MainActivity` and finishes `SplashActivity`. | Scheduled in `onCreate()`, removed in `onDestroy()`. |

---

## 3. Class Methods

### Method Name: `onCreate`
- **Type:** `protected`
- **Return Value:** `void`
- **Parameters:**
  | Name | Type | Description |
  |------|------|-------------|
  | `savedInstanceState` | `Bundle` | Saved state data passed by Android if restoring the Activity. |

- **What the Method Does (Step-by-Step):**
  1. Calls `super.onCreate(savedInstanceState)` to perform standard Activity creation.
  2. Enables edge-to-edge drawing so the layout spans under system status and navigation bars.
  3. Sets the UI content layout from `R.layout.activity_splash`.
  4. Applies window insets padding to accommodate system status/navigation bars.
  5. Instantiates `handler = new Handler(Looper.getMainLooper())`.
  6. Defines `transitionRunnable` to launch `MainActivity` using an `Intent` and call `finish()`.
  7. Posts `transitionRunnable` to `handler` with a 4000 ms delay using `postDelayed()`.

- **When Called:** Called automatically by the Android system when the app is launched.
- **Important Considerations:** Calling `finish()` inside the Runnable ensures that pressing the Back button from `MainActivity` will exit the app rather than returning to the Splash screen.

---

### Method Name: `onDestroy`
- **Type:** `protected`
- **Return Value:** `void`
- **Parameters:** None.
- **What the Method Does:**
  1. Calls `super.onDestroy()`.
  2. Checks if `handler` and `transitionRunnable` are not null.
  3. Calls `handler.removeCallbacks(transitionRunnable)` to cancel any pending timer execution.
- **When Called:** Called automatically by Android when the Activity is destroyed or closed.
- **Important Considerations:** Removing callbacks prevents memory leaks or crashes if the Activity is closed before the 4-second timer completes.

---

## 4. Lifecycle
- **`onCreate()`:** Sets up the layout and starts the 4-second transition timer.
- **`onDestroy()`:** Cleans up pending timer callbacks to avoid memory leaks.

---

## 5. Interface Interaction (UI)
- **UI Elements Used:** `ImageView` (`ivSplashLogo`), `TextView` (app title & subtitle), and `ProgressBar` (loading spinner).
- **Layout File:** `activity_splash.xml`.
- **Connecting Code:** Handled via XML layout definition and `findViewById(R.id.splash_main)` for window insets.

---

## 6. Interaction with Other Components
- **Activity Transitions:** Creates an `Intent(SplashActivity.this, MainActivity.class)` and starts `MainActivity`.

---

## 7. Overall Class Logic
When the app opens, `SplashActivity` displays the logo and title on a dark background. It sets a 4-second timer. When the timer expires, it opens `MainActivity` and closes itself.

---

## 8. Explanation in Simple Words
Imagine `SplashActivity` as the **reception desk** of a hotel. When you walk into the building, the receptionist greets you, shows you the hotel logo, and lets you get comfortable for a brief moment (4 seconds) before guiding you into the main hall (`MainActivity`). Once you enter the main hall, you don't need to return to the reception desk.
