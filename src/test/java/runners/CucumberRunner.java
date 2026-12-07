package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

// Clasa care leaga Cucumber de TestNG: fiecare scenariu (si fiecare rand din Examples) devine un test TestNG.
@CucumberOptions(
        features = "classpath:features",   // src/test/resources/features
        glue = "steps",                     // pachetul cu step definitions si Hooks
        plugin = {
                "pretty",                                   // afiseaza pasii in consola
                "html:target/cucumber-report.html"          // raport HTML
        }
)
public class CucumberRunner extends AbstractTestNGCucumberTests {
}
