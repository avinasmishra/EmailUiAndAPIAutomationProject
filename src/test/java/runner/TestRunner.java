package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefinations", "hooks"},
        plugin = {
                "pretty",
                "html:target/Report/cucumber-report.html"
        }
)
public class TestRunner extends AbstractTestNGCucumberTests {
}