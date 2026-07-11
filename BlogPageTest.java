package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.Test;

import java.util.List;

public class BlogPageTest extends BaseTest {

    @Test
    public void runBlogTests() {
        System.out.println("\n── TC-09: Blog Page Tests ──");

        SoftAssert soft = new SoftAssert();


        driver.get(BASE_URL + "/blog");
        try {
            wait.until(ExpectedConditions.urlContains("blog"));
            soft.assertTrue(driver.getCurrentUrl().contains("blog"), "TC-BLOG-001: Blog URL wrong");
            logPass("TC-BLOG-001: Blog page opened");
        } catch (Exception e) {
            soft.fail("TC-BLOG-001: Blog page failed — " + e.getMessage());
        }


        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".blog-item, .post-card, article, .blog-post, [class*='blog']")
            ));
            List<WebElement> articles = driver.findElements(
                By.cssSelector(".blog-item, .post-card, article, .blog-post, [class*='blog-card']"));
            soft.assertTrue(articles.size() > 0, "TC-BLOG-002: No articles found");
            System.out.println("  INFO: " + articles.size() + " article(s) found");
            logPass("TC-BLOG-002: Articles exist (" + articles.size() + ")");
        } catch (Exception e) {
            soft.fail("TC-BLOG-002: " + e.getMessage());
        }


        try {
            List<WebElement> titles = driver.findElements(
                By.cssSelector("h2 a, h3 a, .post-title a, .blog-title a, article h2, article h3"));
            soft.assertTrue(titles.size() > 0, "TC-BLOG-003: No article titles found");
            for (WebElement title : titles) {
                soft.assertFalse(
                    title.getText().trim().isEmpty(),
                    "TC-BLOG-003: Empty title found"
                );
            }
            logPass("TC-BLOG-003: All titles have text");
        } catch (Exception e) {
            soft.fail("TC-BLOG-003: " + e.getMessage());
        }


        String blogListUrl = driver.getCurrentUrl();
        try {
            WebElement firstArticleLink = driver.findElement(
                By.cssSelector("h2 a, h3 a, .post-title a, article a, .blog-item a")
            );
            String articleTitle = firstArticleLink.getText().trim();
            firstArticleLink.click();

            wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(blogListUrl)));
            soft.assertFalse(
                driver.getCurrentUrl().equals(blogListUrl),
                "TC-BLOG-004: Didn't navigate to article"
            );


            WebElement pageTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h1, h2, .article-title, .post-title")
            ));
            soft.assertFalse(pageTitle.getText().trim().isEmpty(), "TC-BLOG-004: Article has no title");
            System.out.println("  INFO: Opened article: " + articleTitle);
            logPass("TC-BLOG-004: Article page opened");
        } catch (Exception e) {
            soft.fail("TC-BLOG-004: " + e.getMessage());
        }


        try {
            driver.navigate().back();
            wait.until(ExpectedConditions.urlContains("blog"));
            soft.assertTrue(driver.getCurrentUrl().contains("blog"), "TC-BLOG-005: Back navigation failed");
            logPass("TC-BLOG-005: Back to blog list");
        } catch (Exception e) {
            soft.fail("TC-BLOG-005: " + e.getMessage());
        }

        soft.assertAll();
    }
}
