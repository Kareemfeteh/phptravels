package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;


public class LoginTest extends BaseTest {

    // [email, password, type, description]
    private final String[][] testData = {
        { "user@phptravels.com", "demouser",       "POSITIVE", "Valid credentials"      },
        { "user@phptravels.com", "wrongpassword",  "NEGATIVE", "Wrong password"         },
        { "wrong@email.com",     "demouser",        "NEGATIVE", "Wrong email"            },
        { "",                    "",                "NEGATIVE", "Both fields empty"      },
        { "notanemail",          "demouser",        "NEGATIVE", "Invalid email format"   },
        { "user@",               "demouser",        "NEGATIVE", "Incomplete email"       },
    };

    private final String[] tcIds = {
        "TC-LOGIN-001", "TC-LOGIN-002", "TC-LOGIN-003",
        "TC-LOGIN-004", "TC-LOGIN-005", "TC-LOGIN-006"
    };

    @Test
    public void runLoginTests() {
        System.out.println("\n── TC-05: Login Tests (" + testData.length + " cases) ──");

        int pass = 0, fail = 0;

        for (int i = 0; i < testData.length; i++) {
            String tcId  = tcIds[i];
            String email = testData[i][0];
            String pass_ = testData[i][1];
            String type  = testData[i][2];
            String desc  = testData[i][3];

            System.out.println("\n  ► " + tcId + " [" + type + "] " + desc);

            boolean passed = false;
            try {
                driver.manage().deleteAllCookies();
                driver.get(FRONTEND_URL + "/login");
                dismissDemoWarning();

                fillLoginForm(email, pass_);

                WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[type='submit'], input[type='submit'], .btn-login")
                ));
                try {
                    submitBtn.click();
                } catch (Exception e) {
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
                }

                if ("POSITIVE".equals(type)) {
                    passed = validateLoginSuccess(tcId);
                } else {
                    passed = validateLoginFailure(tcId);
                }

            } catch (Exception e) {
                System.out.println("    EXCEPTION: " + e.getMessage());
                passed = false;
            }

            if (passed) { logPass(tcId); pass++; }
            else         { logFail(tcId, "see above"); fail++; }

            if ("POSITIVE".equals(type)) performLogout();

            pause(500);
        }

        System.out.println("\n  ── LoginTest: Pass=" + pass + " | Fail=" + fail + " ──");
        Assert.assertEquals(fail, 0, fail + " case(s) failed.");
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void fillLoginForm(String email, String password) {
        try {
            WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[type='email'], input[name='username'], input[name='email']")
            ));
            emailField.clear();
            emailField.sendKeys(email);

            WebElement passField = driver.findElement(
                By.cssSelector("input[type='password'], input[name='password']")
            );
            passField.clear();
            passField.sendKeys(password);
        } catch (Exception e) {
            System.out.println("    INFO: Form fill issue: " + e.getMessage());
        }
    }

    private boolean validateLoginSuccess(String tcId) {
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("dashboard"),
                ExpectedConditions.urlContains("account"),
                ExpectedConditions.urlContains("profile"),
                ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("a[href*='logout'], .user-name, .welcome-msg"))
            ));
            System.out.println("    INFO: Login success confirmed");
            return true;
        } catch (TimeoutException e) {
            System.out.println("    FAIL: " + tcId + " — not redirected after login");
            return false;
        }
    }

    private boolean validateLoginFailure(String tcId) {
        try {
            WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".alert-danger, .error-message, .invalid-feedback, " +
                               "[class*='error'], .login-error, .alert")
            ));
            String text = error.getText().trim();
            Assert.assertFalse(text.isEmpty(), tcId + ": Error element empty");
            System.out.println("    INFO: Error shown: " + text);
            return true;
        } catch (TimeoutException e) {
            String url = driver.getCurrentUrl();
            boolean stillOnLogin = url.contains("login");
            if (stillOnLogin) {
                System.out.println("    INFO: Stayed on login page — negative confirmed");
            }
            return stillOnLogin;
        }
    }

    private void performLogout() {
        try {
            driver.findElement(By.cssSelector("a[href*='logout'], .logout")).click();
            pause(800);
        } catch (Exception ignored) {}
    }
}
