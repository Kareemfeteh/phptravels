package tests;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;


public class NavigationTest extends BaseTest {

    @Test
    public void navigationFlowTest() {
        System.out.println("\n── TC-03: Navigation Flow ──");

        driver.get(BASE_URL + "/");
        waitForUrlContains("phptravels.com");
        Assert.assertTrue(driver.getCurrentUrl().contains("phptravels.com"), "TC-NAV-001: Home page failed");
        logPass("TC-NAV-001: Home Page");

        driver.navigate().to(BASE_URL + "/contact-us");
        waitForUrlContains("contact");
        Assert.assertTrue(driver.getCurrentUrl().contains("contact"), "TC-NAV-002: Contact page failed");
        logPass("TC-NAV-002: Contact Page");

        driver.navigate().back();
        waitForUrlContains("phptravels.com");
        Assert.assertFalse(driver.getCurrentUrl().contains("contact"), "TC-NAV-003: Back to Home failed");
        logPass("TC-NAV-003: Back to Home");

        driver.navigate().to(BASE_URL + "/blog");
        waitForUrlContains("blog");
        Assert.assertTrue(driver.getCurrentUrl().contains("blog"), "TC-NAV-004: Blog page failed");
        logPass("TC-NAV-004: Blog Page");

        driver.navigate().to(BASE_URL + "/contact-us");
        waitForUrlContains("contact");
        Assert.assertTrue(driver.getCurrentUrl().contains("contact"), "TC-NAV-005: Blog→Contact failed");
        logPass("TC-NAV-005: Blog → Contact");

        driver.navigate().back();
        waitForUrlContains("blog");
        Assert.assertTrue(driver.getCurrentUrl().contains("blog"), "TC-NAV-006: Back to Blog failed");
        logPass("TC-NAV-006: Back to Blog");

        driver.navigate().forward();
        waitForUrlContains("contact");
        Assert.assertTrue(driver.getCurrentUrl().contains("contact"), "TC-NAV-007: Forward to Contact failed");
        logPass("TC-NAV-007: Forward to Contact");

        driver.navigate().to(BASE_URL + "/pricing");
        waitForUrlContains("pricing");
        Assert.assertTrue(driver.getCurrentUrl().contains("pricing"), "TC-NAV-008: Pricing page failed");
        logPass("TC-NAV-008: Pricing Page");

        driver.navigate().to(BASE_URL + "/features");
        waitForUrlContains("features");
        Assert.assertTrue(driver.getCurrentUrl().contains("features"), "TC-NAV-009: Features page failed");
        logPass("TC-NAV-009: Features Page");

        driver.navigate().to(BASE_URL + "/about-us");
        waitForUrlContains("about");
        Assert.assertTrue(driver.getCurrentUrl().contains("about"), "TC-NAV-010: About page failed");
        logPass("TC-NAV-010: About Page");

        System.out.println("  ── Navigation Flow: All 10 steps passed ──");
    }


    private void waitForUrlContains(String keyword) {
        wait.until(ExpectedConditions.urlContains(keyword));
    }
}
