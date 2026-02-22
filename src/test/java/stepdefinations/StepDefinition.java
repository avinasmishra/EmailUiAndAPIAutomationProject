package stepdefinations;

import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import utils.ConfigReader;
import hooks.Hooks;

public class StepDefinition {

    public StepDefinition() {
    }

    @Given("User launches application")
    public void user_launches_application() {

        String url = ConfigReader.getProperty("baseUrl");
        Hooks.driver.get(url);

        System.out.println("Application Launched: " + url);
    }

    @When("User performs invalid step")
    public void user_performs_invalid_step() {

        System.out.println("Performing invalid step to trigger failure...");

        // Intentional failure
        Hooks.driver.findElement(By.id("invalidElement")).click();
    }

    @Then("Validate something")
    public void validate_something() {

        System.out.println("Validation step executed");

        // Optional assertion
        if (!Hooks.driver.getTitle().contains("ExpectedTitle")) {
            throw new RuntimeException("Validation Failed");
        }
    }
}