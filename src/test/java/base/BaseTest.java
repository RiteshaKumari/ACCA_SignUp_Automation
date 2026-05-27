package base;
import Utils.ExtentManager;
import Utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.microsoft.playwright.*;
import org.testng.ITestResult;
import org.testng.annotations.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Paths;

public class BaseTest {
    protected Playwright playwright;
    protected Browser browser;
    protected Page page;
    protected ExtentReports extent;
    protected ExtentTest test;
    protected BrowserContext context;

@BeforeMethod
public void setup(Method method) throws IOException {
    extent = ExtentManager.getInstance();
    test = extent.createTest(method.getName());
    playwright = Playwright.create();
    browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(1000));
    // Create a new context
    context = browser.newContext();
    // Start tracing
    context.tracing().start(new Tracing.StartOptions()
            .setScreenshots(true)
            .setSnapshots(true));
    // ✅ Page must come from context, not browser
    page = context.newPage();
    page.setDefaultTimeout(20000); //20sec
}

@AfterMethod
    public void teardown(ITestResult result){
    //reports logic
    if(result.getStatus()== ITestResult.FAILURE){
        // Log failure with custom message format
        if (result.getThrowable() != null) {
            test.fail("Test failed: " + result.getThrowable().getMessage());
        }

        //capture and attach screenshot with error handling
        try {
            String screenshotPath = ScreenshotUtil.takeScreenshot(page, result.getName());
            System.out.println("ScreenshotPath" + screenshotPath);

           // String projectPath = System.getProperty("user.dir");
            String trimmedPath = screenshotPath.replaceFirst("test-output\\\\", "");
            String absoluteScreenshotPath = trimmedPath;
            System.out.println("absoluteScreenshotPath" + absoluteScreenshotPath);
            test.addScreenCaptureFromPath(absoluteScreenshotPath, "Screenshot");
        } catch (Exception e) {
            System.out.println("Failed to capture screenshot (browser may be closed): " + e.getMessage());
            test.log(com.aventstack.extentreports.Status.WARNING, "Screenshot not available: " + e.getMessage());
        }
        openReportOnFailure(result);
    } else if(result.getStatus()== ITestResult.SUCCESS){
        test.pass("test Passed");
    } else{
        test.skip("Test Skipped");
    }
    
    // Always flush the report to ensure it's updated
    try {
        extent.flush();
    } catch (Exception e) {
        System.out.println("Failed to flush extent report: " + e.getMessage());
    }

    //for browser cleanup
    try {
        if (context != null) {
            context.tracing().stop(new Tracing.StopOptions().setPath(Paths.get("trace-" + result.getName() + ".zip")));
            context.close();
        }
    } catch (Exception e) {
        System.out.println("Error closing context: " + e.getMessage());
    }
    try {
        if (browser != null) browser.close();
    } catch (Exception e) {
        System.out.println("Error closing browser: " + e.getMessage());
    }
    try {
        if (playwright != null) playwright.close();
    } catch (Exception e) {
        System.out.println("Error closing playwright: " + e.getMessage());
    }
}
    public void openReportOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            try {
                // Path to your ExtentReport file
                File reportFile = new File("test-output/ExtentReport.html");

                // Only open in browser if not headless and Desktop is supported
                String isHeadless = System.getProperty("headless", "false");
                if (reportFile.exists() && Desktop.isDesktopSupported() && !"true".equalsIgnoreCase(isHeadless)) {
                    Desktop.getDesktop().browse(reportFile.toURI());
                } else {
                    System.out.println("Report available at: " + reportFile.getAbsolutePath());
                    System.out.println("(Report not opened automatically: headless mode or Desktop not supported)");
                }
            } catch (IOException e) {
                System.out.println("Error opening report: " + e.getMessage());
            }
        }
    }
}

/* if want to run by cmd - mvn clean test -DsuiteXmlFile=testng.xml

📂 Maven Standard Directory Layout

src/main/java → for your application (production) code.
Example: business logic, utility classes, main entry points.

        src/test/java → for your test code.
        Example: JUnit/TestNG test classes, base test setups, mocks.

Maven automatically:

Compiles everything in src/main/java into your JAR.

Compiles everything in src/test/java separately, with test dependencies (like TestNG) available.

Runs tests from src/test/java when you execute mvn test
src
└── main
    └── java
        └── org.example.Main.java
└── test
    └── java
        └── base
            └── BaseTest.java
        └── Tests
            └── FirstTest.java
so need to do like above as earlier
*/