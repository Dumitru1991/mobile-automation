package core;

import io.appium.java_client.android.AndroidDriver;

// Holds the driver for the current scenario, so Hooks and the step classes use the same session.
// ThreadLocal = each thread has its own driver (safe even if scenarios run in parallel).
public final class DriverManager {

    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() { }

    public static void start() {
        DRIVER.set(DriverFactory.createAndroidDriver());
    }

    public static AndroidDriver get() {
        AndroidDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("The driver is not started. Run the scenario through Cucumber (Hooks starts the session).");
        }
        return driver;
    }

    public static void quit() {
        AndroidDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
