package steps;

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
import java.util.List;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class LoginSteps {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final String ID = "com.saucelabs.mydemoapp.android:id/";

    // Meniu
    private static final By MENU_BUTTON = AppiumBy.accessibilityId("View menu");
    private static final By LOGIN_MENU_ITEM = AppiumBy.accessibilityId("Login Menu Item");
    private static final By LOGOUT_MENU_ITEM = AppiumBy.androidUIAutomator("new UiSelector().text(\"Log Out\")");

    // Ecranul de login
    private static final By LOGIN_TITLE = AppiumBy.id(ID + "loginTV");
    private static final By USERNAME_FIELD = AppiumBy.id(ID + "nameET");
    private static final By PASSWORD_FIELD = AppiumBy.id(ID + "passwordET");
    private static final By LOGIN_BUTTON = AppiumBy.id(ID + "loginBtn");

    // Mesajele de eroare apar sub campul de username sau sub cel de parola
    private static final By USERNAME_ERROR = AppiumBy.id(ID + "nameErrorTV");
    private static final By PASSWORD_ERROR = AppiumBy.id(ID + "passwordErrorTV");

    private AndroidDriver driver() {
        return DriverManager.get();
    }

    private WebElement waitVisible(By locator) {
        return new WebDriverWait(driver(), TIMEOUT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private void type(By field, String text) {
        WebElement element = waitVisible(field);
        element.clear();
        if (!text.isEmpty()) {   // un camp gol in Examples = nu scriem nimic
            element.sendKeys(text);
        }
    }

    @Given("I open the login screen")
    public void iOpenTheLoginScreen() {
        waitVisible(MENU_BUTTON).click();
        waitVisible(LOGIN_MENU_ITEM).click();
        waitVisible(LOGIN_TITLE);
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        type(USERNAME_FIELD, username);
        type(PASSWORD_FIELD, password);
        if (driver().isKeyboardShown()) {
            driver().hideKeyboard();   // tastatura poate acoperi butonul de Login
        }
        waitVisible(LOGIN_BUTTON).click();
    }

    @Then("I am logged in")
    public void iAmLoggedIn() {
        // Dupa login, meniul afiseaza "Log Out" in loc de "Log In"
        waitVisible(MENU_BUTTON).click();
        waitVisible(LOGOUT_MENU_ITEM);
    }

    @Then("I stay on the login screen")
    public void iStayOnTheLoginScreen() {
        assertTrue(waitVisible(LOGIN_BUTTON).isDisplayed(), "Nu mai suntem pe ecranul de login");
    }

    @Then("I see the error {string}")
    public void iSeeTheError(String expected) {
        // Asteapta sa apara una dintre erori, apoi verifica textul
        new WebDriverWait(driver(), TIMEOUT).until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(USERNAME_ERROR),
                ExpectedConditions.visibilityOfElementLocated(PASSWORD_ERROR)));

        List<String> errors = driver().findElements(USERNAME_ERROR).stream().map(WebElement::getText).toList();
        List<String> passwordErrors = driver().findElements(PASSWORD_ERROR).stream().map(WebElement::getText).toList();
        List<String> all = new java.util.ArrayList<>(errors);
        all.addAll(passwordErrors);

        assertFalse(all.isEmpty(), "Nu a aparut niciun mesaj de eroare");
        assertTrue(all.contains(expected), "Eroarea asteptata: '" + expected + "', dar pe ecran: " + all);
    }
}
