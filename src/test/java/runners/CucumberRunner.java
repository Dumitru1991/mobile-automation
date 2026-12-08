package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

// Connects Cucumber to TestNG: every scenario (and every Examples row) becomes a TestNG test.
@CucumberOptions(
        features = "classpath:features",   // src/test/resources/features
        glue = "steps",                     // package with the step definitions and Hooks
        plugin = {
                "pretty",                                   // prints the steps in the console
                "html:target/cucumber-report.html"          // HTML report
        }
)
public class CucumberRunner extends AbstractTestNGCucumberTests {
}
