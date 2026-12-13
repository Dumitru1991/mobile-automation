import time

from appium.webdriver.applicationstate import ApplicationState
from appium.webdriver.common.appiumby import AppiumBy
from behave import given, then, when
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

from core import adb
from core.crash_detection import CRASH_FINDERS, read_new_log_lines
from core.waits import wait_visible

APP_ID = "com.saucelabs.mydemoapp.android:id/"

MENU_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "View menu")
CRASH_MENU_ITEM = (AppiumBy.XPATH, '//*[@text="Crash app (debug)"]')
TOAST = (AppiumBy.XPATH, "//android.widget.Toast")

BUTTONS = {
    "UNCAUGHT EXCEPTION": (AppiumBy.ID, APP_ID + "cause_uncaught_exception_button"),
    "NATIVE CRASH": (AppiumBy.ID, APP_ID + "cause_native_crash_button"),
}

STAY_ALIVE_SECONDS = 3   # how long the app must keep running after a tap
CRASH_WAIT_SECONDS = 5   # how long to wait for a crash to show up


def by_text(text):
    return (AppiumBy.XPATH, f'//*[@text="{text}"]')


def package(context):
    return context.app_config.get("app.package")


def collect_logs(context):
    """Adds the new logcat lines to everything collected in this scenario."""
    context.log_lines.extend(read_new_log_lines(context.driver))
    return context.log_lines


def device(context):
    return context.app_config.get("device.name")


def app_pid(context):
    return adb.app_pid(device(context), package(context))


@given("I open the Crashes screen")
def i_open_the_crashes_screen(context):
    wait_visible(context.driver, MENU_BUTTON).click()
    wait_visible(context.driver, CRASH_MENU_ITEM).click()
    wait_visible(context.driver, by_text("Crashes"))


@then('I see the "{description}" description')
def i_see_the_description(context, description):
    wait_visible(context.driver, by_text(description))


@then('I see the "{button}" button')
def i_see_the_button(context, button):
    element = wait_visible(context.driver, BUTTONS[button])
    assert element.text == button, f"The button text is '{element.text}', expected '{button}'"
    assert element.is_enabled(), f"The '{button}' button is disabled"


@when('I tap the "{button}" button')
def i_tap_the_button(context, button):
    element = wait_visible(context.driver, BUTTONS[button])
    context.pid_before = app_pid(context)
    element.click()


@then('I see the toast "{message}"')
def i_see_the_toast(context, message):
    # A Toast is on screen only for a few seconds and is never "visible" to
    # Selenium, so wait for it to be present and check it quickly.
    toast = WebDriverWait(context.driver, 5, poll_frequency=0.2).until(
        EC.presence_of_element_located(TOAST))
    assert toast.text == message, f"The toast says '{toast.text}', expected '{message}'"


@then("the app keeps running in the foreground")
def the_app_keeps_running(context):
    # A crash can take a moment, so keep checking for a few seconds instead of once.
    deadline = time.monotonic() + STAY_ALIVE_SECONDS
    while time.monotonic() < deadline:
        state = context.driver.query_app_state(package(context))
        assert state == ApplicationState.RUNNING_IN_FOREGROUND, \
            f"The app stopped running in the foreground (app state {state}); it may have crashed"
        time.sleep(0.5)
    # Same process as before the tap = it did not crash and get restarted by Android
    pid_after = app_pid(context)
    assert pid_after == context.pid_before, \
        f"The app process changed from PID {context.pid_before} to {pid_after or 'none'}: it crashed"


@then('no "{kind}" crash is reported in the device log')
def no_crash_in_the_log(context, kind):
    crash_lines = CRASH_FINDERS[kind](collect_logs(context), package(context))
    assert not crash_lines, f"The device log reports a {kind} crash:\n" + "\n".join(crash_lines)


@then('the "{title}" screen is still displayed')
def the_screen_is_still_displayed(context, title):
    wait_visible(context.driver, by_text(title))


# --- Self-checks: crash the app from outside, to prove the checks above catch a crash ---

@when("the app is crashed with a {kind} crash from adb")
def the_app_is_crashed_from_adb(context, kind):
    context.pid_before = app_pid(context)
    assert context.pid_before, "The app is not running, so it cannot be crashed"
    if kind == "Java":
        # Android 11+: throws an exception on the app's main thread
        adb.shell(device(context), "am", "crash", package(context))
    elif kind == "native":
        # SIGSEGV is the signal a C crash gets. run-as works because the app is debuggable.
        adb.shell(device(context), "run-as", package(context), "kill", "-SEGV", context.pid_before)
    else:
        raise ValueError(f"Unknown crash kind: {kind}")


@then("the app process has died")
def the_app_process_has_died(context):
    # Proof of a crash: the process is gone, Android already restarted the app in a
    # new process, or Android shows its "keeps stopping" dialog (the crashed process
    # then waits for the dialog and keeps its PID).
    deadline = time.monotonic() + CRASH_WAIT_SECONDS
    while time.monotonic() < deadline:
        if app_pid(context) != context.pid_before:
            return
        if adb.crash_dialog_shown(device(context), package(context)):
            return
        time.sleep(0.5)
    raise AssertionError(f"The app process (PID {context.pid_before}) is still alive")


@then('a "{kind}" crash is reported in the device log')
def a_crash_is_in_the_log(context, kind):
    deadline = time.monotonic() + CRASH_WAIT_SECONDS
    while time.monotonic() < deadline:
        if CRASH_FINDERS[kind](collect_logs(context), package(context)):
            return
        time.sleep(0.5)
    raise AssertionError(f"No {kind} crash was found in the device log")
