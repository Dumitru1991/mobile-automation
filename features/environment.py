"""behave hooks: start an Appium session before every scenario and close it after."""

import re
from pathlib import Path

from behave.model_core import Status

from core import adb
from core.config import Config
from core.crash_detection import read_new_log_lines
from core.driver_factory import create_android_driver

SCREENSHOTS_DIR = Path("reports") / "screenshots"


def before_all(context):
    # context.config.userdata = the -D key=value pairs from the command line
    context.app_config = Config(context.config.userdata)


def before_scenario(context, scenario):
    # Runs before EVERY scenario (so also before every Examples row)
    context.driver = create_android_driver(context.app_config)
    # Device log (logcat) for crash checks: drop older lines, so a crash from an
    # earlier scenario can't be blamed on this one
    read_new_log_lines(context.driver)
    context.log_lines = []


def after_scenario(context, scenario):
    # Runs after every scenario, even if it failed
    driver = getattr(context, "driver", None)
    if driver is None:
        return
    try:
        # failed = an assert did not hold; error = an exception, e.g. an element never appeared
        if scenario.status in (Status.failed, Status.error):
            # Screenshot, to see what was on screen when it failed
            SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
            safe_name = re.sub(r"[^\w\-]+", "_", scenario.name).strip("_")
            driver.save_screenshot(str(SCREENSHOTS_DIR / f"{safe_name}.png"))
    finally:
        driver.quit()
        context.driver = None
        # A crash dialog left on screen ("... keeps stopping") would cover the app
        # in the next scenario, so close any system dialog
        adb.close_system_dialogs(context.app_config.get("device.name"))
