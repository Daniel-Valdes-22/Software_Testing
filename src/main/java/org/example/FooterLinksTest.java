package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

// Footer branding, app store badges and social links
public class FooterLinksTest extends BaseTest {

    // Test 36 - Purpose: the footer invites visitors to get the NPS app.
    // Priority 36: runs thirty-sixth.
    @Test(priority = 36)
    public void TestingFooterAppMessage() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("36- Testing Footer App Message");

        WebElement footer = driver.findElement(By.id("GlobalFooter"));
        new Actions(driver).scrollToElement(footer).perform();
        Thread_sleep(1000);

        System.out.println("Footer contains app text: " + footer.getText().contains("Download the NPS app"));
        Assert.assertTrue(footer.getText().contains("Experience Your America."),
                "Footer headline was not shown");
        Assert.assertTrue(footer.getText().contains("Download the NPS app"),
                "Footer should mention the NPS app");

        System.out.println("END OF: 36- Testing Footer App Message");
    }

    // Test 37 - Purpose: the footer logo returns home.
    // Priority 37: runs thirty-seventh.
    @Test(priority = 37)
    public void TestingFooterLogo() {
        String URL = "https://www.nps.gov/planyourvisit/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("37- Testing Footer Logo");

        WebElement logo = driver.findElement(By.className("usa-footer__logo"));
        new Actions(driver).scrollToElement(logo).perform();
        Thread_sleep(1000);
        System.out.println("Footer logo: " + logo.getAttribute("href"));
        Assert.assertTrue(logo.getAttribute("href").startsWith("https://www.nps.gov"), "Footer logo href was wrong");

        logo.click();
        Thread_sleep(2000);

        String currentURL = driver.getCurrentUrl();
        System.out.println("CurrentURL: " + currentURL);
        Assert.assertTrue(currentURL.equals("https://www.nps.gov/") || currentURL.contains("/index.htm"),
                "Footer logo did not return home");
        Assert.assertTrue(driver.getTitle().contains("National Park Service"), "Home title was not shown");

        System.out.println("END OF: 37- Testing Footer Logo");
    }

    // Test 38 - Purpose: the App Store badge points at the NPS app.
    // Priority 38: runs thirty-eighth.
    @Test(priority = 38)
    public void TestingAppStoreBadge() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("38- Testing App Store Badge");

        WebElement badge = driver.findElement(By.xpath("//a[contains(@href,'apps.apple.com/us/app/national-park-service')]"));
        new Actions(driver).scrollToElement(badge).perform();
        Thread_sleep(1000);
        WebElement image = badge.findElement(By.tagName("img"));
        System.out.println("App Store alt: " + image.getAttribute("alt"));
        Assert.assertEquals(image.getAttribute("alt"), "Download on the App Store");

        System.out.println("END OF: 38- Testing App Store Badge");
    }

    // Test 39 - Purpose: the Google Play badge points at the NPS app.
    // Priority 39: runs thirty-ninth.
    @Test(priority = 39)
    public void TestingGooglePlayBadge() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("39- Testing Google Play Badge");

        WebElement badge = driver.findElement(By.xpath("//a[contains(@href,'play.google.com/store/apps/details?id=gov.nps.mobileapp')]"));
        new Actions(driver).scrollToElement(badge).perform();
        Thread_sleep(1000);
        WebElement image = badge.findElement(By.tagName("img"));
        System.out.println("Google Play alt: " + image.getAttribute("alt"));
        Assert.assertEquals(image.getAttribute("alt"), "Get it on Google Play");

        System.out.println("END OF: 39- Testing Google Play Badge");
    }

    // Test 40 - Purpose: the footer links to the official NPS social accounts.
    // Priority 40: runs last.
    @Test(priority = 40)
    public void TestingSocialLinks() {
        String URL = "https://www.nps.gov/index.htm";
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("40- Testing Social Links");

        checkSocial(driver, "https://www.facebook.com/nationalparkservice", "Facebook");
        checkSocial(driver, "https://www.youtube.com/nationalparkservice", "Youtube");
        checkSocial(driver, "https://www.instagram.com/nationalparkservice", "Instagram");
        checkSocial(driver, "https://www.x.com/natlparkservice", "X");
        checkSocial(driver, "https://www.flickr.com/nationalparkservice", "Flickr");

        System.out.println("END OF: 40- Testing Social Links");
    }

    // checks one footer social icon
    private void checkSocial(WebDriver driver, String href, String label) {
        WebElement link = driver.findElement(By.xpath("//a[@href='" + href + "']"));
        new Actions(driver).scrollToElement(link).perform();
        Thread_sleep(500);
        WebElement icon = link.findElement(By.tagName("svg"));
        System.out.println(label + ": " + link.getAttribute("href"));
        Assert.assertEquals(icon.getAttribute("aria-label"), label, "Social label for " + href);
    }
}
