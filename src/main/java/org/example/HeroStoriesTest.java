package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Hero section and featured stories
public class HeroStoriesTest extends BaseTest {

    // Test 11 - Purpose: the homepage hero shows a title.
    // Priority 11: runs eleventh.
    @Test(priority = 11)
    public void TestingHeroTitle() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("11- Testing Hero Title");

        WebElement title = driver.findElement(By.xpath("//*[@id='HERO']//h2"));
        System.out.println("Hero title: " + title.getText());
        Assert.assertTrue(title.isDisplayed(), "Hero title was not displayed");
        Assert.assertFalse(title.getText().isBlank(), "Hero title was blank");

        System.out.println("END OF: 11- Testing Hero Title");
    }

    // Test 12 - Purpose: the hero button opens another NPS page.
    // Priority 12: runs twelfth.
    @Test(priority = 12)
    public void TestingHeroCallToAction() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("12- Testing Hero Call To Action");

        WebElement action = driver.findElement(By.xpath("//*[@id='HERO']//a[contains(@class,'usa-button')]"));
        String href = action.getAttribute("href");
        System.out.println("Hero button: " + action.getText() + " -> " + href);
        Assert.assertTrue(href.contains("nps.gov"), "Hero button should stay on nps.gov");

        String before = driver.getCurrentUrl();
        action.click();
        Thread_sleep(2000);

        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertNotEquals(driver.getCurrentUrl(), before, "Hero button did not leave the homepage");
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.nps.gov"), "Left nps.gov");
        Assert.assertTrue(driver.getTitle().contains("National Park Service"), "New page title was wrong");

        System.out.println("END OF: 12- Testing Hero Call To Action");
    }

    // Test 13 - Purpose: the hero photo credit opens a park page.
    // Priority 13: runs thirteenth.
    @Test(priority = 13)
    public void TestingHeroParkCredit() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("13- Testing Hero Park Credit");

        WebElement credit = driver.findElement(By.xpath("//*[@id='HERO']//a[contains(@class,'text-white')]"));
        System.out.println("Credit: " + credit.getText() + " -> " + credit.getAttribute("href"));
        Assert.assertFalse(credit.getText().isBlank(), "Hero credit should name a place");
        Assert.assertTrue(credit.getAttribute("href").contains("nps.gov"), "Credit link left nps.gov");

        credit.click();
        Thread_sleep(2000);

        System.out.println("Page title: " + driver.getTitle());
        Assert.assertTrue(driver.getTitle().contains("National Park"), "Park page title was not shown");
        Assert.assertTrue(driver.getCurrentUrl().startsWith("https://www.nps.gov"), "Left nps.gov");

        System.out.println("END OF: 13- Testing Hero Park Credit");
    }

    // Test 14 - Purpose: the Featured Stories heading is on the homepage.
    // Priority 14: runs fourteenth.
    @Test(priority = 14)
    public void TestingFeaturedStoriesHeading() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("14- Testing Featured Stories Heading");

        WebElement heading = driver.findElement(By.className("HomepageKicker"));
        System.out.println("Heading: " + heading.getText());
        Assert.assertEquals(heading.getText().trim().toUpperCase(), "FEATURED STORIES");

        System.out.println("END OF: 14- Testing Featured Stories Heading");
    }

    // Test 15 - Purpose: at least four featured stories link to NPS pages, and the first one opens.
    // Priority 15: runs fifteenth.
    @Test(priority = 15)
    public void TestingFeaturedStoryLinks() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("15- Testing Featured Story Links");

        List<WebElement> stories = driver.findElements(By.cssSelector(".nps-feature-grid .usa-card__heading a"));
        System.out.println("Featured stories found: " + stories.size());
        Assert.assertTrue(stories.size() >= 4, "Expected at least 4 featured stories");

        for (WebElement story : stories) {
            System.out.println("Story: " + story.getText() + " -> " + story.getAttribute("href"));
            Assert.assertFalse(story.getText().isBlank(), "A featured story is missing its title");
            Assert.assertTrue(story.getAttribute("href").contains("nps.gov"), "Story link left nps.gov");
        }

        WebElement first = stories.get(0);
        new Actions(driver).scrollToElement(first).perform();
        Thread_sleep(1000);
        String href = first.getAttribute("href");
        first.click();
        Thread_sleep(2000);

        System.out.println("Opened: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains(pathOf(href)), "Story link did not open");
        Assert.assertTrue(driver.getTitle().contains("National Park Service"), "Story page title was wrong");

        System.out.println("END OF: 15- Testing Featured Story Links");
    }

    private static String pathOf(String href) {
        int scheme = href.indexOf("://");
        if (scheme < 0) {
            return href;
        }
        int slash = href.indexOf('/', scheme + 3);
        return slash < 0 ? "/" : href.substring(slash);
    }
}
