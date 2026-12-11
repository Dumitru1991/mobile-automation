from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

TIMEOUT = 15   # seconds


def wait_visible(driver, locator, timeout=TIMEOUT):
    """Waits until the element is on screen and returns it."""
    return WebDriverWait(driver, timeout).until(EC.visibility_of_element_located(locator))
