package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Header and navigation: brand, logo, skip links, park menu
public class HeaderNavigationTest extends BaseTest {

    // Test 6 - Purpose: the header brand reads National Park Service and points home.
    // Priority 6: runs sixth.
    @Test(priority = 6)
    public void TestingHeaderBrand() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("6- Testing Header Brand");

        WebElement brand = driver.findElement(By.className("GlobalHeader__Branding"));
        System.out.println("Brand text: " + brand.getText());
        System.out.println("Brand href: " + brand.getAttribute("href"));
        Assert.assertTrue(brand.getText().contains("National Park Service"), "Header brand text was wrong");
        Assert.assertTrue(brand.getAttribute("href").startsWith("https://www.nps.gov"),
                "Brand link should point at nps.gov");

        System.out.println("END OF: 6- Testing Header Brand");
    }

    // Test 7 - Purpose: the header logo returns to the homepage from another page.
    // Priority 7: runs seventh.
    @Test(priority = 7)
    public void TestingLogoReturnsHome() {
        String URL = "https://www.nps.gov/planyourvisit/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("7- Testing Logo Returns Home");

        driver.findElement(By.className("GlobalHeader__Branding")).click();
        Thread_sleep(2000);

        String currentURL = driver.getCurrentUrl();
        System.out.println("CurrentURL: " + currentURL);
        Assert.assertTrue(currentURL.equals("https://www.nps.gov/") || currentURL.contains("/index.htm"),
                "Logo did not return home");
        Assert.assertTrue(driver.getTitle().contains("National Park Service"), "Home title was not shown");

        System.out.println("END OF: 7- Testing Logo Returns Home");
    }

    // Test 8 - Purpose: the skip link targets the main content.
    // Priority 8: runs eighth.
    @Test(priority = 8)
    public void TestingSkipToMain() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("8- Testing Skip To Main");

        WebElement skip = driver.findElement(By.xpath("//a[@href='#main']"));
        System.out.println("Skip link: " + skip.getAttribute("textContent").trim());
        Assert.assertEquals(skip.getAttribute("textContent").trim(), "Skip to the main content");
        Assert.assertNotNull(driver.findElement(By.id("main")), "Main target is missing");

        System.out.println("END OF: 8- Testing Skip To Main");
    }

    // Test 9 - Purpose: the skip link targets the footer.
    // Priority 9: runs ninth.
    @Test(priority = 9)
    public void TestingSkipToFooter() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("9- Testing Skip To Footer");

        WebElement skip = driver.findElement(By.xpath("//a[@href='#GlobalFooter']"));
        System.out.println("Skip link: " + skip.getAttribute("textContent").trim());
        Assert.assertEquals(skip.getAttribute("textContent").trim(), "Skip to the footer section");
        Assert.assertNotNull(driver.findElement(By.id("GlobalFooter")), "Footer target is missing");

        System.out.println("END OF: 9- Testing Skip To Footer");
    }

    // Test 10 - Purpose: the menu on a park page opens and lists Plan Your Visit.
    // Priority 10: runs tenth.
    @Test(priority = 10)
    public void TestingParkMenu() {
        String URL = "https://www.nps.gov/yell/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("10- Testing Park Menu");

        WebElement toggle = driver.findElement(By.id("GlobalNav-toggle"));
        Assert.assertEquals(toggle.getAttribute("aria-expanded"), "false", "Menu should start closed");
        toggle.click();
        Thread_sleep(3000);

        WebElement plan = driver.findElement(By.xpath("//ul[@id='GlobalNavList']//a[normalize-space()='Plan Your Visit']"));
        System.out.println("Menu link: " + plan.getText() + " -> " + plan.getAttribute("href"));
        Assert.assertEquals(toggle.getAttribute("aria-expanded"), "true", "Menu did not open");
        Assert.assertTrue(plan.getAttribute("href").contains("planyourvisit"), "Plan Your Visit link was wrong");

        System.out.println("END OF: 10- Testing Park Menu");
    }
}
