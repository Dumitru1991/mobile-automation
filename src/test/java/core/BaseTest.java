package core;

import io.appium.java_client.android.AndroidDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

// abstract = clasa nu se rulează singură, doar e moștenită de clasele de test
public abstract class BaseTest {

    // protected = vizibil în clasele care moștenesc BaseTest (testele)
    protected AndroidDriver driver;

    @BeforeMethod   // TestNG rulează metoda înaintea FIECĂRUI @Test
    public void setUp() {
        driver = DriverFactory.createAndroidDriver();
    }

    @AfterMethod(alwaysRun = true)   // după fiecare test, chiar dacă testul a picat
    public void tearDown() {
        if (driver != null) {
            driver.quit();   // închide sesiunea Appium; altfel următorul test poate eșua
        }
    }
}