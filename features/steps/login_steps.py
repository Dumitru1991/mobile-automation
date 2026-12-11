from appium.webdriver.common.appiumby import AppiumBy
from behave import given, then, use_step_matcher, when
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

from core.waits import TIMEOUT, wait_visible

APP_ID = "com.saucelabs.mydemoapp.android:id/"

# Menu
MENU_BUTTON = (AppiumBy.ACCESSIBILITY_ID, "View menu")
LOGIN_MENU_ITEM = (AppiumBy.ACCESSIBILITY_ID, "Login Menu Item")
LOGOUT_MENU_ITEM = (AppiumBy.ANDROID_UIAUTOMATOR, 'new UiSelector().text("Log Out")')

# Login screen
LOGIN_TITLE = (AppiumBy.ID, APP_ID + "loginTV")
USERNAME_FIELD = (AppiumBy.ID, APP_ID + "nameET")
PASSWORD_FIELD = (AppiumBy.ID, APP_ID + "passwordET")
LOGIN_BUTTON = (AppiumBy.ID, APP_ID + "loginBtn")

# Error messages appear under the username field or under the password field
USERNAME_ERROR = (AppiumBy.ID, APP_ID + "nameErrorTV")
PASSWORD_ERROR = (AppiumBy.ID, APP_ID + "passwordErrorTV")


def type_into(driver, field, text):
    element = wait_visible(driver, field)
    element.clear()
    if text:   # an empty cell in Examples = type nothing
        element.send_keys(text)


@given("I open the login screen")
def i_open_the_login_screen(context):
    wait_visible(context.driver, MENU_BUTTON).click()
    wait_visible(context.driver, LOGIN_MENU_ITEM).click()
    wait_visible(context.driver, LOGIN_TITLE)


# The default matcher ("parse") does not match empty quotes (""), which the
# empty-username / empty-password rows need, so this step uses a regular expression.
use_step_matcher("re")


@when(r'I log in with username "(?P<username>[^"]*)" and password "(?P<password>[^"]*)"')
def i_log_in_with(context, username, password):
    type_into(context.driver, USERNAME_FIELD, username)
    type_into(context.driver, PASSWORD_FIELD, password)
    if context.driver.is_keyboard_shown():
        context.driver.hide_keyboard()   # the keyboard can cover the Login button
    wait_visible(context.driver, LOGIN_BUTTON).click()


use_step_matcher("parse")


@then("I am logged in")
def i_am_logged_in(context):
    # After login, the menu shows "Log Out" instead of "Log In"
    wait_visible(context.driver, MENU_BUTTON).click()
    wait_visible(context.driver, LOGOUT_MENU_ITEM)


@then("I stay on the login screen")
def i_stay_on_the_login_screen(context):
    assert wait_visible(context.driver, LOGIN_BUTTON).is_displayed(), "We are no longer on the login screen"


@then('I see the error "{expected}"')
def i_see_the_error(context, expected):
    driver = context.driver
    # Wait for one of the errors to appear, then check the text
    WebDriverWait(driver, TIMEOUT).until(EC.any_of(
        EC.visibility_of_element_located(USERNAME_ERROR),
        EC.visibility_of_element_located(PASSWORD_ERROR),
    ))

    errors = [e.text for e in driver.find_elements(*USERNAME_ERROR) + driver.find_elements(*PASSWORD_ERROR)]
    assert errors, "No error message appeared"
    assert expected in errors, f"Expected error: '{expected}', but on screen: {errors}"
