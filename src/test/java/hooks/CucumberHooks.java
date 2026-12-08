package hooks;

import api.helpers.SessionManager;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import commons.BaseTest;
import commons.DriverManager;
import commons.GlobalConstants;
import commons.PageGeneratorManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Reporter;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CucumberHooks {
    static {
        // Luôn khởi tạo ExtentService an toàn trên 1 luồng duy nhất ngay khi nạp Hooks
        com.aventstack.extentreports.service.ExtentService.getInstance();
    }

    // Lưu tên trình duyệt và môi trường riêng cho từng luồng để các file Steps / Listener đọc
    public static final ThreadLocal<String> CURRENT_BROWSER = new ThreadLocal<>();
    public static final ThreadLocal<String> CURRENT_ENV = new ThreadLocal<>();

    @Before(order = 1)
    public void setUp(Scenario scenario) {
        String browserName = null;

        // Bọc try-catch chống NullPointerException khi chạy trực tiếp từ Feature file
        try {
            if (Reporter.getCurrentTestResult() != null
                    && Reporter.getCurrentTestResult().getTestContext() != null
                    && Reporter.getCurrentTestResult().getTestContext().getCurrentXmlTest() != null) {
                browserName = Reporter.getCurrentTestResult()
                        .getTestContext()
                        .getCurrentXmlTest()
                        .getParameter("browser");
            }
        } catch (Exception e) {
            browserName = null;
        }

        // Nếu chạy trực tiếp từ file .feature (không qua testng.xml), mặc định mở Firefox
        if (browserName == null || browserName.isEmpty()) {
            browserName = System.getProperty("browser", "chrome");
        }

        final String finalBrowser = browserName.toUpperCase();
        final String finalEnv = commons.ConfigManager.getEnv();

        CURRENT_BROWSER.set(finalBrowser);
        CURRENT_ENV.set(finalEnv);

        if (DriverManager.getDriver() == null) {
            System.out.println("[" + finalEnv + " - " + finalBrowser + " - THREAD " + Thread.currentThread().getId() + "] Initializing browser...");

            WebDriver driver = new BaseTest().createDriver(browserName);
            DriverManager.setDriver(driver);

            // 🌟 Gắn tên môi trường & trình duyệt vào Extent Report
            ExtentTest currentScenarioNode = ExtentCucumberAdapter.getCurrentScenario();
            if (currentScenarioNode != null) {
                // 1. Gắn Category (Tag) theo trình duyệt và môi trường để lọc nhanh trên giao diện Extent
                currentScenarioNode.assignCategory(finalBrowser, finalEnv);

                // 2. Đổi tên Scenario hiển thị kèm Môi trường + Trình duyệt: VD "[DEV - EDGE] TC_11_Verify_Search_Functionality_By_Price_Range"
                String originalName = currentScenarioNode.getModel().getName();
                String prefix = "[" + finalEnv + " - " + finalBrowser + "] ";
                if (!originalName.startsWith(prefix)) {
                    currentScenarioNode.getModel().setName(prefix + originalName);
                }

                // 3. In sẵn thông tin Environment & Browser ngay đầu khung log của Scenario
                currentScenarioNode.info("<b>Environment:</b> " + finalEnv + " | <b>Browser:</b> " + finalBrowser);
            }
        }
    }

    @Before(value = "@use_session", order = 2)
    public void handleAutoLoginSession() {
        SessionManager.injectLoginSession(
                DriverManager.getDriver(),
                GlobalConstants.TECHPANDA_DEFAULT_USER,
                GlobalConstants.TECHPANDA_DEFAULT_PASSWORD
        );
    }

    // 🌟 1. HOOK CHỤP ẢNH (order = 2 chạy TRƯỚC khi dọn giỏ và tắt driver)
    @After(order = 2)
    public void captureScreenshotOnFailure(Scenario scenario) {
        if (scenario.isFailed()) {
            WebDriver driver = DriverManager.getDriver();

            if (driver != null) {
                try {
                    byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

                    String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                    String cleanScenarioName = scenario.getName().replaceAll("[^a-zA-Z0-9]", "_");
                    String screenshotName = "FAILED_" + cleanScenarioName + "_" + timestamp;

                    scenario.attach(screenshot, "image/png", "📸 " + screenshotName);

                    File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                    String filePath = "target/screenshots/" + screenshotName + ".png";
                    FileUtils.copyFile(srcFile, new File(filePath));

                    System.out.println("📸 [HOOK] Successfully captured a screenshot of the faulty scenario: " + scenario.getName());
                    System.out.println("📂 [HOOK] Successfully saved the physical screenshot file at: " + filePath);

                } catch (Exception e) {
                    System.err.println("❌ Error occurred while capturing screenshot: " + e.getMessage());
                }
            }
        }
    }

    @After(value = "@cart_coupon", order = 1)
    public void cleanUpCartAfterTest() {
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            try {
                PageGeneratorManager.getCartPageTechPanda(driver).cleanUpCart();
                System.out.println("🧹 [HOOK] Successfully cleaned up the shopping cart after the @cart_coupon scenario");
            } catch (Exception e) {
                System.err.println("⚠️ Error occurred while cleaning up the shopping cart: " + e.getMessage());
            }
        }
    }

    // 🌟 2. HOOK DỌN DẸP DRIVER (order = 0 chạy CUỐI CÙNG)
    @After(order = 0)
    public void tearDownDriver() {
        CURRENT_BROWSER.remove();
        CURRENT_ENV.remove();
        DriverManager.quitDriver();
    }
}