package steps;

import core.Config;
import core.DriverManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class AppLaunchSteps {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    // Locatori dupa resource-id (mai stabili decat dupa text)
    private static final By SCREEN_TITLE = AppiumBy.id("com.saucelabs.mydemoapp.android:id/productTV");
    private static final By PRODUCT_LIST = AppiumBy.id("com.saucelabs.mydemoapp.android:id/productRV");
    private static final By PRODUCT_TITLES = AppiumBy.id("com.saucelabs.mydemoapp.android:id/titleTV");

    private AndroidDriver driver() {
        return DriverManager.get();
    }

    private WebElement waitVisible(By locator) {
        return new WebDriverWait(driver(), TIMEOUT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    @Given("the app is launched")
    public void theAppIsLaunched() {
        assertEquals(driver().getCurrentPackage(), Config.get("app.package"),
                "Pe ecran e deschisa alta aplicatie decat cea din config");
    }

    @Then("the {string} screen is displayed")
    public void theScreenIsDisplayed(String title) {
        // Asteapta sa treaca splash screen-ul si sa apara titlul ecranului
        assertEquals(waitVisible(SCREEN_TITLE).getText(), title, "Titlul ecranului nu e cel asteptat");
    }

    @Then("the product catalog is shown")
    public void theProductCatalogIsShown() {
        waitVisible(PRODUCT_LIST);
        assertFalse(driver().findElements(PRODUCT_TITLES).isEmpty(), "Lista de produse e goala");
    }
}
