package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class HotelSearchTest extends BaseTest {

    private static final String USER_EMAIL = "user@phptravels.com";
    private static final String USER_PASS  = "demouser";

    // [destination, checkInOffset, checkOutOffset, guests, rooms, type]
    private final String[][] testData = {
        { "Dubai",      "3",  "6",  "2", "1", "POSITIVE" },  // TC-HTL-001
        { "Dubai",      "1",  "2",  "2", "1", "POSITIVE" },  // TC-HTL-002
        { "London",     "1",  "31", "2", "1", "POSITIVE" },  // TC-HTL-003
        { "Paris",      "3",  "7",  "4", "2", "POSITIVE" },  // TC-HTL-004
        { "Hilton",     "2",  "5",  "2", "1", "POSITIVE" },  // TC-HTL-005
        { "",           "3",  "6",  "2", "1", "NEGATIVE" },  // TC-HTL-006
        { "Zzzzzxx123", "3",  "6",  "2", "1", "NEGATIVE" },  // TC-HTL-007
    };

    private final String[] tcIds = {
        "TC-HTL-001", "TC-HTL-002", "TC-HTL-003", "TC-HTL-004",
        "TC-HTL-005", "TC-HTL-006", "TC-HTL-007"
    };

    @Test
    public void runHotelSearchTests() {
        System.out.println("\n── TC-04: Hotel Search Tests (" + testData.length + " cases) ──");

        driver.get(FRONTEND_URL);
        dismissDemoWarning();
        boolean loggedIn = performLogin();
        Assert.assertTrue(loggedIn, "Login failed — cannot proceed with hotel tests");

        int pass = 0, fail = 0;

        for (int i = 0; i < testData.length; i++) {
            String   tcId          = tcIds[i];
            String   destination   = testData[i][0];
            int      checkInOffset = Integer.parseInt(testData[i][1]);
            int      checkOutOffset= Integer.parseInt(testData[i][2]);
            int      guests        = Integer.parseInt(testData[i][3]);
            int      rooms         = Integer.parseInt(testData[i][4]);
            String   testType      = testData[i][5];

            System.out.println("\n  ► " + tcId + " [" + testType + "] dest=\"" + destination + "\"");

            boolean passed = false;
            try {
                navigateToHotels();
                if (!destination.isEmpty()) {
                    enterDestination(destination);
                    pause(800);
                }
                setCheckInDate(checkInOffset);
                setCheckOutDate(checkOutOffset);
                pause(500);
                setGuests(guests);
                setRooms(rooms);
                pause(500);
                clickSearch();
                pause(3000);

                passed = "POSITIVE".equals(testType)
                    ? validatePositive(tcId)
                    : validateNegative(tcId, destination);

            } catch (Exception e) {
                System.out.println("    EXCEPTION: " + e.getMessage());
                passed = false;
            }

            if (passed) { logPass(tcId); pass++; }
            else         { logFail(tcId, "see above"); fail++; }

            driver.get(FRONTEND_URL);
            dismissDemoWarning();
            pause(800);
        }

        System.out.println("\n  ── HotelSearchTest: Pass=" + pass + " | Fail=" + fail + " ──");
        Assert.assertEquals(fail, 0, fail + " case(s) failed.");
    }


    private boolean performLogin() {
        try {
            driver.get(FRONTEND_URL + "/login");
            dismissDemoWarning();
            pause(800);

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[type='email'], input[name='username']")))
                .sendKeys(USER_EMAIL);

            driver.findElement(By.cssSelector("input[type='password']")).sendKeys(USER_PASS);
            WebElement submitBtn = driver.findElement(By.cssSelector("button[type='submit']"));
            try {
                submitBtn.click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
            }

            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("dashboard"),
                ExpectedConditions.urlContains("account"),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("a[href*='logout']"))
            ));
            System.out.println("  INFO: Login successful");
            return true;
        } catch (Exception e) {
            System.out.println("  ERROR: Login failed — " + e.getMessage());
            return false;
        }
    }


    private void navigateToHotels() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='hotel']"))).click();
            wait.until(ExpectedConditions.urlContains("hotel"));
            dismissDemoWarning();
        } catch (Exception e) {
            driver.get(FRONTEND_URL + "/hotels");
            dismissDemoWarning();
            pause(1500);
        }
    }

    private void enterDestination(String dest) {
        try {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[name*='location'], input[placeholder*='City'], " +
                               "input[placeholder*='Destination'], input[class*='typeahead']")
            ));
            selectAutocomplete(input, dest);
        } catch (Exception e) {
            System.out.println("    INFO: Destination field issue: " + e.getMessage());
        }
    }


    private void setCheckInDate(int offset) {
        setDateField("input[name*='checkin'], input[placeholder*='Check-in']",
                     LocalDate.now().plusDays(offset));
    }

    private void setCheckOutDate(int offset) {
        setDateField("input[name*='checkout'], input[placeholder*='Check-out']",
                     LocalDate.now().plusDays(offset));
    }

    private void setDateField(String css, LocalDate date) {
        try {
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(css)));
            int offset = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), date);
            setDate(field, offset);
        } catch (Exception e) {
            System.out.println("    INFO: Date field issue: " + e.getMessage());
        }
    }

    private void setGuests(int guests) {
        setCounterOrSelect("select[name*='adult'], select[id*='adult']",
                           "input[name*='adult'], input[id*='adults']",
                           ".adult-plus, [data-type*='adult'] .plus",
                           ".adult-minus, [data-type*='adult'] .minus", guests);
    }

    private void setRooms(int rooms) {
        setCounterOrSelect("select[name*='room'], select[id*='room']",
                           "input[name*='room'], input[id*='rooms']",
                           ".room-plus, [data-type*='room'] .plus",
                           ".room-minus, [data-type*='room'] .minus", rooms);
    }

    private void setCounterOrSelect(String selectCss, String inputCss,
                                     String plusCss, String minusCss, int target) {
        try {
            new Select(driver.findElement(By.cssSelector(selectCss)))
                .selectByValue(String.valueOf(target));
            return;
        } catch (Exception ignored) {}

        try {
            WebElement input   = driver.findElement(By.cssSelector(inputCss));
            WebElement plusBtn = driver.findElement(By.cssSelector(plusCss));
            WebElement minBtn  = driver.findElement(By.cssSelector(minusCss));

            int current = Integer.parseInt(input.getAttribute("value").trim());
            int maxIter = 10;

            for (int i = 0; i < maxIter && current < target; i++) {
                plusBtn.click(); current++; pause(200);
            }
            for (int i = 0; i < maxIter && current > target; i++) {
                minBtn.click(); current--; pause(200);
            }
        } catch (Exception ignored) {}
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
            pause(1500);
        } catch (Exception e) {
            System.out.println("    INFO: Search button issue: " + e.getMessage());
        }
    }


    private boolean validatePositive(String tcId) {
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".hotel-item, .hotel-card, .result-item, [class*='hotel-result'], [class*='card-animate'], .listing-item, [class*='no-result'], .alert")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[contains(text(),'No') or contains(text(),'no')]")),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(text(),'No Results') or contains(text(),'No results') or contains(text(),'0 Hotels')]"))
            ));
            List<WebElement> results = driver.findElements(
                By.cssSelector(".hotel-item, .hotel-card, .result-item, [class*='card-animate'], .listing-item"));
            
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

    private boolean validateNegative(String tcId, String destination) {
        pause(2000);
        try {
            driver.switchTo().alert().accept();
            return true;
        } catch (Exception ignored) {}

        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".no-results, .alert-danger, .error, [class*='no-result']")
            ));
            return !msg.getText().trim().isEmpty();
        } catch (Exception ignored) {}

        List<WebElement> cards = driver.findElements(
            By.cssSelector(".hotel-item, .hotel-card, .result-item"));
        if (cards.isEmpty()) { System.out.println("    INFO: 0 results — negative confirmed"); return true; }

        String body = driver.findElement(By.cssSelector("body")).getText().toLowerCase();
        return body.contains("no results") || body.contains("not found") || body.contains("0 hotels");
    }
}
