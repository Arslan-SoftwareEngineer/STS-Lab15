package lab;

import java.io.File;
import java.nio.file.*;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;

public abstract class BaseTest {
    protected static final String URL = "https://www.saucedemo.com";
    protected static final String USER = System.getProperty("app.user", "standard_user");
    protected static final String PASSWORD = System.getProperty("app.password", "secret_sauce"); // public demo password
    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void start() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        // stops Chrome's password popup from covering the page
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(8));
        driver.get(URL);
    }

    // saves a screenshot when a test fails, before the browser closes
    @RegisterExtension
    final AfterTestExecutionCallback onFailure = context -> {
        if (context.getExecutionException().isPresent() && driver != null) {
            File shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Files.createDirectories(Path.of("screenshots", USER));
            String name = context.getRequiredTestMethod().getName();
            Files.copy(shot.toPath(), dir.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
        }
    };

    @AfterEach
    void stop() {
        if (driver != null) driver.quit();
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void type(By by, String text) {
        visible(by).sendKeys(text);
    }

    protected void login(String user, String password) {
        type(By.id("user-name"), user);
        type(By.id("password"), password);
        click(By.id("login-button"));
    }
}
