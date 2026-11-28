package org.example;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.TestNG;
import org.testng.annotations.Test;

import java.util.List;

public class Main {

    // Test 1 - Purpose: the homepage title names the National Park Service and the page is HTTPS.
    // Priority 1: TestNG runs the lowest number first.
    @Test(priority = 1)
    public void TestingHomepageTitle() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 1- Testing Homepage Title");
    }

    // Test 2 - Purpose: open the official .gov banner and read the explanation.
    // Priority 2: runs second.
    @Test(priority = 2)
    public void TestingOfficialGovBanner() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 2- Testing Official Gov Banner");
    }

    // Test 3 - Purpose: the same banner explains that HTTPS means a secure connection.
    // Priority 3: runs third.
    @Test(priority = 3)
    public void TestingSecureHttpsBanner() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 3- Testing Secure HTTPS Banner");
    }

    // Test 4 - Purpose: the homepage shows a last-updated date.
    // Priority 4: runs fourth.
    @Test(priority = 4)
    public void TestingLastUpdatedDate() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 4- Testing Last Updated Date");
    }

    // Test 5 - Purpose: the page has a main landmark for the content.
    // Priority 5: runs fifth.
    @Test(priority = 5)
    public void TestingMainContentLandmark() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("5- Testing Main Content Landmark");

        WebElement main = driver.findElement(By.id("main"));
        System.out.println("Main role: " + main.getAttribute("role"));
        Assert.assertEquals(main.getAttribute("role"), "main", "Main landmark role was not set");
        Assert.assertTrue(main.isDisplayed(), "Main content was not displayed");

        driver.quit();
        System.out.println("END OF: 5- Testing Main Content Landmark");
    }

    // Test 6 - Purpose: the header brand reads National Park Service and points home.
    // Priority 6: runs sixth.
    @Test(priority = 6)
    public void TestingHeaderBrand() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 6- Testing Header Brand");
    }

    // Test 7 - Purpose: the header logo returns to the homepage from another page.
    // Priority 7: runs seventh.
    @Test(priority = 7)
    public void TestingLogoReturnsHome() {
        String URL = "https://www.nps.gov/planyourvisit/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 7- Testing Logo Returns Home");
    }

    // Test 8 - Purpose: the skip link targets the main content.
    // Priority 8: runs eighth.
    @Test(priority = 8)
    public void TestingSkipToMain() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("8- Testing Skip To Main");

        WebElement skip = driver.findElement(By.xpath("//a[@href='#main']"));
        System.out.println("Skip link: " + skip.getAttribute("textContent").trim());
        Assert.assertEquals(skip.getAttribute("textContent").trim(), "Skip to the main content");
        Assert.assertNotNull(driver.findElement(By.id("main")), "Main target is missing");

        driver.quit();
        System.out.println("END OF: 8- Testing Skip To Main");
    }

    // Test 9 - Purpose: the skip link targets the footer.
    // Priority 9: runs ninth.
    @Test(priority = 9)
    public void TestingSkipToFooter() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("9- Testing Skip To Footer");

        WebElement skip = driver.findElement(By.xpath("//a[@href='#GlobalFooter']"));
        System.out.println("Skip link: " + skip.getAttribute("textContent").trim());
        Assert.assertEquals(skip.getAttribute("textContent").trim(), "Skip to the footer section");
        Assert.assertNotNull(driver.findElement(By.id("GlobalFooter")), "Footer target is missing");

        driver.quit();
        System.out.println("END OF: 9- Testing Skip To Footer");
    }

    // Test 10 - Purpose: the menu on a park page opens and lists Plan Your Visit.
    // Priority 10: runs tenth.
    @Test(priority = 10)
    public void TestingParkMenu() {
        String URL = "https://www.nps.gov/yell/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 10- Testing Park Menu");
    }

    // Test 11 - Purpose: the homepage hero shows a title.
    // Priority 11: runs eleventh.
    @Test(priority = 11)
    public void TestingHeroTitle() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("11- Testing Hero Title");

        WebElement title = driver.findElement(By.xpath("//*[@id='HERO']//h2"));
        System.out.println("Hero title: " + title.getText());
        Assert.assertTrue(title.isDisplayed(), "Hero title was not displayed");
        Assert.assertFalse(title.getText().isBlank(), "Hero title was blank");

        driver.quit();
        System.out.println("END OF: 11- Testing Hero Title");
    }

    // Test 12 - Purpose: the hero button opens another NPS page.
    // Priority 12: runs twelfth.
    @Test(priority = 12)
    public void TestingHeroCallToAction() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 12- Testing Hero Call To Action");
    }

    // Test 13 - Purpose: the hero photo credit opens a park page.
    // Priority 13: runs thirteenth.
    @Test(priority = 13)
    public void TestingHeroParkCredit() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 13- Testing Hero Park Credit");
    }

    // Test 14 - Purpose: the Featured Stories heading is on the homepage.
    // Priority 14: runs fourteenth.
    @Test(priority = 14)
    public void TestingFeaturedStoriesHeading() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("14- Testing Featured Stories Heading");

        WebElement heading = driver.findElement(By.className("HomepageKicker"));
        System.out.println("Heading: " + heading.getText());
        Assert.assertEquals(heading.getText().trim().toUpperCase(), "FEATURED STORIES");

        driver.quit();
        System.out.println("END OF: 14- Testing Featured Stories Heading");
    }

    // Test 15 - Purpose: at least four featured stories link to NPS pages, and the first one opens.
    // Priority 15: runs fifteenth.
    @Test(priority = 15)
    public void TestingFeaturedStoryLinks() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 15- Testing Featured Story Links");
    }

    // Test 16 - Purpose: the discover section heading is shown.
    // Priority 16: runs sixteenth.
    @Test(priority = 16)
    public void TestingDiscoverHeading() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("16- Testing Discover Heading");

        WebElement heading = driver.findElement(By.xpath("//*[@id='SiteSectionLinks']//h2"));
        new Actions(driver).scrollToElement(heading).perform();
        Thread_sleep(1000);
        System.out.println("Discover heading: " + heading.getText());
        Assert.assertEquals(heading.getText().trim(), "Discover America's Story: The National Parks");

        driver.quit();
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
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 20- Testing Discover Buttons");
    }

    // Test 21 - Purpose: four audience promos are on the homepage.
    // Priority 21: runs twenty-first.
    @Test(priority = 21)
    public void TestingAudiencePromos() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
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

    // Test 26 - Purpose: Find a Park points at the park finder.
    // Priority 26: runs twenty-sixth.
    @Test(priority = 26)
    public void TestingFindAParkLink() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("26- Testing Find A Park Link");

        WebElement link = driver.findElement(By.id("HomepageHeroNavLabelPark"));
        System.out.println("Find a Park: " + link.getText() + " -> " + link.getAttribute("href"));
        Assert.assertEquals(link.getText().trim(), "Find a Park");
        Assert.assertTrue(link.getAttribute("href").contains("/findapark/index.htm"),
                "Find a Park href was wrong");

        driver.quit();
        System.out.println("END OF: 26- Testing Find A Park Link");
    }

    // Test 27 - Purpose: the Find a Park page loads the search tool.
    // Priority 27: runs twenty-seventh.
    @Test(priority = 27)
    public void TestingFindAParkTool() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 27- Testing Find A Park Tool");
    }

    // Test 28 - Purpose: By State lists at least fifty states and includes Florida.
    // Priority 28: runs twenty-eighth.
    @Test(priority = 28)
    public void TestingStateDropdown() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 28- Testing State Dropdown");
    }

    // Test 29 - Purpose: choosing Florida lists Big Cypress.
    // Priority 29: runs twenty-ninth.
    @Test(priority = 29)
    public void TestingFloridaParks() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 29- Testing Florida Parks");
    }

    // Test 30 - Purpose: the Yellowstone page shows the park name.
    // Priority 30: runs thirtieth.
    @Test(priority = 30)
    public void TestingYellowstonePage() {
        String URL = "https://www.nps.gov/yell/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 30- Testing Yellowstone Page");
    }

    // Test 31 - Purpose: the footer keyword box is ready.
    // The footer search is the one the site shows below 1200px wide.
    // Priority 31: runs thirty-first.
    @Test(priority = 31)
    public void TestingFooterSearchBox() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 31- Testing Footer Search Box");
    }

    // Test 32 - Purpose: footer search offers This Site and All NPS.
    // Priority 32: runs thirty-second.
    @Test(priority = 32)
    public void TestingSearchScopeButtons() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 32- Testing Search Scope Buttons");
    }

    // Test 33 - Purpose: searching Yellowstone opens the results page.
    // Priority 33: runs thirty-third.
    @Test(priority = 33)
    public void TestingYellowstoneSearch() {
        WebDriver driver = searchFor("Yellowstone");
        Thread_sleep(6000);
        System.out.println("33- Testing Yellowstone Search");

        System.out.println("Page title: " + driver.getTitle());
        System.out.println("CurrentURL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getTitle().contains("Yellowstone"), "Search title did not mention Yellowstone");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("search"), "Search title was wrong");
        Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains("yellowstone"), "Search URL was wrong");

        driver.quit();
        System.out.println("END OF: 33- Testing Yellowstone Search");
    }

    // Test 34 - Purpose: a Yellowstone result opens the park page.
    // Priority 34: runs thirty-fourth.
    @Test(priority = 34)
    public void TestingSearchResultOpensPark() {
        WebDriver driver = searchFor("Yellowstone");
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

        driver.quit();
        System.out.println("END OF: 34- Testing Search Result Opens Park");
    }

    // Test 35 - Purpose: a blank search stays on the homepage.
    // Priority 35: runs thirty-fifth.
    @Test(priority = 35)
    public void TestingBlankSearch() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 35- Testing Blank Search");
    }

    // Test 36 - Purpose: the footer invites visitors to get the NPS app.
    // Priority 36: runs thirty-sixth.
    @Test(priority = 36)
    public void TestingFooterAppMessage() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 36- Testing Footer App Message");
    }

    // Test 37 - Purpose: the footer logo returns home.
    // Priority 37: runs thirty-seventh.
    @Test(priority = 37)
    public void TestingFooterLogo() {
        String URL = "https://www.nps.gov/planyourvisit/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 37- Testing Footer Logo");
    }

    // Test 38 - Purpose: the App Store badge points at the NPS app.
    // Priority 38: runs thirty-eighth.
    @Test(priority = 38)
    public void TestingAppStoreBadge() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 38- Testing App Store Badge");
    }

    // Test 39 - Purpose: the Google Play badge points at the NPS app.
    // Priority 39: runs thirty-ninth.
    @Test(priority = 39)
    public void TestingGooglePlayBadge() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: 39- Testing Google Play Badge");
    }

    // Test 40 - Purpose: the footer links to the official NPS social accounts.
    // Priority 40: runs last.
    @Test(priority = 40)
    public void TestingSocialLinks() {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
        driver.get(URL);
        driver.manage().window().maximize();
        Thread_sleep(2000);
        System.out.println("40- Testing Social Links");

        checkSocial(driver, "https://www.facebook.com/nationalparkservice", "Facebook");
        checkSocial(driver, "https://www.youtube.com/nationalparkservice", "Youtube");
        checkSocial(driver, "https://www.instagram.com/nationalparkservice", "Instagram");
        checkSocial(driver, "https://www.x.com/natlparkservice", "X");
        checkSocial(driver, "https://www.flickr.com/nationalparkservice", "Flickr");

        driver.quit();
        System.out.println("END OF: 40- Testing Social Links");
    }

    // opens one of the three discover buttons and checks the page it lands on
    private void openDiscoverLink(int number, String linkText, String path, String titlePart) {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: " + number + "- Testing " + linkText);
    }

    // opens one audience promo and checks the page it lands on
    private void openPromo(int number, int index, String path, String titlePart) {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

        driver.quit();
        System.out.println("END OF: " + number + "- Testing promo " + index);
    }

    // types a keyword into the footer search and submits All NPS
    private WebDriver searchFor(String keyword) {
        String URL = "https://www.nps.gov/index.htm";
        WebDriver driver = new ChromeDriver();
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

    // checks one footer social icon
    private void checkSocial(WebDriver driver, String href, String label) {
        WebElement link = driver.findElement(By.xpath("//a[@href='" + href + "']"));
        new Actions(driver).scrollToElement(link).perform();
        Thread_sleep(500);
        WebElement icon = link.findElement(By.tagName("svg"));
        System.out.println(label + ": " + link.getAttribute("href"));
        Assert.assertEquals(icon.getAttribute("aria-label"), label, "Social label for " + href);
    }

    private static String pathOf(String href) {
        int scheme = href.indexOf("://");
        if (scheme < 0) {
            return href;
        }
        int slash = href.indexOf('/', scheme + 3);
        return slash < 0 ? "/" : href.substring(slash);
    }

    // helper Function - Used for Thread_sleep time - Necessary for ease and visualization.
    public static void Thread_sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // main function to run code
    public static void main(String[] args) {
        TestNG testng = new TestNG();
        testng.setTestClasses(new Class[]{Main.class});
        testng.run();
    }
}
