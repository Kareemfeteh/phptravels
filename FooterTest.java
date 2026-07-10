package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;


public class FooterTest extends BaseTest {

    private final String[][] footerLinks = {
        { "Demo",             "demo"            },
        { "Pricing",          "pricing"         },
        { "Features",         "features"        },
        { "Technology",       "technology"      },
        { "Hire a Team",      "hire"            },
        { "Changelog",        "change-log"      },
        { "Requirements",     "requirements"    },
        { "Mobile Apps",      "mobile-apps"     },
        { "Content Program",  "earn"            },
        { "About Us",         "about"           },
        { "Contact",          "contact"         },
        { "Jobs",             "jobs"            },
        { "Blog",             "blog"            },
        { "Success Stories",  "success"         },
        { "Privacy",          "privacy"         },
        { "Terms",            "terms"           },
    };

    @Test
    public void verifyFooterLinks() {
        System.out.println("\n── TC-02: Footer Links (" + footerLinks.length + " links) ──");

        SoftAssert soft = new SoftAssert();

        driver.get(DEMO_URL);
        String homeUrl = driver.getCurrentUrl();

        for (int i = 0; i < footerLinks.length; i++) {
            String linkText   = footerLinks[i][0];
            String urlKeyword = footerLinks[i][1];
            String tcId       = String.format("TC-FOOT-%03d", i + 1);

            System.out.println("  ► " + tcId + ": " + linkText);

            try {
                scrollToFooter();

                WebElement footer = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("footer")));
                WebElement link = footer.findElement(By.partialLinkText(linkText));
                wait.until(ExpectedConditions.elementToBeClickable(link));
                link.click();

                wait.until(ExpectedConditions.urlContains(urlKeyword));

                String currentUrl = driver.getCurrentUrl();

                soft.assertTrue(
                    currentUrl.contains(urlKeyword),
                    tcId + ": Expected URL to contain '" + urlKeyword + "' but got: " + currentUrl
                );

                System.out.println("    ✅ PASS: " + linkText + " → " + currentUrl);

            } catch (Exception e) {
                soft.fail(tcId + ": FAIL for '" + linkText + "' — " + e.getMessage());
                System.out.println("    ❌ FAIL: " + linkText + " — " + e.getMessage());
            }

            driver.navigate().to(homeUrl);
            pause(500);
        }

        soft.assertAll();
    }

    @Test
    public void verifyContactInfo() {
        System.out.println("\n── TC-02: Contact Info ──");

        driver.get(DEMO_URL);
        String pageSource = driver.getPageSource();

        Assert.assertTrue(
            pageSource.contains("info@phptravels.com"),
            "TC-FOOT-019: Email not found on page"
        );
        Assert.assertTrue(
            pageSource.contains("+923311442244") || pageSource.contains("923311442244"),
            "TC-FOOT-019: Phone not found on page"
        );
        logPass("TC-FOOT-019: Contact Info");
    }

    @Test
    public void verifyCopyright() {
        System.out.println("\n── TC-02: Copyright ──");

        driver.get(DEMO_URL);
        Assert.assertTrue(
            driver.getPageSource().toLowerCase().contains("all rights reserved"),
            "TC-FOOT-020: Copyright text not found"
        );
        logPass("TC-FOOT-020: Copyright");
    }

    // ── Helper ────────────────────────────────────────────────────
    private void scrollToFooter() {
        try {
            org.openqa.selenium.JavascriptExecutor js =
                (org.openqa.selenium.JavascriptExecutor) driver;
            js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
            pause(400);
        } catch (Exception ignored) {}
    }
}
