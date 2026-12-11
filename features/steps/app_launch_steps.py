from appium.webdriver.common.appiumby import AppiumBy
from behave import given, then

from core.waits import wait_visible

APP_ID = "com.saucelabs.mydemoapp.android:id/"

# Locators by resource-id (more stable than by text)
SCREEN_TITLE = (AppiumBy.ID, APP_ID + "productTV")
PRODUCT_LIST = (AppiumBy.ID, APP_ID + "productRV")
PRODUCT_TITLES = (AppiumBy.ID, APP_ID + "titleTV")


@given("the app is launched")
def the_app_is_launched(context):
    expected = context.app_config.get("app.package")
    actual = context.driver.current_package
    assert actual == expected, f"A different app than the one in config is open on screen: {actual}"


@then('the "{title}" screen is displayed')
def the_screen_is_displayed(context, title):
    # Wait for the splash screen to pass and the screen title to appear
    actual = wait_visible(context.driver, SCREEN_TITLE).text
    assert actual == title, f"The screen title is '{actual}', expected '{title}'"


@then("the product catalog is shown")
def the_product_catalog_is_shown(context):
    wait_visible(context.driver, PRODUCT_LIST)
    assert context.driver.find_elements(*PRODUCT_TITLES), "The product list is empty"
