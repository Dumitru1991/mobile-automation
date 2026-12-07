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
        // Capabilitățile = setările sesiunii, trimise serverului Appium.
        // UiAutomator2Options setează deja platformName=Android și automationName=UiAutomator2,
        // și adaugă automat prefixul "appium:" unde e nevoie.
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(Config.get("device.name"))     // pe ce device
                .setAppPackage(Config.get("app.package"))     // ce aplicație
                .setAppActivity(Config.get("app.activity"))   // cu ce ecran pornește
                .setNewCommandTimeout(Duration.ofSeconds(120)); // închide sesiunea dacă testul nu mai trimite comenzi 2 minute

        try {
            URL appiumServer = URI.create(Config.get("appium.url")).toURL();
            // Aici se deschide sesiunea: Appium pornește aplicația pe emulator
            return new AndroidDriver(appiumServer, options);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Adresa Appium e invalidă: " + Config.get("appium.url"), e);
        }
    }
}