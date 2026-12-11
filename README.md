# Mobile UI Automation

UI tests for Android apps with **Python**, **Appium** and **behave** (BDD, Gherkin). Tests are written as `.feature` scenarios, and each step is backed by a Python function.

The app under test is **[Sauce Labs My Demo App (Android)](https://github.com/saucelabs/my-demo-app-android)**, version 2.2.0, a demo shop made for practising test automation.

## Tech stack

- Python 3.13
- Appium Python client 6 (UiAutomator2 driver)
- behave 1.3 (Gherkin, Scenario Outline)

## Prerequisites

1. **Python 3.13**
2. **Android SDK** with an emulator running (check with `adb devices`)
3. **Appium 2+** with the UiAutomator2 driver:
   ```
   npm install -g appium
   appium driver install uiautomator2
   appium
   ```
4. **My Demo App 2.2.0** installed on the emulator. Download the `.apk` from the [releases page](https://github.com/saucelabs/my-demo-app-android/releases), then:
   ```
   adb install <path-to-downloaded.apk>
   ```

## Setup

Create a virtual environment and install the dependencies (once):

```
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
```

## Configuration

Settings are in [`config.ini`](config.ini):

| Key | Description | Default |
|---|---|---|
| `appium.url` | Appium server address | `http://127.0.0.1:4723` |
| `device.name` | Device name exactly as `adb devices` shows it | `emulator-5554` |
| `app.package` | App under test | `com.saucelabs.mydemoapp.android` |
| `app.activity` | Activity the app starts on | `.view.activities.SplashActivity` |

Any key can be overridden from the command line with `-D`, for example:
```
behave -D device.name=emulator-5556
```

## Running the tests

With Appium and the emulator running, and the virtual environment activated:

```
# all tests
behave

# one feature file
behave features/login.feature

# one scenario or Examples row, by its line number in the feature file
behave features/login.feature:24

# everything except the crash-detection self-checks
behave --tags="not @selfcheck"
```

**In VS Code:** open a `.feature` file, press `Ctrl+Shift+P`, choose **Tasks: Run Task**, then pick:
- **behave: run current feature file**
- **behave: run scenario at cursor**: runs only the scenario (or Examples row) under the cursor
- **behave: run all tests**

The tasks use `.venv` directly, so they work without activating it.

## Reports

- JUnit XML results: `reports/junit/` (set in [`behave.ini`](behave.ini))
- Failed scenarios save a screenshot to `reports/screenshots/`

## Project structure

```
├── config.ini                  # Appium / device / app settings
├── behave.ini                  # behave options (JUnit reports)
├── requirements.txt            # Python dependencies
├── core/
│   ├── adb.py                  # adb helpers: app PID, crash dialog, close system dialogs
│   ├── config.py               # reads config.ini (+ -D overrides)
│   ├── crash_detection.py      # finds Java and native crashes in logcat
│   ├── driver_factory.py       # creates the Appium driver
│   └── waits.py                # wait_visible() helper
└── features/
    ├── environment.py          # hooks: session start/stop, logcat reset, screenshot on failure
    ├── app_launch.feature      # the app opens on the Products screen
    ├── login.feature           # login: valid user + rejected logins (Scenario Outline)
    ├── crash.feature           # Crash app (debug) menu: uncaught exception + native crash
    └── steps/
        ├── app_launch_steps.py # steps for app_launch.feature (+ shared "screen is displayed")
        ├── login_steps.py      # steps for login.feature
        └── crash_steps.py      # steps for crash.feature
```

## Crash tests

[`crash.feature`](features/crash.feature) covers the **Crash app (debug)** menu, which has two buttons: **UNCAUGHT EXCEPTION** (a Java crash) and **NATIVE CRASH** (a C crash).

In My Demo App 2.2.0 the crash reporter (Backtrace) is not set up, so neither button crashes the app: UNCAUGHT EXCEPTION does nothing, and NATIVE CRASH shows the toast *"Backtrace client not initialized, cannot crash app"*. The tests check that the app survives, using three checks that together catch a real crash:

| Check | Catches |
|---|---|
| App state stays "running in foreground" for 3 seconds | the app closing |
| Same process ID (PID) before and after the tap | a crash where Android restarts the app at once, which the app state alone misses |
| No crash entries in logcat | Java crash: `AndroidRuntime` + `Process: <package>`; native crash: `DEBUG` + `>>> <package> <<<` |

The scenarios tagged **`@selfcheck`** prove these checks work: they crash the app from outside with adb (`am crash` for a Java crash, `kill -SEGV` for a native one) and expect the checks to see it. The native one uses `run-as`, which only works because the app is debuggable.

The crash tests call `adb` directly, so `adb` must be on your `PATH` (it already is if Appium works).

After every scenario, the hooks close any system dialog (like "*app* keeps stopping"), so a crash dialog can't cover the app in the next scenario.

## Writing new tests

1. Add a `.feature` file in `features/`.
2. Reuse existing steps where you can. For new steps, run the feature: behave prints a ready-made Python snippet for every step that has no code yet.
3. Paste the snippet into a file in `features/steps/` and add the Appium code. The driver is `context.driver`, and settings are read with `context.app_config.get("key")`. Sessions are started and closed by `features/environment.py`.

Prefer locating elements by `resource-id` (for example `com.saucelabs.mydemoapp.android:id/productTV`). To see the IDs and texts on the current screen:
```
adb shell uiautomator dump /sdcard/ui.xml
adb shell cat /sdcard/ui.xml
```

> Step text in quotes like `"{title}"` does not match an empty string `""`. For steps that need to accept empty values, use a regular expression matcher, as `login_steps.py` does for the login step.
