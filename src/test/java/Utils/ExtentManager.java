package Utils;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.File;
import java.io.IOException;

public class ExtentManager {

    private static volatile ExtentReports extent;
    private static final Object lock = new Object();

    public static ExtentReports getInstance() throws IOException {
        if (extent == null) {
            synchronized (lock) {
                if (extent == null) {
                    ExtentSparkReporter reporter = new ExtentSparkReporter("test-output/ExtentReport.html");
                    
                    // Load external XML config if file exists
                    File configFile = new File("test-output/extent-config.xml");
                    if (configFile.exists()) {
                        reporter.loadXMLConfig(configFile);
                    }
                    
                    extent = new ExtentReports();
                    extent.attachReporter(reporter);
                }
            }
        }
        return extent;
    }

    public static void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }
}
