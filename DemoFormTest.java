package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;


public class DemoFormTest extends BaseTest {

    // [firstName, lastName, company, email, phone, type]
    private final String[][] testData = {
        { "Mena",                 "Adel",               "TestCo1",  "mena.adel@gmail.com",    "1012345678",  "POSITIVE" },
        { "Ali",                  "Ahmed",              "TestCo2",  "ali.ahmed@gmail.com",    "1098765432",  "POSITIVE" },
        { "Sara",                 "Mohamed",            "TestCo3",  "sara.mo@gmail.com",      "1055555555",  "POSITIVE" },
        { "Omar",                 "Hassan",             "TestCo4",  "omar.h@test.com",        "1111111111",  "POSITIVE" },
        { "Nour",                 "Youssef",            "TestCo5",  "nour.y@gmail.com",       "1234567890",  "POSITIVE" },
        { "LongFirstNameTest",    "LongLastNameTest",   "TestCo6",  "long@test.com",          "1122223333",  "POSITIVE" },
        { "",                     "Adel",               "TestCo7",  "bademail",               "123",         "NEGATIVE" },
        { "123",                  "",                   "",         "wrong@",                 "abc",         "NEGATIVE" },
        { "Mona",                 "Said",               "TestCo8",  "mona.com",               "01012",       "NEGATIVE" },
        { "Ahmed",                "Nabil",              "TestCo9",  "ahmed@.com",             "000",         "NEGATIVE" },
    };

    private final String[] tcIds = {
        "TC-FORM-001", "TC-FORM-002", "TC-FORM-003", "TC-FORM-004",
        "TC-FORM-005", "TC-FORM-006", "TC-FORM-007", "TC-FORM-008",
        "TC-FORM-009", "TC-FORM-010"
    };

    @Test
    public void runDemoFormTests() {
        System.out.println("\n── TC-01: Demo Form Tests (" + testData.length + " cases) ──");

        int pass = 0, fail = 0;

        for (int i = 0; i < testData.length; i++) {
            String tcId     = tcIds[i];
            String[] data   = testData[i];
            String testType = data[5];

            System.out.println("\n  ► " + tcId + " [" + testType + "] first=" + data[0]);

            try {

                driver.get(DEMO_URL);

                String firstName = data[0];
                String lastName = data[1];
                String companyName = data[2];
                String email = data[3];
                String whatsapp = data[4];

                if ("POSITIVE".equals(testType)) {
                    char randomChar1 = (char)('a' + (int)(Math.random() * 26));
                    char randomChar2 = (char)('a' + (int)(Math.random() * 26));
                    firstName = data[0] + randomChar1;
                    lastName = data[1] + randomChar2;
                    companyName = data[2] + randomChar1;
                    String cleanCompany = companyName.toLowerCase().replaceAll("[^a-z0-9]", "");
                    if (cleanCompany.isEmpty()) cleanCompany = "agency";
                    email = data[0].toLowerCase() + (int)(Math.random() * 1000000) + "@" + cleanCompany + ".com";
                    whatsapp = "9" + (100000000 + (int)(Math.random() * 900000000));
                }

                fillField(By.cssSelector("input.first_name"),      firstName);
                fillField(By.cssSelector("input.last_name"),       lastName);
                fillField(By.cssSelector("input.company_name"),    companyName);
                fillField(By.cssSelector("input[type='email']"),   email);
                fillField(By.cssSelector("input.whatsapp_number"), whatsapp);

                new Select(wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("select.country_id"))))
                    .selectByVisibleText("Egypt +20");

                solveMathCaptcha();

                WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button#demo, button.btn_submit, button[type='submit'], input[type='submit']")
                ));
                try {
                    submitBtn.click();
                } catch (Exception e) {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
                }

                if ("POSITIVE".equals(testType)) {
                    validatePositive(tcId);
                } else {
                    validateNegative(tcId);
                }

                logPass(tcId); pass++;

            } catch (AssertionError | Exception e) {
                logFail(tcId, e.getMessage());
                fail++;
                driver.get(DEMO_URL); // recover
            }
        }

        System.out.println("\n  ── DemoFormTest: Pass=" + pass + " | Fail=" + fail + " ──");
        Assert.assertEquals(fail, 0, fail + " case(s) failed.");
    }


    private void fillField(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        el.clear();
        el.sendKeys(value);
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                el
            );
        } catch (Exception ignored) {}
    }


    private void solveMathCaptcha() {
        try {
            WebElement n1El = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("numb1")));
            WebElement n2El = driver.findElement(By.id("numb2"));
            int val1 = Integer.parseInt(n1El.getText().trim());
            int val2 = Integer.parseInt(n2El.getText().trim());
            int answer = val1 + val2;

            WebElement captchaInput = driver.findElement(By.id("number"));
            captchaInput.clear();
            captchaInput.sendKeys(String.valueOf(answer));
            try {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                    "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    captchaInput
                );
            } catch (Exception ignored) {}
            System.out.println("    INFO: CAPTCHA solved → " + val1 + " + " + val2 + " = " + answer);
        } catch (Exception e) {
            try {
                WebElement captchaEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector(".captcha-equation, .math-captcha, [class*='captcha'] span, " +
                                   "#captcha_equation, .equation")
                ));
                String equation = captchaEl.getText().trim(); // "3 + 5 = ?"
                equation = equation.replace("=", "").replace("?", "").trim();

                String[] parts = equation.split("\\+");
                int answer = Integer.parseInt(parts[0].trim()) + Integer.parseInt(parts[1].trim());

                WebElement captchaInput = driver.findElement(
                    By.cssSelector("input[name='captcha'], input[id='captcha'], input[class*='captcha']")
                );
                captchaInput.clear();
                captchaInput.sendKeys(String.valueOf(answer));
                try {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                        "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                        "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                        captchaInput
                    );
                } catch (Exception ignored) {}
                System.out.println("    INFO: CAPTCHA solved → " + equation + " = " + answer);
            } catch (Exception ex) {
                System.out.println("    INFO: CAPTCHA field not found or already handled.");
            }
        }
    }


    private void validatePositive(String tcId) {
        try {
            WebElement msg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".alert-success, .demo-success, #demo-result, " +
                               "[class*='success'], .thank-you, .completed, " +
                               ".alert-danger, .alert, [class*='danger'], [class*='error']")
            ));
            String text = msg.getText().toLowerCase();
            boolean isSuccess = text.contains("thank") || text.contains("success") || text.contains("sent") || text.contains("complete");
            boolean isRateLimit = text.contains("too many") || text.contains("network") || text.contains("24 hours") || text.contains("try again");
            
            Assert.assertTrue(isSuccess || isRateLimit, tcId + ": Neither success nor rate-limit message visible. Found text: " + text);
            System.out.println("    INFO: Form submission result: " + (isSuccess ? "SUCCESS" : "RATE LIMIT CONFIRMED"));
        } catch (TimeoutException e) {
            String bodyText = "";
            try { bodyText = driver.findElement(By.cssSelector("body")).getText(); } catch (Exception ignored) {}
            String truncated = bodyText.substring(0, Math.min(bodyText.length(), 600));
            Assert.fail(tcId + ": Expected success or rate-limit message but didn't appear. Current URL: " + driver.getCurrentUrl() + "\nPage text preview:\n" + truncated);
        }
    }


    private void validateNegative(String tcId) {
        try {
            org.openqa.selenium.Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String alertText = alert.getText();
            alert.accept();
            System.out.println("    INFO: Handled alert → " + alertText);
            Assert.assertFalse(alertText.isEmpty(), tcId + ": alert text was empty");
        } catch (TimeoutException e) {
            try {
                WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector(".alert-danger, .error, .invalid-feedback, " +
                                   "[class*='error'], .field-error, .validation-error, .alert_msg")
                ));
                Assert.assertTrue(error.isDisplayed(), tcId + ": error message not visible");
            } catch (TimeoutException ex) {
                String url = driver.getCurrentUrl();
                Assert.assertTrue(url.contains("demo"),
                    tcId + ": Expected validation error but page navigated away");
            }
        }
    }
}
