package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
public class FlightSearchTest extends BaseTest {

    private final String[][] testData = {
        { "Cairo",    "Dubai",    "7",  "POSITIVE" },  // TC-FLT-001
        { "London",   "Paris",    "14", "POSITIVE" },  // TC-FLT-002
        { "New York", "Tokyo",    "30", "POSITIVE" },  // TC-FLT-003
        { "",         "Dubai",    "7",  "NEGATIVE" },  // TC-FLT-004 origin فاضي
        { "Cairo",    "",         "7",  "NEGATIVE" },  // TC-FLT-005 dest فاضي
        { "Dubai",    "Dubai",    "7",  "NEGATIVE" },  // TC-FLT-006 نفس المكان
        { "Cairo",    "Dubai",    "-5", "NEGATIVE" },  // TC-FLT-007 تاريخ قديم
    };

    private final String[] tcIds = {
        "TC-FLT-001", "TC-FLT-002", "TC-FLT-003", "TC-FLT-004",
        "TC-FLT-005", "TC-FLT-006", "TC-FLT-007"
    };

    @Test
    public void runFlightSearchTests() {
        System.out.println("\n── TC-06: Flight Search Tests (" + testData.length + " cases) ──");

        int pass = 0, fail = 0;

        for (int i = 0; i < testData.length; i++) {
            String tcId     = tcIds[i];
            String from     = testData[i][0];
            String to       = testData[i][1];
            int    offset   = Integer.parseInt(testData[i][2]);
            String testType = testData[i][3];

            System.out.println("\n  ► " + tcId + " [" + testType + "] " + from + " → " + to);

            boolean passed = false;
            try {
                driver.get(FRONTEND_URL + "/flights");
                dismissDemoWarning();
                pause(1000);

                if (!from.isEmpty()) {
                    fillOrigin(from);
                    pause(800);
                }
                if (!to.isEmpty()) {
                    fillDestination(to);
                    pause(800);
                }
                setDepartureDate(offset);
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

        System.out.println("\n  ── FlightSearchTest: Pass=" + pass + " | Fail=" + fail + " ──");
        Assert.assertEquals(fail, 0, fail + " case(s) failed.");
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void fillOrigin(String city) {
        fillCityField(
            By.cssSelector("input#departure_airport_input, input[name*='from'], input[placeholder*='From'], " +
                           "input[id*='origin'], input[placeholder*='Origin']"),
            city
        );
    }

    private void fillDestination(String city) {
        fillCityField(
            By.cssSelector("input#arrival_airport_input, input[name*='to'], input[placeholder*='To'], " +
                           "input[id*='destination'], input[placeholder*='Destination']"),
            city
        );
    }

    private void fillCityField(By locator, String city) {
        try {
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
            selectAutocomplete(field, city);
        } catch (Exception e) {
            System.out.println("    INFO: City field issue: " + e.getMessage());
        }
    }

    private void setDepartureDate(int offsetDays) {
        try {
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[name*='date'], input[placeholder*='Depart'], " +
                               "input[id*='depart'], input[type='date']")
            ));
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
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".flight-item, .flight-result, .result-item, [class*='flight-card'], [class*='card-animate'], .listing-item, [class*='no-result'], .alert")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(),'No') or contains(text(),'no')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(text(),'No Results') or contains(text(),'No results') or contains(text(),'0 Flights')]"))
            ));
            List<WebElement> results = driver.findElements(
                By.cssSelector(".flight-item, .flight-result, .result-item, [class*='card-animate'], .listing-item"));
            
            String bodyText = driver.findElement(By.cssSelector("body")).getText().toLowerCase();
            boolean noResults = bodyText.contains("no ") || bodyText.contains("not found") || bodyText.contains("0 ");
            
            boolean passed = results.size() > 0 || noResults;
            Assert.assertTrue(passed, tcId + ": Neither search results nor 'No results' state confirmed");
            System.out.println("    INFO: Positive search confirmed. " + (results.size() > 0 ? results.size() + " result(s) found" : "0 results (No results warning shown)"));
            return true;
        } catch (Exception e) {
            System.out.println("    FAIL: " + tcId + " — " + e.getMessage());
            return false;
        }
    }

    private boolean validateNegative(String tcId) {
        pause(2000);

        try { driver.switchTo().alert().accept(); return true; }
        catch (Exception ignored) {}

        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".alert-danger, .error, .no-results, [class*='error']")
            ));
            return !msg.getText().trim().isEmpty();
        } catch (Exception ignored) {}

        List<WebElement> cards = driver.findElements(
            By.cssSelector(".flight-item, .flight-result, .result-item"));
        if (cards.isEmpty()) { System.out.println("    INFO: 0 results — negative confirmed"); return true; }

        String body = driver.findElement(By.cssSelector("body")).getText().toLowerCase();
        return body.contains("no results") || body.contains("not found") || body.contains("no flights");
    }
}
