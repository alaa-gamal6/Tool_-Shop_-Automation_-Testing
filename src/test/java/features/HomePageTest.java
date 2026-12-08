package features;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HomePageTest {

    WebDriver driver;

    @BeforeClass
    public void beforeClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @BeforeMethod
    public void beforeMethod() throws InterruptedException {
        driver.navigate().to("https://practicesoftwaretesting.com/");
        Thread.sleep(2000);
    }

    // TC-001: verify that Categories exists in the navigation bar (at the top of the page)
    @Test
    public void testCase1() throws InterruptedException {
        WebElement categories = driver.findElement(By.cssSelector("nav.navbar [data-test='nav-categories']"));
        Assert.assertTrue(categories.isDisplayed(), "Categories must be displayed in the navigation bar");
        Assert.assertEquals(categories.getText().trim(), "Categories");
        Assert.assertTrue(categories.getLocation().getY() < 250,
                "Navigation bar must be at the top of the page but Categories is at y=" + categories.getLocation().getY());
        Thread.sleep(1000);
    }

    // TC-002: verify that products are classified according to the selected option (Hand Tools)
    @Test
    public void testCase2() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='nav-categories']")).click();
        Thread.sleep(1000);
        Assert.assertTrue(driver.findElement(By.cssSelector("ul[aria-label='nav-categories']")).isDisplayed(),
                "Categories dropdown list should be displayed");

        driver.findElement(By.cssSelector("[data-test='nav-hand-tools']")).click();
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("/category/hand-tools"),
                "User should be moved to the Hand Tools category page");

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Hand Tools products should be displayed");

        List<String> hrefs = new ArrayList<String>();
        for (WebElement c : cards) {
            hrefs.add(c.getAttribute("href"));
        }
        List<String> handToolTypes = Arrays.asList("Hammer", "Hand Saw", "Wrench", "Screwdriver", "Pliers", "Chisels", "Measures");
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            String category = driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim();
            Assert.assertTrue(handToolTypes.contains(category),
                    "Product " + href + " has category '" + category + "' which is not a Hand Tools category");
        }
        Thread.sleep(1000);
    }

    // TC-002: verify search with an existing product name ("Combination Pliers")
    @Test
    public void testCase3() throws InterruptedException {
        WebElement searchInput = driver.findElement(By.cssSelector("[data-test='search-query']"));
        searchInput.clear();
        searchInput.sendKeys("Combination Pliers");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);

        List<WebElement> names = driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-name']"));
        Assert.assertTrue(names.size() > 0, "Searching for an existing product must return results");
        boolean exactMatch = false;
        for (WebElement n : names) {
            String text = n.getText().trim();
            Assert.assertTrue(text.toLowerCase().contains("combination pliers"),
                    "Result '" + text + "' does not match the searched name");
            if (text.equals("Combination Pliers")) {
                exactMatch = true;
            }
        }
        Assert.assertTrue(exactMatch, "Product 'Combination Pliers' should be displayed in the results");
        Thread.sleep(1000);
    }

    // TC-003: verify that related products are chosen correctly for "Combination Pliers"
    @Test
    public void testCase4() throws InterruptedException {
        driver.findElement(By.cssSelector("a.card[data-test='product-01M98TKTBJ9897B82SN09HCP5X']")).click();
        Thread.sleep(2000);

        String selectedName = driver.findElement(By.cssSelector("h1[data-test='product-name']")).getText().trim();
        Assert.assertEquals(selectedName, "Combination Pliers");
        String selectedCategory = driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim();

        Assert.assertTrue(driver.findElement(By.xpath("//h2[normalize-space()='Related products']")).isDisplayed(),
                "Related products section should be displayed");
        List<WebElement> related = driver.findElements(By.cssSelector("app-detail a.card"));
        Assert.assertTrue(related.size() > 0, "Related products should be displayed");

        List<String> hrefs = new ArrayList<String>();
        for (WebElement r : related) {
            String name = r.findElement(By.cssSelector(".card-title")).getText().trim();
            Assert.assertNotEquals(name, selectedName, "The selected product must not be listed as its own related product");
            hrefs.add(r.getAttribute("href"));
        }
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            String category = driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim();
            Assert.assertEquals(category, selectedCategory,
                    "Related product " + href + " does not match the selected product's category");
        }
        Thread.sleep(1000);
    }

    // TC-004: verify that the "add to favourites" button functions correctly
    @Test
    public void testCase5() throws InterruptedException {
        driver.findElement(By.cssSelector("a.card[data-test='product-01M98TKTBJ9897B82SN09HCP5X']")).click();
        Thread.sleep(2000);
        driver.findElement(By.cssSelector("[data-test='add-to-favorites']")).click();
        Thread.sleep(2000);

        StringBuilder message = new StringBuilder();
        for (WebElement m : driver.findElements(By.cssSelector("[role='alert'], .alert, .toast"))) {
            message.append(m.getText()).append(" ");
        }
        Assert.assertTrue(message.toString().toLowerCase().contains("added to your favo"),
                "Confirmation message 'product added to your favourites list' should appear but was: " + message);
        Thread.sleep(1000);
    }

    // TC-004: verify that clicking the compare icon works correctly (user moves to Comparison page)
    @Test
    public void testCase6() throws InterruptedException {
        driver.findElement(By.cssSelector("a.card[data-test^='product-'] [data-test='compare-btn']")).click();
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains("compar"),
                "User should move to the Comparison page but URL is " + driver.getCurrentUrl());
        Thread.sleep(1000);
    }

    // TC-005: verify the search section exists in the home page
    @Test
    public void testCase7() throws InterruptedException {
        WebElement title = driver.findElement(By.xpath("//h4[contains(@class,'grid-title')][normalize-space()='Search']"));
        Assert.assertTrue(title.isDisplayed(), "Search section title should be displayed");

        WebElement input = driver.findElement(By.cssSelector("[data-test='search-query']"));
        Assert.assertTrue(input.isDisplayed() && input.isEnabled(), "Search input should be displayed and enabled");
        Assert.assertEquals(input.getAttribute("placeholder"), "Search");

        WebElement submit = driver.findElement(By.cssSelector("[data-test='search-submit']"));
        WebElement reset = driver.findElement(By.cssSelector("[data-test='search-reset']"));
        Assert.assertTrue(submit.isDisplayed() && submit.isEnabled(), "Search button should be displayed and enabled");
        Assert.assertTrue(reset.isDisplayed() && reset.isEnabled(), "Reset (X) button should be displayed and enabled");
        Thread.sleep(1000);
    }

    // TC-005: verify the price range can be adjusted (10-50, then 20-100) and products update
    @Test
    public void testCase8() throws InterruptedException {
        WebElement minHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-min"));
        WebElement maxHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-max"));

        for (int i = 0; i < 9; i++) {
            minHandle.sendKeys(Keys.ARROW_RIGHT); // 1 -> 10
        }
        for (int i = 0; i < 50; i++) {
            maxHandle.sendKeys(Keys.ARROW_LEFT); // 100 -> 50
        }
        Thread.sleep(2500);
        Assert.assertEquals(minHandle.getAttribute("aria-valuenow"), "10", "Minimum should be 10");
        Assert.assertEquals(maxHandle.getAttribute("aria-valuenow"), "50", "Maximum should be 50");

        List<WebElement> priceEls = driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-price']"));
        Assert.assertTrue(priceEls.size() > 0, "Products should be displayed for range 10-50");
        for (WebElement p : priceEls) {
            double price = Double.parseDouble(p.getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(price >= 10 && price <= 50, "Price " + price + " is outside range 10-50");
        }
        List<String> firstRange = new ArrayList<String>();
        for (WebElement n : driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-name']"))) {
            firstRange.add(n.getText().trim());
        }

        minHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-min"));
        maxHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-max"));
        for (int i = 0; i < 10; i++) {
            minHandle.sendKeys(Keys.ARROW_RIGHT); // 10 -> 20
        }
        for (int i = 0; i < 50; i++) {
            maxHandle.sendKeys(Keys.ARROW_RIGHT); // 50 -> 100
        }
        Thread.sleep(2500);
        Assert.assertEquals(minHandle.getAttribute("aria-valuenow"), "20", "Minimum should be 20");
        Assert.assertEquals(maxHandle.getAttribute("aria-valuenow"), "100", "Maximum should be 100");

        priceEls = driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-price']"));
        Assert.assertTrue(priceEls.size() > 0, "Products should be displayed for range 20-100");
        for (WebElement p : priceEls) {
            double price = Double.parseDouble(p.getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(price >= 20 && price <= 100, "Price " + price + " is outside range 20-100");
        }
        List<String> secondRange = new ArrayList<String>();
        for (WebElement n : driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-name']"))) {
            secondRange.add(n.getText().trim());
        }
        Assert.assertNotEquals(secondRange, firstRange, "Displayed products should be updated after changing the range");
        Thread.sleep(1000);
    }

    // TC-008: verify changing the sort option (CO2 rating E-A, then Name A-Z)
    @Test
    public void testCase9() throws InterruptedException {
        Select sort = new Select(driver.findElement(By.cssSelector("select[data-test='sort']")));
        sort.selectByValue("co2_rating,desc");
        Thread.sleep(2000);

        List<String> letters = new ArrayList<String>();
        for (WebElement l : driver.findElements(By.cssSelector(
                "a.card[data-test^='product-'] [data-test='co2-rating-badge'] .co2-letter.active"))) {
            letters.add(l.getText().trim());
        }
        Assert.assertTrue(letters.size() > 1, "Products should be displayed after sorting by CO2 rating");
        for (int i = 1; i < letters.size(); i++) {
            Assert.assertTrue(letters.get(i - 1).charAt(0) >= letters.get(i).charAt(0),
                    "CO2 Rating (E - A) is not in order: " + letters.get(i - 1) + " then " + letters.get(i));
        }
        List<String> byCo2 = new ArrayList<String>();
        for (WebElement n : driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-name']"))) {
            byCo2.add(n.getText().trim());
        }

        sort = new Select(driver.findElement(By.cssSelector("select[data-test='sort']")));
        sort.selectByValue("name,asc");
        Thread.sleep(2000);
        Assert.assertEquals(sort.getFirstSelectedOption().getText().trim(), "Name (A - Z)");

        List<String> byName = new ArrayList<String>();
        for (WebElement n : driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-name']"))) {
            byName.add(n.getText().trim());
        }
        Assert.assertNotEquals(byName, byCo2, "Displayed products should be updated after changing the sort option");
        for (int i = 1; i < byName.size(); i++) {
            Assert.assertTrue(byName.get(i - 1).compareToIgnoreCase(byName.get(i)) <= 0,
                    "Name (A - Z) is not ordered: '" + byName.get(i - 1) + "' then '" + byName.get(i) + "'");
        }
        Thread.sleep(1000);
    }

    // TC-012: verify selecting Category (Hammer under Hand Tools), sustainability and brand filters together
    @Test
    public void testCase10() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='category-01M98TKTA7R5R7Q3JEX6JMBYTB']")).click(); // Hammer
        Thread.sleep(2000);
        driver.findElement(By.cssSelector("[data-test='eco-friendly-filter']")).click();
        Thread.sleep(2000);
        driver.findElement(By.cssSelector("[data-test='brand-01M98TKSYJAF0VX8S85XH1PKYW']")).click(); // ForgeFlex Tools
        Thread.sleep(2000);

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Eco-friendly ForgeFlex Hammers should be displayed");

        List<String> hrefs = new ArrayList<String>();
        for (WebElement c : cards) {
            hrefs.add(c.getAttribute("href"));
        }
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            Assert.assertEquals(driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim(), "Hammer",
                    "Product " + href + " is not a Hammer");
            Assert.assertTrue(driver.findElement(By.cssSelector("span[aria-label='brand']")).getText().contains("ForgeFlex"),
                    "Product " + href + " is not a ForgeFlex product");
            Assert.assertFalse(driver.findElements(By.cssSelector("h1[data-test='product-name'] .eco-badge")).isEmpty(),
                    "Product " + href + " is not eco-friendly");
        }
        Thread.sleep(1000);
    }

    @AfterMethod
    public void afterMethod() {
    }

    @AfterClass
    public void afterClass() {
        driver.quit();
    }
}
