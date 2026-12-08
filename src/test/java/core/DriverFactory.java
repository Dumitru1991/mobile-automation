package core;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

public final class DriverFactory {

    private DriverFactory() { }

    public static AndroidDriver createAndroidDriver() {
        // Capabilities = the session settings sent to the Appium server.
        // UiAutomator2Options already sets platformName=Android and automationName=UiAutomator2,
        // and adds the "appium:" prefix where needed.
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(Config.get("device.name"))     // which device
                .setAppPackage(Config.get("app.package"))     // which app
                .setAppActivity(Config.get("app.activity"))   // which screen it starts on
                .setNewCommandTimeout(Duration.ofSeconds(120)); // close the session if the test sends no commands for 2 minutes

        try {
            URL appiumServer = URI.create(Config.get("appium.url")).toURL();
            // This opens the session: Appium starts the app on the emulator
            return new AndroidDriver(appiumServer, options);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid Appium address: " + Config.get("appium.url"), e);
        }
    }
}
