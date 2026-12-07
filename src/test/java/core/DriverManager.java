package core;

import io.appium.java_client.android.AndroidDriver;

// Tine driver-ul pentru scenariul curent, ca Hooks si clasele de steps sa foloseasca aceeasi sesiune.
// ThreadLocal = fiecare thread are propriul driver (sigur si daca rulam scenarii in paralel).
public final class DriverManager {

    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() { }

    public static void start() {
        DRIVER.set(DriverFactory.createAndroidDriver());
    }

    public static AndroidDriver get() {
        AndroidDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("Driver-ul nu e pornit. Ruleaza scenariul prin Cucumber (Hooks porneste sesiunea).");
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
