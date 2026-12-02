package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Footer keyword search at the 1100px responsive breakpoint
public class FooterSearchTest extends BaseTest {

    // Test 31 - Purpose: the footer keyword box is ready.
    // The footer search is the one the site shows below 1200px wide.
    // Priority 31: runs thirty-first.
    @Test(priority = 31)
    public void TestingFooterSearchBox() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        driver.manage().window().setSize(new Dimension(1100, 900));
        Thread_sleep(2000);
        System.out.println("31- Testing Footer Search Box");

        WebElement input = driver.findElement(By.id("GlobalFooterSearchInput"));
        new Actions(driver).scrollToElement(input).perform();
        Thread_sleep(1000);

        WebElement form = driver.findElement(By.id("GlobalFooterSearch"));
        System.out.println("Placeholder: " + input.getAttribute("placeholder"));
        System.out.println("Form action: " + form.getAttribute("action"));
        Assert.assertEquals(input.getAttribute("placeholder"), "Keyword Search");
        Assert.assertEquals(input.getAttribute("name"), "query");
        Assert.assertEquals(input.getAttribute("required"), "true");
        Assert.assertTrue(form.getAttribute("action").contains("/search/"), "Search form action was wrong");

        System.out.println("END OF: 31- Testing Footer Search Box");
    }

    // Test 32 - Purpose: footer search offers This Site and All NPS.
    // Priority 32: runs thirty-second.
    @Test(priority = 32)
    public void TestingSearchScopeButtons() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        driver.manage().window().setSize(new Dimension(1100, 900));
        Thread_sleep(2000);
        System.out.println("32- Testing Search Scope Buttons");

        WebElement thisSite = driver.findElement(By.xpath("//*[@id='GlobalFooterSearch']//button[@data-scope='site']"));
        WebElement allNps = driver.findElement(By.xpath("//*[@id='GlobalFooterSearch']//button[@data-scope='all']"));
        new Actions(driver).scrollToElement(allNps).perform();
        Thread_sleep(1000);

        System.out.println("Buttons: " + thisSite.getText() + " | " + allNps.getText());
        Assert.assertTrue(thisSite.getText().contains("This Site"));
        Assert.assertTrue(allNps.getText().contains("All NPS"));
        Assert.assertEquals(thisSite.getAttribute("type"), "submit");
        Assert.assertEquals(allNps.getAttribute("type"), "submit");

        System.out.println("END OF: 32- Testing Search Scope Buttons");
    }

    // Test 33 - Purpose: searching Yellowstone opens the results page.
    // Priority 33: runs thirty-third.
    @Test(priority = 33)
    public void TestingYellowstoneSearch() {
        searchFor("Yellowstone");
        Thread_sleep(6000);
        System.out.println("33- Testing Yellowstone Search");

        System.out.println("Page title: " + driver.getTitle());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getTitle().contains("Yellowstone"), "Search title did not mention Yellowstone");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("search"), "Search title was wrong");
        Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains("yellowstone"), "Search URL was wrong");

        System.out.println("END OF: 33- Testing Yellowstone Search");
    }

    // Test 34 - Purpose: a Yellowstone result opens the park page.
    // Priority 34: runs thirty-fourth.
    @Test(priority = 34)
    public void TestingSearchResultOpensPark() {
        searchFor("Yellowstone");
        Thread_sleep(6000);
        System.out.println("34- Testing Search Result Opens Park");

        WebElement result = driver.findElement(By.cssSelector("a[href*='nps.gov/yell']"));
        System.out.println("Result: " + result.getAttribute("href"));
        Assert.assertTrue(result.getAttribute("href").contains("/yell"), "Result did not point at Yellowstone");

        new Actions(driver).scrollToElement(result).perform();
        Thread_sleep(1000);
        result.click();
        Thread_sleep(2000);

        WebElement name = driver.findElement(By.className("nps-park-header__title__name"));
        System.out.println("Opened park: " + name.getText());
        Assert.assertTrue(driver.getCurrentUrl().contains("/yell"), "Yellowstone page did not open");
        Assert.assertEquals(name.getText().trim(), "Yellowstone");

        System.out.println("END OF: 34- Testing Search Result Opens Park");
    }

    // Test 35 - Purpose: a blank search stays on the homepage.
    // Priority 35: runs thirty-fifth.
    @Test(priority = 35)
    public void TestingBlankSearch() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        driver.manage().window().setSize(new Dimension(1100, 900));
        Thread_sleep(2000);
        System.out.println("35- Testing Blank Search");

        WebElement input = driver.findElement(By.id("GlobalFooterSearchInput"));
        WebElement allNps = driver.findElement(By.xpath("//*[@id='GlobalFooterSearch']//button[@data-scope='all']"));
        new Actions(driver).scrollToElement(allNps).perform();
        Thread_sleep(1000);
        allNps.click();
        Thread_sleep(1000);

        JavascriptExecutor js = (JavascriptExecutor) driver;
        Boolean missing = (Boolean) js.executeScript("return arguments[0].validity.valueMissing;", input);
        System.out.println("Empty keyword blocked: " + missing);
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertEquals(missing, Boolean.TRUE, "An empty keyword should fail the required check");
        Assert.assertFalse(driver.getCurrentUrl().contains("/search/"), "Blank search should not open results");
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.nps.gov"), "Left nps.gov");

        System.out.println("END OF: 35- Testing Blank Search");
    }

    // types a keyword into the footer search and submits All NPS
    private WebDriver searchFor(String keyword) {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        driver.manage().window().setSize(new Dimension(1100, 900));
        Thread_sleep(2000);

        WebElement input = driver.findElement(By.id("GlobalFooterSearchInput"));
        WebElement allNps = driver.findElement(By.xpath("//*[@id='GlobalFooterSearch']//button[@data-scope='all']"));
        new Actions(driver).scrollToElement(allNps).perform();
        Thread_sleep(1000);
        input.clear();
        input.sendKeys(keyword);
        Thread_sleep(1000);
        allNps.click();
        return driver;
    }
}
