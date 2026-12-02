package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// "Discover America's Story" section and its buttons
public class DiscoverSectionTest extends BaseTest {

    // Test 16 - Purpose: the discover section heading is shown.
    // Priority 16: runs sixteenth.
    @Test(priority = 16)
    public void TestingDiscoverHeading() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("16- Testing Discover Heading");

        WebElement heading = driver.findElement(By.xpath("//*[@id='SiteSectionLinks']//h2"));
        new Actions(driver).scrollToElement(heading).perform();
        Thread_sleep(1000);
        System.out.println("Discover heading: " + heading.getText());
        Assert.assertEquals(heading.getText().trim(), "Discover America's Story: The National Parks");

        System.out.println("END OF: 16- Testing Discover Heading");
    }

    // Test 17 - Purpose: Plan Your Visit opens the trip-planning page.
    // Priority 17: runs seventeenth.
    @Test(priority = 17)
    public void TestingPlanYourVisit() {
        openDiscoverLink(17, "Plan Your Visit", "/planyourvisit/index.htm", "Plan Your Visit");
    }

    // Test 18 - Purpose: Learn & Explore opens the learn page.
    // Priority 18: runs eighteenth.
    @Test(priority = 18)
    public void TestingLearnAndExplore() {
        openDiscoverLink(18, "Learn & Explore", "/learnandexplore/index.htm", "Learn & Explore");
    }

    // Test 19 - Purpose: Get Involved opens the get-involved page.
    // Priority 19: runs nineteenth.
    @Test(priority = 19)
    public void TestingGetInvolved() {
        openDiscoverLink(19, "Get Involved", "/getinvolved/index.htm", "Get Involved");
    }

    // Test 20 - Purpose: the discover section shows three buttons.
    // Priority 20: runs twentieth.
    @Test(priority = 20)
    public void TestingDiscoverButtons() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("20- Testing Discover Buttons");

        WebElement section = driver.findElement(By.id("SiteSectionLinks"));
        new Actions(driver).scrollToElement(section).perform();
        Thread_sleep(1000);

        List<WebElement> buttons = section.findElements(By.className("usa-button"));
        System.out.println("Discover buttons: " + buttons.size());
        Assert.assertEquals(buttons.size(), 3, "Expected Plan, Learn, and Get Involved");
        Assert.assertTrue(buttons.get(0).getText().contains("Plan Your Visit"));
        Assert.assertTrue(buttons.get(1).getText().contains("Learn"));
        Assert.assertTrue(buttons.get(2).getText().contains("Get Involved"));

        System.out.println("END OF: 20- Testing Discover Buttons");
    }

    // opens one of the three discover buttons and checks the page it lands on
    private void openDiscoverLink(int number, String linkText, String path, String titlePart) {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println(number + "- Testing " + linkText);

        WebElement link = driver.findElement(By.xpath("//*[@id='SiteSectionLinks']//a[contains(@href,'" + path + "')]"));
        new Actions(driver).scrollToElement(link).perform();
        Thread_sleep(1000);
        System.out.println("Link: " + link.getText() + " -> " + link.getAttribute("href"));
        Assert.assertTrue(link.getText().contains(linkText), "Button text was wrong");

        // click through Javascript so a fixed widget cannot block the button
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", link);
        Thread_sleep(2000);

        System.out.println("Page title: " + driver.getTitle());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains(path), "Did not open " + path);
        Assert.assertTrue(driver.getTitle().contains(titlePart), "Title should contain " + titlePart);
        Assert.assertTrue(driver.getTitle().contains("National Park Service"), "NPS title was not shown");

        System.out.println("END OF: " + number + "- Testing " + linkText);
    }
}
