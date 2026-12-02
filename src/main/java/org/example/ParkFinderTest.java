package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Find a Park tool, state dropdown, Florida and Yellowstone pages
public class ParkFinderTest extends BaseTest {

    // Test 26 - Purpose: Find a Park points at the park finder.
    // Priority 26: runs twenty-sixth.
    @Test(priority = 26)
    public void TestingFindAParkLink() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("26- Testing Find A Park Link");

        WebElement link = driver.findElement(By.id("HomepageHeroNavLabelPark"));
        System.out.println("Find a Park: " + link.getText() + " -> " + link.getAttribute("href"));
        Assert.assertEquals(link.getText().trim(), "Find a Park");
        Assert.assertTrue(link.getAttribute("href").contains("/findapark/index.htm"),
                "Find a Park href was wrong");

        System.out.println("END OF: 26- Testing Find A Park Link");
    }

    // Test 27 - Purpose: the Find a Park page loads the search tool.
    // Priority 27: runs twenty-seventh.
    @Test(priority = 27)
    public void TestingFindAParkTool() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("27- Testing Find A Park Tool");

        driver.findElement(By.id("HomepageHeroNavLabelPark")).click();
        Thread_sleep(5000);

        System.out.println("Page title: " + driver.getTitle());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("/findapark/index.htm"), "Finder page did not open");
        Assert.assertTrue(driver.getTitle().contains("Find a Park"), "Finder title was wrong");

        WebElement name = driver.findElement(By.xpath("//form[@id='FindAParkForm']//button[normalize-space()='Name']"));
        WebElement state = driver.findElement(By.xpath("//form[@id='FindAParkForm']//button[normalize-space()='State']"));
        WebElement activity = driver.findElement(By.xpath("//form[@id='FindAParkForm']//button[normalize-space()='Activity']"));
        System.out.println("Finder buttons: " + name.getText() + ", " + state.getText() + ", " + activity.getText());
        Assert.assertTrue(name.isDisplayed(), "Name filter was not shown");
        Assert.assertTrue(state.isDisplayed(), "State filter was not shown");
        Assert.assertTrue(activity.isDisplayed(), "Activity filter was not shown");

        System.out.println("END OF: 27- Testing Find A Park Tool");
    }

    // Test 28 - Purpose: By State lists at least fifty states and includes Florida.
    // Priority 28: runs twenty-eighth.
    @Test(priority = 28)
    public void TestingStateDropdown() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("28- Testing State Dropdown");

        WebElement button = driver.findElement(By.xpath("//button[@aria-label='Parks By State']"));
        new Actions(driver).scrollToElement(button).perform();
        Thread_sleep(1000);
        button.click();
        Thread_sleep(1000);

        List<WebElement> states = driver.findElements(By.className("dropdown-state"));
        System.out.println("State links: " + states.size());
        Assert.assertTrue(states.size() >= 50, "Expected at least 50 state links");

        WebElement florida = driver.findElement(By.xpath("//a[@href='/state/fl/index.htm']"));
        WebElement alaska = driver.findElement(By.xpath("//a[@href='/state/ak/index.htm']"));
        System.out.println("Florida displayed: " + florida.isDisplayed());
        Assert.assertEquals(florida.getText().trim(), "Florida");
        Assert.assertEquals(alaska.getText().trim(), "Alaska");
        Assert.assertTrue(florida.isDisplayed(), "Florida should be visible in the open menu");

        System.out.println("END OF: 28- Testing State Dropdown");
    }

    // Test 29 - Purpose: choosing Florida lists Big Cypress.
    // Priority 29: runs twenty-ninth.
    @Test(priority = 29)
    public void TestingFloridaParks() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("29- Testing Florida Parks");

        WebElement button = driver.findElement(By.xpath("//button[@aria-label='Parks By State']"));
        new Actions(driver).scrollToElement(button).perform();
        Thread_sleep(1000);
        button.click();
        Thread_sleep(1000);

        driver.findElement(By.xpath("//a[@href='/state/fl/index.htm']")).click();
        Thread_sleep(2000);

        WebElement heading = driver.findElement(By.tagName("h1"));
        System.out.println("Heading: " + heading.getText());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("/state/fl/index.htm"), "Florida page did not open");
        Assert.assertTrue(heading.getText().contains("Florida"), "Florida heading was not shown");

        WebElement bigCypress = driver.findElement(By.xpath("//*[@id='list_parks']//a[@href='/bicy/']"));
        System.out.println("Park: " + bigCypress.getText());
        Assert.assertTrue(bigCypress.getText().contains("Big Cypress"), "Big Cypress was not listed");

        System.out.println("END OF: 29- Testing Florida Parks");
    }

    // Test 30 - Purpose: the Yellowstone page shows the park name.
    // Priority 30: runs thirtieth.
    @Test(priority = 30)
    public void TestingYellowstonePage() {
        String URL = "https://www.nps.gov/yell/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("30- Testing Yellowstone Page");

        WebElement name = driver.findElement(By.className("nps-park-header__title__name"));
        WebElement designation = driver.findElement(By.className("nps-park-header__title__designation"));
        System.out.println("Park: " + name.getText() + " " + designation.getText());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertEquals(name.getText().trim(), "Yellowstone");
        Assert.assertTrue(designation.getText().contains("National Park"), "Designation was wrong");
        Assert.assertTrue(driver.getCurrentUrl().contains("/yell/"), "Yellowstone URL was wrong");
        Assert.assertTrue(driver.getTitle().contains("National Park Service"), "Title was wrong");

        System.out.println("END OF: 30- Testing Yellowstone Page");
    }
}
