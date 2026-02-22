package hooks;

import com.aventstack.extentreports.MediaEntityBuilder;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v144.network.Network;
import org.openqa.selenium.devtools.v144.network.model.Response;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import utils.ExtentManager;
import utils.ExtentTestManager;

import java.io.File;
import java.time.Duration;
import java.util.Optional;

public class Hooks {

    public static WebDriver driver;
    public static DevTools devTools;
    public static String traceId = "NOT_CAPTURED";
    private static ExtentReports extent = ExtentManager.getInstance();

    @Before
    public void setup(Scenario scenario) {

        // ===== EXTENT START =====
        ExtentTest test = extent.createTest(scenario.getName());
        ExtentTestManager.setTest(test);

        System.setProperty("webdriver.chrome.driver", System.getProperty("user.dir") +"\\src\\test\\java\\Driver\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // ===== DEVTOOLS SETUP =====
        devTools = ((ChromeDriver) driver).getDevTools();
        devTools.createSession();

        devTools.send(Network.enable(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));

        devTools.addListener(Network.responseReceived(), response -> {

            Response res = response.getResponse();

            res.getHeaders().forEach((key, value) -> {

                String headerName = key.toString();
                String lowerCaseHeader = headerName.toLowerCase();

                if (lowerCaseHeader.contains("traceid") ||
                        lowerCaseHeader.contains("trace-id")) {

                    traceId = value.toString();

                    System.out.println("=== TRACE HEADER FOUND ===");
                    System.out.println("Header Name  : " + headerName);
                    System.out.println("Header Value : " + traceId);
                    System.out.println("==========================");
                }
            });
        });
    }

    @After
    public void tearDown(Scenario scenario) {

        if (driver != null) {
            try {
                if (scenario.isFailed()) {

                    System.out.println("Scenario Failed.");
                    System.out.println("TraceID: " + traceId);

                    TakesScreenshot ts = (TakesScreenshot) driver;
                    File srcFile = ts.getScreenshotAs(OutputType.FILE);

                    String filePath = System.getProperty("user.dir")
                            + "\\target\\screenshots\\"
                            + scenario.getName().replaceAll(" ", "_")
                            + "_" + System.currentTimeMillis() + ".png";

                    File destFile = new File(filePath);
                    org.apache.commons.io.FileUtils.copyFile(srcFile, destFile);

                    scenario.attach(
                            ts.getScreenshotAs(OutputType.BYTES),
                            "image/png",
                            "Failure Screenshot"
                    );
                    System.out.println("Screenshot saved at: " + filePath);

                    //EXTENT FAIL LOG
                    ExtentTestManager.getTest().fail("Scenario Failed");
                    ExtentTestManager.getTest().info("TraceID: " + traceId);

                    String base64 = ts.getScreenshotAs(OutputType.BASE64);

                    ExtentTestManager.getTest().fail(
                            "Failure Screenshot",
                            MediaEntityBuilder
                                    .createScreenCaptureFromBase64String(base64)
                                    .build()
                    );

                    //Send EMAIL
                    utils.EmailUtil.sendEmail(traceId, filePath);
                    System.out.println("Email Sent Successfully!");

                } else {
                    //EXTENT PASS LOG
                    ExtentTestManager.getTest().pass("Scenario Passed");
                    ExtentTestManager.getTest().info("TraceID: " + traceId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            driver.quit();
        }
        //VERY IMPORTANT — Flush Report
        extent.flush();
    }

}