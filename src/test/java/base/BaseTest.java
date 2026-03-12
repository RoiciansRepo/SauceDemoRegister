package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.File;
import java.time.Duration;

/**
 * BaseTest — sets up/tears down WebDriver and ExtentReports for all test classes.
 *
 * System properties (pass via -D or Roiciansselenium.sh):
 *   -Dbrowser=chrome|firefox|edge   (default: chrome)
 *   -Dheadless=true|false            (default: false)
 */
public class BaseTest {

    protected WebDriver driver;

    // ExtentReports (shared across all tests in the suite)
    private static ExtentReports extent;
    protected static ExtentTest extentTest;

    // Report output path
    private static final String REPORT_PATH =
            System.getProperty("user.dir") + File.separator + "target" +
            File.separator + "extent-report.html";

    // ── ExtentReports: create once before the whole suite ────────────────────
    @BeforeSuite(alwaysRun = true)
    public void initReport() {
        ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("SauceDemo Register — Test Report");
        spark.config().setReportName("Registration Page Automation");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "sauce-demo.myshopify.com");
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("Author",      "RoiciansRepo");
    }

    // ── WebDriver: start fresh browser before every test method ─────────────
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser", "headless"})
    public void setUp(
            @Optional("chrome")  String browserParam,
            @Optional("false")   String headlessParam
    ) {
        // -D system properties override TestNG parameters
        String browser   = System.getProperty("browser",   browserParam);
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", headlessParam));

        switch (browser.toLowerCase()) {

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions ffOpts = new FirefoxOptions();
                if (headless) ffOpts.addArguments("--headless");
                driver = new FirefoxDriver(ffOpts);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOpts = new EdgeOptions();
                if (headless) edgeOpts.addArguments("--headless");
                driver = new EdgeDriver(edgeOpts);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOpts = new ChromeOptions();
                if (headless) {
                    chromeOpts.addArguments("--headless=new");
                    chromeOpts.addArguments("--window-size=1920,1080");
                }
                chromeOpts.addArguments("--disable-notifications");
                chromeOpts.addArguments("--no-sandbox");
                chromeOpts.addArguments("--disable-dev-shm-usage");
                driver = new ChromeDriver(chromeOpts);
                break;
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    // ── ExtentReports: log result after every test method ───────────────────
    @AfterMethod(alwaysRun = true)
    public void logResult(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            extentTest.fail(result.getThrowable());
        } else if (result.getStatus() == ITestResult.SKIP) {
            extentTest.skip(result.getThrowable());
        } else {
            extentTest.pass("Test passed.");
        }
    }

    // ── WebDriver: quit after every test method ──────────────────────────────
    @AfterMethod(alwaysRun = true, dependsOnMethods = "logResult")
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ── ExtentReports: flush (write file) after whole suite ─────────────────
    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        if (extent != null) {
            extent.flush();
            System.out.println("\n[REPORT] Extent report saved to: " + REPORT_PATH);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    protected ExtentReports getExtent() {
        return extent;
    }
}
