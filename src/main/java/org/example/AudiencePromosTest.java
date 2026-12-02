package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Audience promos: history, nature, kids, educators
public class AudiencePromosTest extends BaseTest {

    // Test 21 - Purpose: four audience promos are on the homepage.
    // Priority 21: runs twenty-first.
    @Test(priority = 21)
    public void TestingAudiencePromos() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("21- Testing Audience Promos");

        WebElement first = driver.findElement(By.id("ContentPromo-1"));
        new Actions(driver).scrollToElement(first).perform();
        Thread_sleep(1000);

        String history = driver.findElement(By.cssSelector("#ContentPromo-1 .ContentPromo-title")).getText();
        String nature = driver.findElement(By.cssSelector("#ContentPromo-2 .ContentPromo-title")).getText();
        String kids = driver.findElement(By.cssSelector("#ContentPromo-3 .ContentPromo-title")).getText();
        String teachers = driver.findElement(By.cssSelector("#ContentPromo-4 .ContentPromo-title")).getText();
        System.out.println("Promos: " + history + " | " + nature + " | " + kids + " | " + teachers);

        Assert.assertTrue(history.contains("Discover History"));
        Assert.assertTrue(nature.contains("Explore Nature"));
        Assert.assertTrue(kids.contains("For Kids"));
        Assert.assertTrue(teachers.contains("For Educators"));

        System.out.println("END OF: 21- Testing Audience Promos");
    }

    // Test 22 - Purpose: Discover History opens the history page.
    // Priority 22: runs twenty-second.
    @Test(priority = 22)
    public void TestingDiscoverHistory() {
        openPromo(22, 1, "/history/index.htm", "Discover History");
    }

    // Test 23 - Purpose: Explore Nature opens the nature page.
    // Priority 23: runs twenty-third.
    @Test(priority = 23)
    public void TestingExploreNature() {
        openPromo(23, 2, "/nature/index.htm", "Explore Nature");
    }

    // Test 24 - Purpose: For Kids opens the kids page.
    // Priority 24: runs twenty-fourth.
    @Test(priority = 24)
    public void TestingForKids() {
        openPromo(24, 3, "/kids/index.htm", "Kids");
    }

    // Test 25 - Purpose: For Educators opens the teachers page.
    // Priority 25: runs twenty-fifth.
    @Test(priority = 25)
    public void TestingForEducators() {
        openPromo(25, 4, "/teachers/index.htm", "Teachers");
    }

    // opens one audience promo and checks the page it lands on
    private void openPromo(int number, int index, String path, String titlePart) {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println(number + "- Testing promo " + index);

        WebElement link = driver.findElement(By.cssSelector("#ContentPromo-" + index + " a"));
        new Actions(driver).scrollToElement(link).perform();
        Thread_sleep(1000);
        System.out.println("Promo href: " + link.getAttribute("href"));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", link);
        Thread_sleep(2000);

        System.out.println("Page title: " + driver.getTitle());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains(path), "Did not open " + path);
        Assert.assertTrue(driver.getTitle().contains(titlePart), "Title should contain " + titlePart);

        System.out.println("END OF: " + number + "- Testing promo " + index);
    }
}
