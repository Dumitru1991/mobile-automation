package steps;

import core.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;

public class Hooks {

    @Before   // before EVERY scenario (so also before every Examples row)
    public void startSession() {
        DriverManager.start();
    }

    @After    // after every scenario, even if it failed
    public void endSession(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                // Screenshot attached to the HTML report, to see what was on screen when it failed
                byte[] png = DriverManager.get().getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "screenshot");
            }
        } finally {
            DriverManager.quit();
        }
    }
}
