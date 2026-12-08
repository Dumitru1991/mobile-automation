# Mobile UI Automation

UI tests for Android apps with **Appium**, **TestNG** and **Cucumber**. Tests are written as Cucumber BDD scenarios and run through TestNG.

The app under test is **[Sauce Labs My Demo App (Android)](https://github.com/saucelabs/my-demo-app-android)**, version 2.2.0, a demo shop made for practising test automation.

## Tech stack

- Java 21, Maven
- Appium Java client 10 (UiAutomator2 driver)
- TestNG 7
- Cucumber 8 (Gherkin)

## Prerequisites

1. **JDK 21** and **Maven**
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

## Configuration

Settings are in [`src/test/resources/config.properties`](src/test/resources/config.properties):

| Key | Description | Default |
|---|---|---|
| `appium.url` | Appium server address | `http://127.0.0.1:4723` |
| `device.name` | Device name exactly as `adb devices` shows it | `emulator-5554` |
| `app.package` | App under test | `com.saucelabs.mydemoapp.android` |
| `app.activity` | Activity the app starts on | `.view.activities.SplashActivity` |

Any key can be overridden from the command line, for example:
```
mvn test -Ddevice.name=emulator-5556
```

## Running the tests

With Appium and the emulator running:

```
# all tests
mvn test

# one feature file
mvn test -Dtest=CucumberRunner "-Dcucumber.features=src/test/resources/features/app_launch.feature"

# one scenario, by its line number in the feature file
mvn test -Dtest=CucumberRunner "-Dcucumber.features=src/test/resources/features/app_launch.feature:4"
```

**In VS Code:** open a `.feature` file, press `Ctrl+Shift+P`, choose **Tasks: Run Task**, then pick:
- **Cucumber: run current feature file**
- **Cucumber: run scenario at cursor**: runs only the scenario (or Examples row) under the cursor

## Reports

- Cucumber HTML report: `target/cucumber-report.html`. Failed scenarios include a screenshot.
- TestNG / Surefire reports: `target/surefire-reports/`

## Project structure

```
src/test/
├── java/
│   ├── core/
│   │   ├── Config.java          # reads config.properties (+ -D overrides)
│   │   ├── DriverFactory.java   # creates the Appium AndroidDriver
│   │   └── DriverManager.java   # shares one driver per scenario (ThreadLocal)
│   ├── runners/
│   │   └── CucumberRunner.java  # runs the .feature files through TestNG
│   └── steps/
│       ├── Hooks.java           # starts/stops the session, screenshot on failure
│       ├── AppLaunchSteps.java  # steps for app_launch.feature (+ shared "screen is displayed")
│       └── LoginSteps.java      # steps for login.feature
└── resources/
    ├── config.properties
    └── features/
        ├── app_launch.feature   # the app opens on the Products screen
        └── login.feature        # login: valid user + rejected logins (Scenario Outline)
```

## Writing new tests

1. Add a `.feature` file in `src/test/resources/features/`.
2. Reuse existing steps where you can. For new steps, run the feature: Cucumber prints a ready-made Java snippet for every step that has no code yet.
3. Paste the snippet into a class in `src/test/java/steps/` and add the Appium code. Get the driver with `DriverManager.get()`. Sessions are started and closed by `Hooks`.

Prefer locating elements by `resource-id` (for example `com.saucelabs.mydemoapp.android:id/productTV`). To see the IDs and texts on the current screen:
```
adb shell uiautomator dump /sdcard/ui.xml
adb shell cat /sdcard/ui.xml
```
