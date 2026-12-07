package steps;

import core.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;

public class Hooks {

    @Before   // inaintea FIECARUI scenariu (deci si a fiecarui rand din Examples)
    public void startSession() {
        DriverManager.start();
    }

    @After    // dupa fiecare scenariu, chiar daca a picat
    public void endSession(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                // Screenshot atasat in raportul HTML, ca sa vezi ce era pe ecran cand a picat
                byte[] png = DriverManager.get().getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "screenshot");
            }
        } finally {
            DriverManager.quit();
        }
    }
}
