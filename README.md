# ReferenceAndroid — Test Assignment

Android test automation project for the ABN AMRO automation engineering assessment.
Built with Kotlin, Espresso, Robolectric, and a Page Object Model structure.

---

## Project Setup

### Requirements

| Tool | Version |
|---|---|
| Android Studio | Hedgehog or newer |
| Java | **JDK 11** (max JDK 15) — see note below |
| Android SDK | API 29 (installed via SDK Manager) |
| Gradle | 6.7.1 (managed by the Gradle wrapper — no manual install needed) |

**Java version requirement:** This project uses Gradle 6.7.1 and AGP 4.0.1, which are **incompatible with Java 16+**.
> Starting from Java 16, the JVM enforces strong module encapsulation and blocks internal JDK reflection

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/Amorte89/testersassessment-ABN-AMRO-.git
   cd testersassessment-ABN-AMRO-
   ```

2. **Open in Android Studio**
   `File → Open` and select the project root folder.

3. **Sync Gradle**
   Android Studio will prompt to sync automatically. If not: `File → Sync Project with Gradle Files`.

4. **Install an emulator** (required for E2E tests only)
   `Tools → Device Manager → Create Device`
   Recommended: Pixel 2, API 29.

---

## Running Tests

### E2E Instrumented Tests (Espresso)

Require a connected device or a running emulator.

**Via Android Studio:**
Right-click `MainActivityTest.kt` → **Run 'MainActivityTest'**

**Via command line:**
```bash
./gradlew connectedDebugAndroidTest
```

Results are saved to:
```
app/build/outputs/androidTest-results/connected/
app/build/reports/androidTests/connected/index.html
```

---

### Unit Tests (Robolectric)

Run entirely on the JVM — no device or emulator needed.

**Via Android Studio:**
Right-click `MainActivityUnitTest.kt` → **Run 'MainActivityUnitTest'**

**Via command line:**
```bash
./gradlew testDebug
```

Results are saved to:
```
app/build/reports/tests/testDebugUnitTest/index.html
```

---

### Where tests are stored

```
app/src/
│
├── androidTest/java/com/abnamro/apps/referenceandroid/
│   │
│   ├── MainActivityTest.kt              ← E2E Espresso tests (9 tests)
│   │
│   ├── rules/
│   │   └── AnimationsDisabledRule.kt   ← JUnit rule: disables device animations
│   │
│   ├── screens/
│   │   └── MainScreen.kt               ← Page Object: elements, actions, assertions
│   │
│   ├── utils/
│   │   ├── WaitActions.kt              ← waitForView helper for transient UI
│   │   └── DeviceActions.kt            ← Screen rotation helpers
│   │
│   └── data/
│       └── TestStrings.kt              ← Centralised expected UI strings
│
└── test/java/com/abnamro/apps/referenceandroid/
    └── MainActivityUnitTest.kt          ← Robolectric unit tests (9 tests)

features/
└── main_screen.feature                  ← BDD test cases in Gherkin format
```

---

### E2E Tests — `MainActivityTest.kt`

| Test | Description |
|---|---|
| `appLaunch_toolbarIsVisible` | Toolbar is rendered on screen at launch |
| `appLaunch_toolbarShowsCorrectTitle` | Toolbar displays "ReferenceAndroid" |
| `appLaunch_helloWorldTextIsDisplayed` | "Hello World!" text is visible after fragment loads |
| `appLaunch_fabIsVisible` | FAB is visible in the bottom-right corner |
| `optionsMenu_settingsItemIsDisplayedWithCorrectText` | Overflow menu opens and shows "Settings" item |
| `fabClick_snackbarHasCorrectMessage` | Tapping FAB shows Snackbar with correct message |
| `screenRotation_helloWorldTextRemainsVisible` | "Hello World!" survives Activity recreation on rotation |
| `screenRotation_fabRemainsVisible` | FAB remains visible in landscape orientation |
| `screenRotation_fabIsClickable` | FAB is enabled and functional in landscape orientation |

### Unit Tests — `MainActivityUnitTest.kt`

| Test | Description |
|---|---|
| `activity_createsSuccessfully` | Activity is not null after onCreate completes |
| `activity_isNotFinishedOnStart` | Activity does not call finish() on itself at startup |
| `toolbar_isSetAsSupportActionBar` | setSupportActionBar() is called with a valid Toolbar |
| `toolbar_hasCorrectTitle` | Action bar title matches the app_name string resource |
| `toolbar_isPresentInLayout` | Toolbar view exists in the inflated layout |
| `optionsMenu_settingsItemIsHandledAndReturnsTrue` | Settings menu click returns true (event consumed) |
| `optionsMenu_unknownItemDelegatesToSuperAndReturnsFalse` | Unknown menu items delegate to super and return false |
| `fab_isPresentInLayout` | FAB view exists in the inflated layout |
| `fab_isVisible` | FAB has visibility VISIBLE on launch |

### BDD Scenarios — `features/main_screen.feature`

All 9 E2E test cases are documented in Gherkin `Given / When / Then` format in
`features/main_screen.feature`. This file serves as human-readable test case
documentation independent of the implementation.

---

## Architecture

The test code follows the **Page Object Model** pattern:

- **Tests** (`MainActivityTest`) contain only test intent — no selectors or Espresso calls
- **Screen** (`MainScreen`) owns all element locators, user actions, and assertions
- **Data** (`TestStrings`) holds hardcoded strings from app code — change once, fixed everywhere
- **Utils** (`WaitActions`, `DeviceActions`) provide reusable helpers shared across screens

---

## CI

A `Jenkinsfile` is included in the project root. It runs on a Jenkins agent labelled `qtest` and executes:

1. `assembleDebug` — builds the app APK
2. `assembleDebugAndroidTest` — builds the test APK
3. Starts an Android emulator (`AVD_NAME=Pixel_API_29`)
4. `connectedDebugAndroidTest` — runs all Espresso tests
5. Publishes JUnit XML results and archives test artifacts

To create the required AVD on the agent:
```bash
avdmanager create avd \
  -n "Pixel_API_29" \
  -k "system-images;android-29;google_apis;x86" \
  --device "pixel_2"
```

---

## Changelog — All Changes Since the Beginning

### Build & Configuration

| File | Change | Reason |
|---|---|---|
| `build.gradle` (root) | `jcenter()` → `mavenCentral()` in all repository blocks | JCenter was shut down in 2021 |
| `build.gradle` (root) | detekt plugin `1.0.0.RC6-3` → `1.23.8` | Old version no longer available in any repository |
| `build.gradle` (root) | `detekt {}` block rewritten — `toolVersion`, `source.setFrom()`, `config.setFrom()` | The `profile()` DSL was removed in detekt stable releases |
| `gradle/wrapper/gradle-wrapper.properties` | Gradle `6.1.1` → `6.7.1` | Detekt 1.23.x requires Gradle 6.7.1+ minimum |
| `gradle.properties` | Added `android.jetifier.blacklist=bcprov-jdk15on` | BouncyCastle 1.68 (pulled by Robolectric) is compiled with Java 15 — Jetifier in AGP 4.0.1 cannot process it |
| `app/build.gradle` | Added `testOptions { unitTests { includeAndroidResources = true } }` | Required for Robolectric to access app layouts and string resources |
| `app/build.gradle` | Added `robolectric:4.6.1`, `androidx.test:core:1.3.0`, `androidx.test.ext:junit:1.1.2` | Dependencies needed for JVM unit tests |

### CI

| File | Change | Reason |
|---|---|---|
| `Jenkinsfile` | Removed incorrect `dir("ReferenceAndroid")` wrapper from Stage 1 | Subdirectory does not exist — caused build failure |
| `Jenkinsfile` | Added `assembleDebugAndroidTest` stage | Builds the Espresso test APK separately |
| `Jenkinsfile` | Added emulator start stage with boot polling | `connectedDebugAndroidTest` requires a running device |
| `Jenkinsfile` | Changed `testDebug` → `connectedDebugAndroidTest` | `testDebug` runs only JVM unit tests; instrumented Espresso tests need `connectedDebugAndroidTest` |
| `Jenkinsfile` | Added JUnit XML result publishing and artifact archiving | Shows per-test pass/fail in Jenkins UI |

### Test Infrastructure (new files)

| File | Purpose |
|---|---|
| `rules/AnimationsDisabledRule.kt` | JUnit rule that disables all device animations before each test via `UiAutomation` shell — without this Espresso cannot reliably find transient views like Snackbar |
| `screens/MainScreen.kt` | Page Object for MainActivity — owns all element locators, actions, and assertions |
| `utils/WaitActions.kt` | `waitForView` helper that polls the view hierarchy every 100 ms without triggering a full Espresso idle drain |
| `utils/DeviceActions.kt` | `rotateToLandscape` / `rotateToPortrait` helpers reusable across test classes |
| `data/TestStrings.kt` | Central store for hardcoded UI strings (`HELLO_WORLD_TEXT`, `FAB_SNACKBAR_MESSAGE`) — change once, fixed everywhere |

### Tests (new files)

| File | Contents |
|---|---|
| `MainActivityTest.kt` | 9 Espresso instrumented tests across App Launch, Options Menu, FAB Interaction, and Screen Rotation |
| `MainActivityUnitTest.kt` | 9 Robolectric unit tests across Activity Lifecycle, Toolbar, Options Menu, and Layout |
| `features/main_screen.feature` | 9 BDD scenarios in Gherkin format documenting all E2E test cases |


