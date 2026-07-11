package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Keys;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class BaseTest {

    protected WebDriver      driver;
    protected WebDriverWait  wait;


    protected static final String BASE_URL      = "https://phptravels.com";
    protected static final String DEMO_URL      = "https://phptravels.com/demo/";
    protected static final String FRONTEND_URL  = "https://phptravels.net";
    protected static final int    WAIT_TIMEOUT  = 15;


    @BeforeClass
    public void setUp() {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  SETUP: " + this.getClass().getSimpleName());
        System.out.println("══════════════════════════════════════════════════");

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-infobars");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-gpu");

        driver = new ChromeDriver(options);
        wait   = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));


        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }


    @AfterClass(alwaysRun = true)
    public void tearDown() {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  TEARDOWN: " + this.getClass().getSimpleName());
        System.out.println("══════════════════════════════════════════════════\n");

        if (driver != null) driver.quit();
    }


    protected void pause(int millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }


    protected void logPass(String tcId) {
        System.out.println("  ✅ PASS: " + tcId);
    }

    protected void logFail(String tcId, String reason) {
        System.out.println("  ❌ FAIL: " + tcId + " — " + reason);
    }

    protected void dismissDemoWarning() {
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("acknowledgeDemoWarning")));
            try {
                btn.click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            }
            System.out.println("    INFO: Dismissed Important Notice pop-up.");
            pause(800);
        } catch (Exception ignored) {}
    }

    protected void selectAutocomplete(WebElement field, String value) {
        try {
            try {
                field.click();
                field.clear();
            } catch (Exception ignored) {}

            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];" +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                field, value
            );
            pause(1500);

            WebElement item = null;
            for (int attempt = 0; attempt < 10; attempt++) {
                java.util.List<WebElement> items = driver.findElements(By.cssSelector(
                    "div[class*='absolute'] div.cursor-pointer, " +
                    "div[class*='dropdown'] div.cursor-pointer, " +
                    ".tt-suggestion, .dropdown-item, .autocomplete-results li, " +
                    "[class*='suggestion'], [class*='autocomplete'] li"
                ));
                for (WebElement el : items) {
                    if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
                        item = el;
                        break;
                    }
                }
                if (item != null) break;
                pause(500);
            }

            if (item != null) {
                try {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", item);
                    System.out.println("    INFO: Autocomplete item selected via JS click for: " + value);
                } catch (Exception clickEx) {
                    item.click();
                }
                pause(800);
            } else {
                throw new Exception("No visible autocomplete suggestion found in DOM");
            }
        } catch (Exception e) {
            System.out.println("    INFO: Autocomplete fallback to ENTER key for: " + value + " — " + e.getMessage());
            field.sendKeys(Keys.ENTER);
            pause(800);
        }
    }

    protected void setDate(WebElement field, int offsetDays) {
        LocalDate date = LocalDate.now().plusDays(offsetDays);
        String isoDate = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "if (arguments[0]._flatpickr) {" +
                "  arguments[0]._flatpickr.setDate(arguments[1], true);" +
                "} else {" +
                "  arguments[0].value = arguments[1];" +
                "  arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "  arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
                "}",
                field, isoDate
            );
            System.out.println("    INFO: Date set successfully to offset +" + offsetDays + " (" + isoDate + ")");
            pause(500);
        } catch (Exception e) {
            System.out.println("    INFO: Error setting date: " + e.getMessage());
        }
    }
}
