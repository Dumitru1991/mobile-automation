package steps;

import core.Config;
import core.DriverManager;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class SettingsSteps {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private AndroidDriver driver() {
        return DriverManager.get();
    }

    // Gaseste un element dupa text; daca nu e pe ecran, face scroll in lista pana il gaseste.
    private By byTextWithScroll(String text) {
        return AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().text(\"" + text + "\"))");
    }

    private WebElement waitFor(By locator) {
        return new WebDriverWait(driver(), TIMEOUT)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    @Given("the Settings app is open")
    public void theSettingsAppIsOpen() {
        assertEquals(driver().getCurrentPackage(), Config.get("app.package"),
                "Pe ecran e deschisa alta aplicatie decat cea din config");
    }

    // {string} = valoarea dintre ghilimele din .feature (aici, <section> din Examples)
    @When("I open the {string} section")
    public void iOpenTheSection(String section) {
        waitFor(byTextWithScroll(section)).click();
    }

    @Then("I should see the {string} option")
    public void iShouldSeeTheOption(String option) {
        WebElement element = waitFor(byTextWithScroll(option));
        assertTrue(element.isDisplayed(), "Optiunea '" + option + "' nu e vizibila");
    }
}
