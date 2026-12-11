from appium import webdriver
from appium.options.android import UiAutomator2Options


def create_android_driver(config):
    """Opens an Appium session: Appium starts the app on the emulator."""
    # Capabilities = the session settings sent to the Appium server.
    # UiAutomator2Options already sets platformName=Android and automationName=UiAutomator2,
    # and adds the "appium:" prefix where needed.
    options = UiAutomator2Options()
    options.device_name = config.get("device.name")     # which device
    options.app_package = config.get("app.package")     # which app
    options.app_activity = config.get("app.activity")   # which screen it starts on
    options.new_command_timeout = 120                    # close the session if the test sends no commands for 2 minutes

    return webdriver.Remote(config.get("appium.url"), options=options)
