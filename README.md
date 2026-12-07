# Mobile UI Automation

UI tests for Android apps with **Appium**, **TestNG** and **Cucumber**. The project includes a TestNG smoke test and Cucumber BDD scenarios. The example target app is Android **Settings**, so it works on any emulator with no app to install.

## Tech stack

- Java 21, Maven
- Appium Java client 10 (UiAutomator2 driver)
- TestNG 7
- Cucumber 8 (Gherkin, Scenario Outline)

## Prerequisites

1. **JDK 21** and **Maven**
2. **Android SDK** with an emulator running (check with `adb devices`)
3. **Appium 2+** with the UiAutomator2 driver:
   ```
   npm install -g appium
   appium driver install uiautomator2
   appium
   ```

## Configuration

Settings are in [`src/test/resources/config.properties`](src/test/resources/config.properties):

| Key | Description | Default |
|---|---|---|
| `appium.url` | Appium server address | `http://127.0.0.1:4723` |
| `device.name` | Device name exactly as `adb devices` shows it | `emulator-5554` |
| `app.package` | App under test | `com.android.settings` |
| `app.activity` | Activity the app starts on | `.Settings` |

Any key can be overridden from the command line, for example:
```
mvn test -Ddevice.name=emulator-5556
```

## Running the tests

With Appium and the emulator running:

```
# everything (smoke test + Cucumber scenarios)
mvn test

# only the Cucumber scenarios
mvn test -Dtest=CucumberRunner

# one feature file
mvn test -Dtest=CucumberRunner "-Dcucumber.features=src/test/resources/features/settings.feature"

# one Examples row, by its line number in the feature file
mvn test -Dtest=CucumberRunner "-Dcucumber.features=src/test/resources/features/settings.feature:16"
```

**In VS Code:** open a `.feature` file, press `Ctrl+Shift+P`, choose **Tasks: Run Task**, then pick:
- **Cucumber: run current feature file**
- **Cucumber: run scenario at cursor**: put the cursor on an Examples row to run only that row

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
│   │   ├── DriverManager.java   # shares one driver per scenario (ThreadLocal)
│   │   └── BaseTest.java        # TestNG setup/teardown for plain tests
│   ├── runners/
│   │   └── CucumberRunner.java  # runs the .feature files through TestNG
│   ├── steps/
│   │   ├── Hooks.java           # starts/stops the session, screenshot on failure
│   │   └── SettingsSteps.java   # step definitions
│   └── tests/
│       └── SmokeTest.java       # TestNG smoke test
└── resources/
    ├── config.properties
    └── features/
        └── settings.feature     # Scenario Outline for Settings navigation
```

## Adding test cases

To check another Settings section, add a row to the `Examples` table in [`settings.feature`](src/test/resources/features/settings.feature). No Java changes are needed:

```gherkin
Examples:
  | section            | option               |
  | Network & internet | Airplane mode        |
  | Battery            | Battery Saver        |
  | Notifications      | Notification history |
  | Display & touch    | Dark theme           |
```

The steps scroll the list automatically, so sections below the visible area work too.

The text must match the screen exactly, and names differ between Android versions. For example, "Display" is called "Display & touch" on newer versions. To see the exact texts on the current screen:
```
adb shell uiautomator dump /sdcard/ui.xml
adb shell cat /sdcard/ui.xml
```
