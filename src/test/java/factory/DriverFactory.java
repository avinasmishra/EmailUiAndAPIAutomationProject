package factory;

import org.openqa.selenium.chrome.*;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v144.network.Network;

import java.util.Optional;

public class DriverFactory {

    public static WebDriver driver;
    public static DevTools devTools;
    public static String traceId = "Not Found";

    public static WebDriver initDriver() {

        ChromeOptions options = new ChromeOptions();
        driver = new ChromeDriver(options);

        driver.manage().window().maximize();

        // DevTools Setup
        devTools = ((ChromeDriver) driver).getDevTools();
        devTools.createSession();
        devTools.send(Network.enable(Optional.empty(), Optional.empty(),Optional.empty(), Optional.empty(), Optional.empty()));

        devTools.addListener(Network.responseReceived(), response -> {
            response.getResponse().getHeaders().forEach((key, value) -> {
                if (key.equalsIgnoreCase("traceId")) {
                    traceId = value.toString();
                }
            });
        });

        return driver;
    }
}