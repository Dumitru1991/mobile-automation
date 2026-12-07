package tests;

import core.BaseTest;
import core.Config;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class SmokeTest extends BaseTest {

    @Test
    public void appStartsOnEmulator() {
        // 1. Sesiunea există -> Appium a reușit să se conecteze la emulator
        assertNotNull(driver.getSessionId(), "Sesiunea Appium nu a pornit");

        // 2. Aplicația din prim-plan e cea pe care am cerut-o
        assertEquals(driver.getCurrentPackage(), Config.get("app.package"),
                "Pe ecran e deschisă altă aplicație decât cea din config");
    }
}