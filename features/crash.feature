Feature: Crash app (debug)
  The "Crash app (debug)" menu opens a Crashes screen with two buttons:
  UNCAUGHT EXCEPTION (a Java crash) and NATIVE CRASH (a C crash).

  In My Demo App 2.2.0 the crash reporter (Backtrace) is not set up, so the buttons
  are not supposed to crash the app: UNCAUGHT EXCEPTION does nothing, and NATIVE CRASH
  shows a message instead. These tests check the app survives, using the same checks
  that catch a real crash: app state, same process ID, and no crash entries in the
  device log. (After a crash Android often restarts the app at once, so the app state
  alone is not enough; a new process ID gives the crash away.)

  Background:
    Given the app is launched
    And I open the Crashes screen

  Scenario Outline: The Crashes screen offers the <button> option
    Then I see the "<description>" description
    And I see the "<button>" button

    Examples:
      | button             | description                                   |
      | UNCAUGHT EXCEPTION | Cause an Uncaught Exception, coming from Java |
      | NATIVE CRASH       | Cause a native crash, coming from C           |

  Scenario: Uncaught exception button does not crash the app
    When I tap the "UNCAUGHT EXCEPTION" button
    Then the app keeps running in the foreground
    And no "Java" crash is reported in the device log
    And the "Crashes" screen is still displayed

  Scenario: Native crash button is blocked with a message
    When I tap the "NATIVE CRASH" button
    Then I see the toast "Backtrace client not initialized, cannot crash app"
    And the app keeps running in the foreground
    And no "native" crash is reported in the device log
    And the "Crashes" screen is still displayed

  # Self-checks for the crash detection: crash the app from outside with adb,
  # and make sure the checks above would have caught it.
  @selfcheck
  Scenario Outline: Crash detection catches a <kind> crash
    When the app is crashed with a <kind> crash from adb
    Then the app process has died
    And a "<kind>" crash is reported in the device log

    Examples:
      | kind   |
      | Java   |
      | native |
