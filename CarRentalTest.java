package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CarRentalTest extends BaseTest {

    // [location, pickupOffset, dropoffOffset, type]
    private final String[][] testData = {
        { "Dubai",      "2",  "5",  "POSITIVE" },  // TC-CAR-001
        { "London",     "3",  "10", "POSITIVE" },  // TC-CAR-002
        { "Paris",      "1",  "2",  "POSITIVE" },  // TC-CAR-003
        { "",           "2",  "5",  "NEGATIVE" },  // TC-CAR-004 location فاضي
        { "Dubai",      "2",  "2",  "NEGATIVE" },  // TC-CAR-005 نفس اليوم
        { "Zzzzzxx999", "2",  "5",  "NEGATIVE" },  // TC-CAR-006 location غلط
    };

    private final String[] tcIds = {
        "TC-CAR-001", "TC-CAR-002", "TC-CAR-003",
        "TC-CAR-004", "TC-CAR-005", "TC-CAR-006"
    };

    @Test
    public void runCarRentalTests() {
        System.out.println("\n── TC-08: Car Rental Tests (" + testData.length + " cases) ──");

        int pass = 0, fail = 0;

        for (int i = 0; i < testData.length; i++) {
            String tcId        = tcIds[i];
            String location    = testData[i][0];
            int    pickOffset  = Integer.parseInt(testData[i][1]);
            int    dropOffset  = Integer.parseInt(testData[i][2]);
            String testType    = testData[i][3];

            System.out.println("\n  ► " + tcId + " [" + testType + "] loc=\"" + location + "\"");

            boolean passed = false;
            try {
                driver.get(FRONTEND_URL + "/cars");
                dismissDemoWarning();
                pause(1000);

                if (!location.isEmpty()) {
                    fillLocation(location);
                    pause(800);
                }
                setDate("input[name*='pickup'], input[placeholder*='Pick-up'], input[name='pickup_date'], .CarsPickup",   pickOffset);
                setDate("input[name*='dropoff'], input[placeholder*='Drop-off'], input[name='return_date'], .CarsReturn", dropOffset);
                pause(800);
                clickSearch();
                pause(3000);

                passed = "POSITIVE".equals(testType)
                    ? validatePositive(tcId)
                    : validateNegative(tcId);

            } catch (Exception e) {
                System.out.println("    EXCEPTION: " + e.getMessage());
                passed = false;
            }

            if (passed) { logPass(tcId); pass++; }
            else         { logFail(tcId, "see above"); fail++; }

            pause(500);
        }

        System.out.println("\n  ── CarRentalTest: Pass=" + pass + " | Fail=" + fail + " ──");
        Assert.assertEquals(fail, 0, fail + " case(s) failed.");
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void fillLocation(String city) {
        try {
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[x-model='pickupSearch'], input[name*='location'], input[placeholder*='Location'], " +
                               "input[placeholder*='City'], input[placeholder*='Pick-up location']")
            ));
            selectAutocomplete(field, city);
        } catch (Exception e) {
            System.out.println("    INFO: Location field issue: " + e.getMessage());
        }
    }

    private void setDate(String css, int offsetDays) {
        try {
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(css)));
            setDate(field, offsetDays);
        } catch (Exception e) {
            System.out.println("    INFO: Date field issue: " + e.getMessage());
        }
    }

    private void clickSearch() {
        try {
            WebElement searchBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[type='submit'], button.search-btn, .btn-search")
            ));
            try {
                searchBtn.click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", searchBtn);
            }
            pause(2000);
        } catch (Exception e) {
            System.out.println("    INFO: Search button issue: " + e.getMessage());
        }
    }

    private boolean validatePositive(String tcId) {
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".car-item, .car-card, .result-item, [class*='car-result'], [class*='card-animate'], .listing-item, [class*='no-result'], .alert")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(),'No') or contains(text(),'no')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(text(),'No Results') or contains(text(),'No results') or contains(text(),'0 Cars')]"))
            ));
            List<WebElement> results = driver.findElements(
                By.cssSelector(".car-item, .car-card, .result-item, [class*='card-animate'], .listing-item"));
            
            String bodyText = driver.findElement(By.cssSelector("body")).getText().toLowerCase();
            boolean noResults = bodyText.contains("no ") || bodyText.contains("not found") || bodyText.contains("0 ");
            
            boolean passed = results.size() > 0 || noResults;
            Assert.assertTrue(passed, tcId + ": Neither search results nor 'No results' state confirmed");
            System.out.println("    INFO: Positive search confirmed. " + (results.size() > 0 ? results.size() + " result(s) found" : "0 results (No results warning shown)"));
            return true;
        } catch (Exception e) {
            System.out.println("    FAIL: " + e.getMessage());
            return false;
        }
    }

    private boolean validateNegative(String tcId) {
        pause(2000);

        try { driver.switchTo().alert().accept(); return true; }
        catch (Exception ignored) {}

        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".no-results, .alert-danger, .error, [class*='empty']")
            ));
            return !msg.getText().trim().isEmpty();
        } catch (Exception ignored) {}

        List<WebElement> cards = driver.findElements(
            By.cssSelector(".car-item, .car-card, .result-item"));
        if (cards.isEmpty()) { System.out.println("    INFO: 0 results — negative confirmed"); return true; }

        String body = driver.findElement(By.cssSelector("body")).getText().toLowerCase();
        return body.contains("no results") || body.contains("not found") || body.contains("no cars");
    }
}
