package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.Test;

import java.util.List;


public class PricingPageTest extends BaseTest {

    @Test
    public void runPricingTests() {
        System.out.println("\n── TC-10: Pricing Page Tests ──");

        SoftAssert soft = new SoftAssert();

        driver.get(BASE_URL + "/pricing");
        try {
            wait.until(ExpectedConditions.urlContains("pricing"));
            soft.assertTrue(driver.getCurrentUrl().contains("pricing"), "TC-PRC-001: URL wrong");
            logPass("TC-PRC-001: Pricing page opened");
        } catch (Exception e) {
            soft.fail("TC-PRC-001: " + e.getMessage());
        }

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".pricing-plan, .price-card, .plan, [class*='pricing'], " +
                               ".card-pricing, .price-box, div.bg-white.border, div[class*='border-gray-200']")
            ));
            List<WebElement> plans = driver.findElements(
                By.cssSelector(".pricing-plan, .price-card, .plan, [class*='pricing-card'], .price-box, div.bg-white.border, div[class*='border-gray-200']"));
            soft.assertTrue(plans.size() > 0, "TC-PRC-002: No pricing plans found");
            System.out.println("  INFO: " + plans.size() + " pricing plan(s) found");
            logPass("TC-PRC-002: Plans exist (" + plans.size() + ")");
        } catch (Exception e) {
            soft.fail("TC-PRC-002: " + e.getMessage());
        }

        try {
            List<WebElement> prices = driver.findElements(
                By.cssSelector(".price, .amount, [class*='price'], .plan-price, h2.price, " +
                               "span.price, .pricing-value, .gtm-pricing-whatsapp"));
            if (prices.isEmpty()) {
                prices = driver.findElements(By.xpath("//*[contains(text(), '$') or contains(text(), 'Quote') or contains(text(), 'quote')]"));
            }
            soft.assertTrue(prices.size() > 0, "TC-PRC-003: No price elements found");
            for (WebElement price : prices) {
                String text = price.getText().trim();
                soft.assertFalse(text.isEmpty(), "TC-PRC-003: Empty price element");
            }
            logPass("TC-PRC-003: All prices visible");
        } catch (Exception e) {
            soft.fail("TC-PRC-003: " + e.getMessage());
        }

        try {
            List<WebElement> ctaBtns = driver.findElements(
                By.cssSelector("a[href*='demo'], a[href*='buy'], a[href*='order'], " +
                               ".btn-primary, .cta-btn, a.btn[href*='get']"));
            soft.assertTrue(ctaBtns.size() > 0, "TC-PRC-004: No CTA buttons found");
            logPass("TC-PRC-004: CTA buttons exist (" + ctaBtns.size() + ")");
        } catch (Exception e) {
            soft.fail("TC-PRC-004: " + e.getMessage());
        }

        try {
            String pageTitle = driver.getTitle();
            soft.assertFalse(pageTitle.isEmpty(), "TC-PRC-005: Page title empty");
            soft.assertTrue(
                pageTitle.toLowerCase().contains("price") ||
                pageTitle.toLowerCase().contains("pricing") ||
                pageTitle.toLowerCase().contains("phptravels"),
                "TC-PRC-005: Unexpected page title: " + pageTitle
            );
            System.out.println("  INFO: Page title = " + pageTitle);
            logPass("TC-PRC-005: Page title correct");
        } catch (Exception e) {
            soft.fail("TC-PRC-005: " + e.getMessage());
        }

        soft.assertAll();
    }
}
