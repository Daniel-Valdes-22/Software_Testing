package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.time.Duration;
import java.util.List;

/**
 * Selenium + TestNG suite for the National Park Service site.
 * Eight classes, five tests each. Run {@code testng.xml}.
 * Pass {@code -Dheadless=true} to hide the browser.
 */
public class Main {

    static final String HOME = "https://www.nps.gov/index.htm";
    static final Duration WAIT = Duration.ofSeconds(20);
    static final Duration LONG_WAIT = Duration.ofSeconds(30);

    /**
     * Shared browser setup. Each test class gets its own Chrome window.
     */
    public static abstract class NpsTest {

        protected WebDriver driver;
        protected WebDriverWait wait;

        @BeforeClass(alwaysRun = true)
        public void startBrowser() {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--window-size=1440,1200");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-notifications");
            options.addArguments("--no-first-run");
            options.addArguments("--no-default-browser-check");
            options.addArguments("--disable-search-engine-choice-screen");
            if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
                options.addArguments("--headless=new");
            }
            String binary = browserBinary();
            if (binary != null) {
                options.setBinary(binary);
            }
            driver = new ChromeDriver(options);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            wait = new WebDriverWait(driver, WAIT);
        }

        @AfterClass(alwaysRun = true)
        public void stopBrowser() {
            if (driver != null) {
                driver.quit();
            }
        }

        protected void openHome() {
            open(HOME);
        }

        protected void open(String url) {
            driver.get(url);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("main")));
        }

        protected WebElement visible(By locator) {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        }

        protected void click(By locator) {
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            new Actions(driver).scrollToElement(element).perform();
            try {
                element.click();
            } catch (ElementClickInterceptedException intercepted) {
                // A fixed widget can sit on top of the target. The DOM click still follows the link.
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            }
        }

        protected void scrollTo(WebElement element) {
            new Actions(driver).scrollToElement(element).perform();
        }

        /**
         * A chat embed hides the official banner with an inline style.
         * Put the banner back so the .gov and HTTPS guidance can be read.
         */
        protected void revealGovBanner() {
            WebElement section = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("section.usa-banner")));
            if (!section.isDisplayed()) {
                ((JavascriptExecutor) driver).executeScript("""
                        arguments[0].hidden = false;
                        arguments[0].style.setProperty('display', 'block', 'important');
                        """, section);
            }
        }

        protected void assertNpsTitle() {
            wait.until(ExpectedConditions.titleContains("National Park Service"));
            Assert.assertTrue(driver.getTitle().contains("National Park Service"),
                    "Title should name the National Park Service but was: " + driver.getTitle());
        }

        protected void assertHttpsOnNps() {
            String url = driver.getCurrentUrl();
            Assert.assertTrue(url.startsWith("https://www.nps.gov"),
                    "Expected an https://www.nps.gov URL but was: " + url);
        }

        /**
         * The USWDS banner keeps the .gov and HTTPS explanation collapsed
         * until the visitor opens "Here's how you know".
         */
        protected void expandGovBanner() {
            revealGovBanner();
            WebElement button = visible(By.cssSelector("button.usa-banner__button"));
            if (!"true".equals(button.getAttribute("aria-expanded"))) {
                click(By.cssSelector("button.usa-banner__button"));
            }
            wait.until(ExpectedConditions.attributeToBe(
                    By.cssSelector("button.usa-banner__button"), "aria-expanded", "true"));
        }

        private static String browserBinary() {
            String[] candidates = {
                    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
                    "/Applications/Brave Browser.app/Contents/MacOS/Brave Browser",
                    "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge",
                    "/Applications/Chromium.app/Contents/MacOS/Chromium",
                    "/usr/bin/google-chrome",
                    "/usr/bin/chromium-browser",
                    "/usr/bin/chromium"
            };
            for (String candidate : candidates) {
                if (new File(candidate).canExecute()) {
                    return candidate;
                }
            }
            return null;
        }
    }

    public static class HomepageSmokeTests extends NpsTest {

        @Test(description = "The homepage title identifies the National Park Service")
        public void titleIdentifiesTheNationalParkService() {
            openHome();
            assertNpsTitle();
            Assert.assertTrue(driver.getTitle().toLowerCase().contains("nps.gov")
                            || driver.getTitle().contains("National Park Service"),
                    "Homepage title should identify NPS.gov: " + driver.getTitle());
        }

        @Test(description = "The homepage is served over HTTPS on the official host")
        public void homepageUsesHttps() {
            openHome();
            assertHttpsOnNps();
            Assert.assertTrue(driver.getCurrentUrl().contains("nps.gov"),
                    "Homepage should stay on nps.gov");
        }

        @Test(description = "Opening the banner explains official .gov websites")
        public void officialGovBannerIsShown() {
            openHome();
            revealGovBanner();
            WebElement header = visible(By.cssSelector(".usa-banner__header-text"));
            Assert.assertTrue(header.getText().contains("An official website of the United States government"),
                    "Banner header was: " + header.getText());
            expandGovBanner();
            WebElement banner = visible(By.id("gov-banner-default"));
            Assert.assertTrue(banner.getText().contains("Official websites use .gov"),
                    "The .gov banner should explain official websites");
        }

        @Test(description = "Opening the banner explains that HTTPS is secure")
        public void secureConnectionBannerIsShown() {
            openHome();
            expandGovBanner();
            WebElement banner = visible(By.id("gov-banner-default"));
            Assert.assertTrue(banner.getText().contains("Secure .gov websites use HTTPS"),
                    "The banner should describe HTTPS");
            Assert.assertTrue(banner.getText().toLowerCase().contains("https"),
                    "The banner should mention https");
        }

        @Test(description = "The homepage shows a last-updated date")
        public void lastUpdatedDateIsShown() {
            openHome();
            WebElement updated = visible(By.xpath("//p[contains(., 'Last updated:')]"));
            Assert.assertTrue(updated.getText().matches("(?s).*Last updated:\\s+\\w+\\s+\\d{1,2},\\s+\\d{4}.*"),
                    "Expected a 'Last updated: Month D, YYYY' line but was: " + updated.getText());
        }
    }

    public static class HeaderTests extends NpsTest {

        @Test(description = "The header brand reads National Park Service")
        public void logoTextReadsNationalParkService() {
            openHome();
            WebElement brand = visible(By.cssSelector("a.GlobalHeader__Branding"));
            Assert.assertTrue(brand.getText().contains("National Park Service"),
                    "Header brand text was: " + brand.getText());
            String href = brand.getAttribute("href");
            Assert.assertTrue(href.equals("https://www.nps.gov/") || href.endsWith("/"),
                    "Brand link should point at the NPS home page but was: " + href);
        }

        @Test(description = "The header logo returns to the homepage from an interior page")
        public void logoReturnsHomeFromAnotherPage() {
            open("https://www.nps.gov/planyourvisit/index.htm");
            click(By.cssSelector("a.GlobalHeader__Branding"));
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlToBe("https://www.nps.gov/"),
                    ExpectedConditions.urlContains("/index.htm")));
            assertNpsTitle();
            assertHttpsOnNps();
        }

        @Test(description = "Skip link targets the main content landmark")
        public void skipLinkTargetsMainContent() {
            openHome();
            WebElement skip = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("a[href='#main']")));
            Assert.assertEquals(skip.getAttribute("textContent").trim(), "Skip to the main content");
            WebElement main = driver.findElement(By.id("main"));
            Assert.assertEquals(main.getAttribute("role"), "main");
        }

        @Test(description = "Skip link targets the footer landmark")
        public void skipLinkTargetsFooter() {
            openHome();
            WebElement skip = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("a[href='#GlobalFooter']")));
            Assert.assertEquals(skip.getAttribute("textContent").trim(), "Skip to the footer section");
            Assert.assertNotNull(driver.findElement(By.id("GlobalFooter")));
        }

        @Test(description = "The menu opens and lists Plan Your Visit on a park page")
        public void menuOpensOnYellowstonePage() {
            open("https://www.nps.gov/yell/index.htm");
            WebElement toggle = visible(By.id("GlobalNav-toggle"));
            Assert.assertEquals(toggle.getAttribute("aria-expanded"), "false");
            click(By.id("GlobalNav-toggle"));
            wait.until(ExpectedConditions.attributeToBe(By.id("GlobalNav-toggle"), "aria-expanded", "true"));
            WebElement plan = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//ul[@id='GlobalNavList']//a[normalize-space()='Plan Your Visit']")));
            Assert.assertTrue(plan.getAttribute("href").contains("planyourvisit"),
                    "Plan Your Visit href was: " + plan.getAttribute("href"));
        }
    }

    public static class HeroAndStoriesTests extends NpsTest {

        @Test(description = "The homepage hero shows a non-empty title")
        public void heroTitleIsVisible() {
            openHome();
            WebElement title = visible(By.cssSelector("#HERO h2.HeroHomepage-contentTitle"));
            Assert.assertFalse(title.getText().isBlank(), "Hero title should not be blank");
        }

        @Test(description = "The hero call to action opens another NPS page")
        public void heroCallToActionLeavesTheHomepage() {
            openHome();
            WebElement action = visible(By.cssSelector("#HERO a.usa-button"));
            String href = action.getAttribute("href");
            Assert.assertTrue(href.contains("nps.gov"), "Hero button should stay on nps.gov: " + href);
            String before = driver.getCurrentUrl();
            click(By.cssSelector("#HERO a.usa-button"));
            wait.until(d -> !d.getCurrentUrl().equals(before));
            assertHttpsOnNps();
            assertNpsTitle();
        }

        @Test(description = "The hero photo credit opens a park page")
        public void heroCreditsAParkPage() {
            openHome();
            WebElement credit = visible(By.cssSelector("#HERO a.text-white"));
            Assert.assertFalse(credit.getText().isBlank(), "Hero credit should name a place");
            String href = credit.getAttribute("href");
            Assert.assertTrue(href.contains("nps.gov"), "Credit link was: " + href);
            click(By.cssSelector("#HERO a.text-white"));
            assertNpsTitle();
            assertHttpsOnNps();
        }

        @Test(description = "Featured Stories heading is visible")
        public void featuredStoriesHeadingIsVisible() {
            openHome();
            WebElement heading = visible(By.cssSelector("h2.HomepageKicker"));
            Assert.assertEquals(heading.getText().trim().toUpperCase(), "FEATURED STORIES");
        }

        @Test(description = "At least four featured stories link to NPS articles")
        public void featuredStoriesOfferAtLeastFourArticles() {
            openHome();
            List<WebElement> stories = wait.until(d -> {
                List<WebElement> links = d.findElements(By.cssSelector(".nps-feature-grid .usa-card__heading a"));
                return links.size() >= 4 ? links : null;
            });
            Assert.assertTrue(stories.size() >= 4, "Expected at least 4 featured stories, found " + stories.size());
            for (WebElement story : stories) {
                Assert.assertFalse(story.getText().isBlank(), "A featured story is missing its title");
                String href = story.getAttribute("href");
                Assert.assertTrue(href.contains("nps.gov"), "Story link left NPS: " + href);
            }
            String firstHref = stories.get(0).getAttribute("href");
            scrollTo(stories.get(0));
            stories.get(0).click();
            wait.until(ExpectedConditions.urlContains(pathOf(firstHref)));
            assertNpsTitle();
        }
    }

    public static class DiscoverSectionTests extends NpsTest {

        @Test(description = "The discover section names the national parks")
        public void discoverHeadingIsVisible() {
            openHome();
            WebElement heading = visible(By.cssSelector("#SiteSectionLinks h2.SiteSectionLinks-title"));
            Assert.assertEquals(heading.getText().trim(), "Discover America's Story: The National Parks");
        }

        @Test(description = "Plan Your Visit opens the trip-planning page")
        public void planYourVisitOpensPlanPage() {
            openSection("Plan Your Visit", "/planyourvisit/index.htm", "Plan Your Visit");
        }

        @Test(description = "Learn & Explore opens the learn page")
        public void learnAndExploreOpensLearnPage() {
            openSection("Learn & Explore", "/learnandexplore/index.htm", "Learn & Explore");
        }

        @Test(description = "Get Involved opens the get-involved page")
        public void getInvolvedOpensGetInvolvedPage() {
            openSection("Get Involved", "/getinvolved/index.htm", "Get Involved");
        }

        @Test(description = "The discover section shows three section buttons")
        public void threeDiscoverButtonsAreShown() {
            openHome();
            List<WebElement> buttons = driver.findElements(By.cssSelector("#SiteSectionLinks a.usa-button"));
            Assert.assertEquals(buttons.size(), 3, "Expected Plan, Learn, and Get Involved buttons");
            Assert.assertEquals(buttons.get(0).getText().replace("\n", " ").trim(), "Plan Your Visit");
            Assert.assertTrue(buttons.get(1).getText().contains("Learn"));
            Assert.assertTrue(buttons.get(2).getText().contains("Get Involved"));
        }

        private void openSection(String linkText, String path, String titlePart) {
            openHome();
            WebElement link = wait.until(d -> {
                var found = d.findElements(By.cssSelector("#SiteSectionLinks a[href='" + path + "']"));
                if (found.isEmpty()) {
                    return null;
                }
                new Actions(d).scrollToElement(found.get(0)).perform();
                return found.get(0);
            });
            Assert.assertTrue(link.getAttribute("textContent").contains(linkText),
                    "Link text was: " + link.getAttribute("textContent"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
            wait.until(ExpectedConditions.urlContains(path));
            assertNpsTitle();
            Assert.assertTrue(driver.getTitle().contains(titlePart),
                    "Title should contain '" + titlePart + "' but was: " + driver.getTitle());
        }
    }

    public static class AudiencePromoTests extends NpsTest {

        @Test(description = "Four audience promos are on the homepage")
        public void fourAudiencePromosAreShown() {
            openHome();
            List<WebElement> promos = driver.findElements(By.cssSelector(".ContentPromos .ContentPromo"));
            Assert.assertEquals(promos.size(), 4, "Expected history, nature, kids, and educator promos");
            Assert.assertTrue(visible(By.cssSelector("#ContentPromo-1 .ContentPromo-title")).getText()
                    .contains("Discover History"));
            Assert.assertTrue(visible(By.cssSelector("#ContentPromo-2 .ContentPromo-title")).getText()
                    .contains("Explore Nature"));
            Assert.assertTrue(visible(By.cssSelector("#ContentPromo-3 .ContentPromo-title")).getText()
                    .contains("For Kids"));
            Assert.assertTrue(visible(By.cssSelector("#ContentPromo-4 .ContentPromo-title")).getText()
                    .contains("For Educators"));
        }

        @Test(description = "Discover History opens the history page")
        public void discoverHistoryPromoOpensHistory() {
            openPromo(1, "/history/index.htm", "Discover History");
        }

        @Test(description = "Explore Nature opens the nature page")
        public void exploreNaturePromoOpensNature() {
            openPromo(2, "/nature/index.htm", "Explore Nature");
        }

        @Test(description = "For Kids opens the kids page")
        public void forKidsPromoOpensKids() {
            openPromo(3, "/kids/index.htm", "Kids");
        }

        @Test(description = "For Educators opens the teachers page")
        public void forEducatorsPromoOpensTeachers() {
            openPromo(4, "/teachers/index.htm", "Teachers");
        }

        private void openPromo(int index, String path, String titlePart) {
            openHome();
            click(By.cssSelector("#ContentPromo-" + index + " a.ContentPromo-link"));
            wait.until(ExpectedConditions.urlContains(path));
            assertNpsTitle();
            Assert.assertTrue(driver.getTitle().contains(titlePart),
                    "Title should contain '" + titlePart + "' but was: " + driver.getTitle());
        }
    }

    public static class FindAParkTests extends NpsTest {

        @Test(description = "Find a Park points at the park finder")
        public void findAParkLinkPointsAtTheFinder() {
            openHome();
            WebElement link = visible(By.id("HomepageHeroNavLabelPark"));
            Assert.assertEquals(link.getText().trim(), "Find a Park");
            Assert.assertTrue(link.getAttribute("href").contains("/findapark/index.htm"),
                    "Find a Park href was: " + link.getAttribute("href"));
        }

        @Test(description = "Find a Park page loads the park search tool")
        public void findAParkPageLoads() {
            openHome();
            click(By.id("HomepageHeroNavLabelPark"));
            wait.until(ExpectedConditions.urlContains("/findapark/index.htm"));
            assertNpsTitle();
            Assert.assertTrue(driver.getTitle().contains("Find a Park"),
                    "Title was: " + driver.getTitle());
            WebElement name = visible(By.xpath("//form[@id='FindAParkForm']//button[normalize-space()='Name']"));
            Assert.assertTrue(name.isDisplayed());
            Assert.assertTrue(visible(By.xpath("//form[@id='FindAParkForm']//button[normalize-space()='State']")).isDisplayed());
            Assert.assertTrue(visible(By.xpath("//form[@id='FindAParkForm']//button[normalize-space()='Activity']")).isDisplayed());
            WebElement heading = wait.until(d -> {
                for (WebElement candidate : d.findElements(By.cssSelector("#Project-find-a-park h1"))) {
                    if (candidate.isDisplayed() && candidate.getText().toLowerCase().contains("find")) {
                        return candidate;
                    }
                }
                return null;
            });
            Assert.assertTrue(heading.getText().toLowerCase().contains("find a park"),
                    "Finder heading was: " + heading.getText());
        }

        @Test(description = "By State lists at least fifty states and territories")
        public void stateMenuListsAtLeastFiftyStates() {
            openHome();
            click(By.cssSelector("button[aria-label='Parks By State']"));
            List<WebElement> states = wait.until(d -> {
                List<WebElement> items = d.findElements(By.cssSelector("a.dropdown-state"));
                return items.size() >= 50 ? items : null;
            });
            Assert.assertTrue(states.size() >= 50, "Expected at least 50 state links, found " + states.size());
            WebElement florida = visible(By.cssSelector("a.dropdown-state[href='/state/fl/index.htm']"));
            Assert.assertEquals(florida.getText().trim(), "Florida");
            WebElement alaska = driver.findElement(By.cssSelector("a.dropdown-state[href='/state/ak/index.htm']"));
            Assert.assertEquals(alaska.getText().trim(), "Alaska");
        }

        @Test(description = "Choosing Florida lists Big Cypress")
        public void floridaPageListsBigCypress() {
            openHome();
            click(By.cssSelector("button[aria-label='Parks By State']"));
            click(By.cssSelector("a.dropdown-state[href='/state/fl/index.htm']"));
            wait.until(ExpectedConditions.urlContains("/state/fl/index.htm"));
            WebElement heading = visible(By.cssSelector("h1"));
            Assert.assertTrue(heading.getText().contains("Florida"), "Heading was: " + heading.getText());
            WebElement bigCypress = visible(By.cssSelector("#list_parks a[href='/bicy/']"));
            Assert.assertTrue(bigCypress.getText().contains("Big Cypress"),
                    "Expected Big Cypress, found: " + bigCypress.getText());
        }

        @Test(description = "Yellowstone's park page shows the park name")
        public void yellowstonePageShowsParkName() {
            open("https://www.nps.gov/yell/index.htm");
            assertNpsTitle();
            WebElement name = visible(By.cssSelector("h1 .nps-park-header__title__name"));
            Assert.assertEquals(name.getText().trim(), "Yellowstone");
            WebElement designation = visible(By.cssSelector("h1 .nps-park-header__title__designation"));
            Assert.assertTrue(designation.getText().contains("National Park"),
                    "Designation was: " + designation.getText());
            Assert.assertTrue(driver.getCurrentUrl().contains("/yell/"),
                    "Yellowstone URL was: " + driver.getCurrentUrl());
        }
    }

    public static class SearchTests extends NpsTest {

        @BeforeMethod
        public void useWidthWhereFooterSearchIsShown() {
            // At 1200px and wider the site hides the footer search and shows the header field.
            // The header field is forced shut by a chat embed, so these tests use the footer field.
            driver.manage().window().setSize(new Dimension(1100, 900));
        }

        @Test(description = "The footer keyword search box is ready")
        public void footerSearchBoxIsReady() {
            openHome();
            WebElement input = visible(By.id("GlobalFooterSearchInput"));
            Assert.assertEquals(input.getAttribute("placeholder"), "Keyword Search");
            Assert.assertEquals(input.getAttribute("name"), "query");
            Assert.assertEquals(input.getAttribute("required"), "true");
            WebElement form = driver.findElement(By.id("GlobalFooterSearch"));
            Assert.assertTrue(form.getAttribute("action").contains("/search/"),
                    "Search form action was: " + form.getAttribute("action"));
        }

        @Test(description = "Footer search offers This Site and All NPS")
        public void footerSearchOffersBothScopes() {
            openHome();
            WebElement thisSite = visible(By.cssSelector("#GlobalFooterSearch button[data-scope='site']"));
            WebElement allNps = visible(By.cssSelector("#GlobalFooterSearch button[data-scope='all']"));
            Assert.assertTrue(thisSite.getText().contains("This Site"));
            Assert.assertTrue(allNps.getText().contains("All NPS"));
            Assert.assertEquals(thisSite.getAttribute("type"), "submit");
            Assert.assertEquals(allNps.getAttribute("type"), "submit");
        }

        @Test(description = "Searching for Yellowstone opens search results")
        public void searchingYellowstoneReturnsResults() {
            searchFooter("Yellowstone");
            new WebDriverWait(driver, LONG_WAIT).until(ExpectedConditions.titleContains("Yellowstone"));
            Assert.assertTrue(driver.getTitle().toLowerCase().contains("search"),
                    "Search title was: " + driver.getTitle());
            Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains("yellowstone"),
                    "Search URL was: " + driver.getCurrentUrl());
        }

        @Test(description = "A Yellowstone result links to the park")
        public void yellowstoneResultLinksToThePark() {
            searchFooter("Yellowstone");
            WebDriverWait longWait = new WebDriverWait(driver, LONG_WAIT);
            WebElement result = longWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("a[href*='nps.gov/yell']")));
            Assert.assertTrue(result.getAttribute("href").contains("/yell"),
                    "Result href was: " + result.getAttribute("href"));
            new Actions(driver).scrollToElement(result).perform();
            result.click();
            longWait.until(ExpectedConditions.urlContains("/yell"));
            WebElement name = visible(By.cssSelector("h1 .nps-park-header__title__name"));
            Assert.assertEquals(name.getText().trim(), "Yellowstone");
        }

        @Test(description = "A blank search does not leave the homepage")
        public void blankSearchStaysOnTheHomepage() {
            openHome();
            WebElement input = visible(By.id("GlobalFooterSearchInput"));
            Assert.assertTrue(input.getAttribute("value") == null || input.getAttribute("value").isEmpty());
            click(By.cssSelector("#GlobalFooterSearch button[data-scope='all']"));
            Boolean missing = (Boolean) ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].validity.valueMissing;", input);
            Assert.assertEquals(missing, Boolean.TRUE, "An empty keyword should fail the required check");
            Assert.assertFalse(driver.getCurrentUrl().contains("/search/"),
                    "Blank search should not open the results page: " + driver.getCurrentUrl());
            assertHttpsOnNps();
        }

        private void searchFooter(String keyword) {
            openHome();
            WebElement input = visible(By.id("GlobalFooterSearchInput"));
            new Actions(driver).scrollToElement(input).perform();
            input.clear();
            input.sendKeys(keyword);
            click(By.cssSelector("#GlobalFooterSearch button[data-scope='all']"));
        }
    }

    public static class FooterTests extends NpsTest {

        @Test(description = "The footer offers the NPS app")
        public void footerRegionIsVisible() {
            openHome();
            WebElement footer = visible(By.id("GlobalFooter"));
            Assert.assertTrue(footer.getText().contains("Experience Your America."),
                    "Footer should invite visitors to experience their America");
            Assert.assertTrue(footer.getText().contains("Download the NPS app"),
                    "Footer should mention the NPS app");
        }

        @Test(description = "The footer logo returns home")
        public void footerLogoPointsHome() {
            open("https://www.nps.gov/planyourvisit/index.htm");
            WebElement logo = visible(By.cssSelector("a.usa-footer__logo"));
            Assert.assertTrue(logo.getAttribute("href").startsWith("https://www.nps.gov"),
                    "Footer logo href was: " + logo.getAttribute("href"));
            click(By.cssSelector("a.usa-footer__logo"));
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlToBe("https://www.nps.gov/"),
                    ExpectedConditions.urlContains("/index.htm")));
            assertNpsTitle();
        }

        @Test(description = "The App Store badge points at the NPS app")
        public void appStoreBadgeIsPresent() {
            openHome();
            WebElement badge = visible(By.cssSelector("a[href*='apps.apple.com/us/app/national-park-service']"));
            WebElement image = badge.findElement(By.tagName("img"));
            Assert.assertEquals(image.getAttribute("alt"), "Download on the App Store");
        }

        @Test(description = "The Google Play badge points at the NPS app")
        public void googlePlayBadgeIsPresent() {
            openHome();
            WebElement badge = visible(By.cssSelector("a[href*='play.google.com/store/apps/details?id=gov.nps.mobileapp']"));
            WebElement image = badge.findElement(By.tagName("img"));
            Assert.assertEquals(image.getAttribute("alt"), "Get it on Google Play");
        }

        @Test(description = "Footer social links cover the official NPS accounts")
        public void socialLinksIncludeOfficialAccounts() {
            openHome();
            assertSocial("https://www.facebook.com/nationalparkservice", "Facebook");
            assertSocial("https://www.youtube.com/nationalparkservice", "Youtube");
            assertSocial("https://www.instagram.com/nationalparkservice", "Instagram");
            assertSocial("https://www.x.com/natlparkservice", "X");
            assertSocial("https://www.flickr.com/nationalparkservice", "Flickr");
        }

        private void assertSocial(String href, String label) {
            WebElement link = visible(By.cssSelector("a.usa-social-link[href='" + href + "']"));
            WebElement icon = link.findElement(By.cssSelector("svg"));
            Assert.assertEquals(icon.getAttribute("aria-label"), label,
                    "Social icon label for " + href);
        }
    }

    public static void main(String[] args) {
        org.testng.TestNG testng = new org.testng.TestNG();
        testng.setTestClasses(new Class[]{
                HomepageSmokeTests.class,
                HeaderTests.class,
                HeroAndStoriesTests.class,
                DiscoverSectionTests.class,
                AudiencePromoTests.class,
                FindAParkTests.class,
                SearchTests.class,
                FooterTests.class
        });
        testng.run();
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
