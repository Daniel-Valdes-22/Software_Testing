package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Homepage compliance: title, HTTPS, official .gov banner, last-updated date, main landmark
public class HomepageComplianceTest extends BaseTest {

    // Test 1 - Purpose: the homepage title names the National Park Service and the page is HTTPS.
    // Priority 1: TestNG runs the lowest number first.
    @Test(priority = 1)
    public void TestingHomepageTitle() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("1- Testing Homepage Title");

        String title = driver.getTitle();
        System.out.println("Page title: " + title);
        Assert.assertTrue(title.contains("National Park Service"), "Title should name the National Park Service");

        String currentURL = driver.getCurrentUrl();
        System.out.println("CurrentURL: " + currentURL);
        Assert.assertTrue(currentURL.startsWith("https://www.nps.gov"), "Homepage should use HTTPS on nps.gov");

        System.out.println("END OF: 1- Testing Homepage Title");
    }

    // Test 2 - Purpose: open the official .gov banner and read the explanation.
    // Priority 2: runs second.
    @Test(priority = 2)
    public void TestingOfficialGovBanner() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("2- Testing Official Gov Banner");

        // a chat widget hides the banner, so show it before reading the text
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement bannerSection = driver.findElement(By.className("usa-banner"));
        js.executeScript("arguments[0].hidden = false; arguments[0].style.setProperty('display', 'block', 'important');", bannerSection);
        Thread_sleep(1000);

        WebElement header = driver.findElement(By.className("usa-banner__header-text"));
        System.out.println("Banner header: " + header.getText());
        Assert.assertTrue(header.getText().contains("An official website of the United States government"),
                "Official banner header was not shown");

        driver.findElement(By.className("usa-banner__button")).click();
        Thread_sleep(1000);

        WebElement banner = driver.findElement(By.id("gov-banner-default"));
        System.out.println("Banner text: " + banner.getText());
        Assert.assertTrue(banner.getText().contains("Official websites use .gov"),
                ".gov explanation was not shown");

        System.out.println("END OF: 2- Testing Official Gov Banner");
    }

    // Test 3 - Purpose: the same banner explains that HTTPS means a secure connection.
    // Priority 3: runs third.
    @Test(priority = 3)
    public void TestingSecureHttpsBanner() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("3- Testing Secure HTTPS Banner");

        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement bannerSection = driver.findElement(By.className("usa-banner"));
        js.executeScript("arguments[0].hidden = false; arguments[0].style.setProperty('display', 'block', 'important');", bannerSection);
        Thread_sleep(1000);

        driver.findElement(By.className("usa-banner__button")).click();
        Thread_sleep(1000);

        WebElement banner = driver.findElement(By.id("gov-banner-default"));
        System.out.println("HTTPS banner: " + banner.getText());
        Assert.assertTrue(banner.getText().contains("Secure .gov websites use HTTPS"),
                "HTTPS explanation was not shown");
        Assert.assertTrue(banner.getText().toLowerCase().contains("https"),
                "Banner should mention https");

        System.out.println("END OF: 3- Testing Secure HTTPS Banner");
    }

    // Test 4 - Purpose: the homepage shows a last-updated date.
    // Priority 4: runs fourth.
    @Test(priority = 4)
    public void TestingLastUpdatedDate() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("4- Testing Last Updated Date");

        WebElement updated = driver.findElement(By.xpath("//p[contains(., 'Last updated:')]"));
        Actions actions = new Actions(driver);
        actions.scrollToElement(updated).perform();
        Thread_sleep(1000);

        System.out.println("Last updated line: " + updated.getText());
        Assert.assertTrue(updated.getText().contains("Last updated:"), "Last updated line was not shown");
        Assert.assertTrue(updated.getText().matches("(?s).*Last updated:\\s+\\w+\\s+\\d{1,2},\\s+\\d{4}.*"),
                "Expected a Month D, YYYY date");

        System.out.println("END OF: 4- Testing Last Updated Date");
    }

    // Test 5 - Purpose: the page has a main landmark for the content.
    // Priority 5: runs fifth.
    @Test(priority = 5)
    public void TestingMainContentLandmark() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("5- Testing Main Content Landmark");

        WebElement main = driver.findElement(By.id("main"));
        System.out.println("Main role: " + main.getAttribute("role"));
        Assert.assertEquals(main.getAttribute("role"), "main", "Main landmark role was not set");
        Assert.assertTrue(main.isDisplayed(), "Main content was not displayed");

        System.out.println("END OF: 5- Testing Main Content Landmark");
    }
}
