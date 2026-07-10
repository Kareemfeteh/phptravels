package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.Test;

import java.util.List;


public class PageTitleAndSEOTest extends BaseTest {

    // [url, expectedTitleKeyword, tcId]
    private final String[][] pages = {
        { BASE_URL + "/",          "phptravels",  "TC-SEO-001" },
        { BASE_URL + "/demo",      "demo",        "TC-SEO-002" },
        { BASE_URL + "/pricing",   "pric",        "TC-SEO-003" },
        { BASE_URL + "/blog",      "blog",        "TC-SEO-004" },
        { BASE_URL + "/features",  "feature",     "TC-SEO-005" },
    };

    @Test
    public void verifyPageTitles() {
        System.out.println("\n── TC-12: Page Title Tests ──");

        SoftAssert soft = new SoftAssert();

        for (String[] page : pages) {
            String url      = page[0];
            String keyword  = page[1];
            String tcId     = page[2];

            driver.get(url);
            try {
                wait.until(ExpectedConditions.not(
                    ExpectedConditions.titleIs("")
                ));
                String title = driver.getTitle().toLowerCase();
                soft.assertFalse(title.isEmpty(), tcId + ": Title is empty");
                soft.assertTrue(
                    title.contains(keyword) || title.contains("phptravels"),
                    tcId + ": Title '" + title + "' doesn't contain '" + keyword + "'"
                );
                System.out.println("  ✅ " + tcId + ": " + driver.getTitle());
            } catch (Exception e) {
                soft.fail(tcId + ": " + e.getMessage());
            }
        }

        soft.assertAll();
    }

    @Test
    public void verifyH1Elements() {
        System.out.println("\n── TC-12: H1 Elements Test ──");

        SoftAssert soft = new SoftAssert();

        for (String[] page : pages) {
            String url  = page[0];
            String tcId = page[2] + "-H1";

            driver.get(url);
            try {
                pause(800);
                List<WebElement> h1s = driver.findElements(By.cssSelector("h1"));
                soft.assertTrue(h1s.size() >= 1, tcId + ": No H1 on " + url);
                if (!h1s.isEmpty()) {
                    soft.assertFalse(
                        h1s.get(0).getText().trim().isEmpty(),
                        tcId + ": H1 is empty on " + url
                    );
                    System.out.println("  ✅ " + tcId + ": H1 = " + h1s.get(0).getText().trim());
                }
            } catch (Exception e) {
                soft.fail(tcId + ": " + e.getMessage());
            }
        }

        soft.assertAll();
    }

    @Test
    public void verifyLogoAndSocialLinks() {
        System.out.println("\n── TC-12: Logo & Social Links ──");

        SoftAssert soft = new SoftAssert();
        driver.get(BASE_URL);
        pause(800);

        try {
            WebElement logo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("header img, .logo img, nav img, a.logo, .navbar-brand img, header svg, a[href*='phptravels.com'] svg, .bg-primary svg")
            ));
            soft.assertTrue(logo.isDisplayed(), "TC-SEO-006: Logo not visible");
            logPass("TC-SEO-006: Logo visible");
        } catch (Exception e) {
            soft.fail("TC-SEO-006: Logo not found — " + e.getMessage());
        }

        try {
            List<WebElement> socialLinks = driver.findElements(
                By.cssSelector("a[href*='facebook'], a[href*='twitter'], " +
                               "a[href*='linkedin'], a[href*='instagram'], a[href*='youtube']")
            );
            soft.assertTrue(socialLinks.size() >= 3, "TC-SEO-007: Less than 3 social links found");
            System.out.println("  INFO: " + socialLinks.size() + " social link(s) found");
            logPass("TC-SEO-007: Social links (" + socialLinks.size() + ")");
        } catch (Exception e) {
            soft.fail("TC-SEO-007: " + e.getMessage());
        }

        soft.assertAll();
    }
}
