package integration;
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
import java.util.List;

public class HomePageIntegrationTest {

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

    // IN-002: sort by price (High-low) + price range 10-150
    @Test
    public void in002_sortAndPriceRange() throws InterruptedException {
        new Select(driver.findElement(By.cssSelector("select[data-test='sort']"))).selectByValue("price,desc");
        Thread.sleep(2000);

        WebElement minHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-min"));
        WebElement maxHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-max"));
        for (int i = 0; i < 9; i++) {
            minHandle.sendKeys(Keys.ARROW_RIGHT); // 1 -> 10
        }
        for (int i = 0; i < 50; i++) {
            maxHandle.sendKeys(Keys.ARROW_RIGHT); // 100 -> 150
        }
        Thread.sleep(2500);
        Assert.assertEquals(minHandle.getAttribute("aria-valuenow"), "10", "Minimum should be 10");
        Assert.assertEquals(maxHandle.getAttribute("aria-valuenow"), "150", "Maximum should be 150");

        List<WebElement> priceEls = driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-price']"));
        Assert.assertTrue(priceEls.size() > 1, "Products should be displayed");
        double previous = Double.MAX_VALUE;
        for (WebElement p : priceEls) {
            double price = Double.parseDouble(p.getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(price >= 10 && price <= 150, "Price " + price + " is outside range 10-150");
            Assert.assertTrue(price <= previous, "Prices are not sorted High-Low: " + previous + " then " + price);
            previous = price;
        }
        Thread.sleep(1000);
    }

    // IN-003: search "pliers" + brand filter "ForgeFlex Tools"
    @Test
    public void in003_searchAndBrandFilter() throws InterruptedException {
        WebElement searchInput = driver.findElement(By.cssSelector("[data-test='search-query']"));
        searchInput.clear();
        searchInput.sendKeys("pliers");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        driver.findElement(By.cssSelector("[data-test='brand-01M98TKSYJAF0VX8S85XH1PKYW']")).click(); // ForgeFlex Tools
        Thread.sleep(2000);

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Products matching the search and brand filter should exist");
        List<String> hrefs = new ArrayList<String>();
        for (WebElement c : cards) {
            String name = c.findElement(By.cssSelector("[data-test='product-name']")).getText().trim();
            Assert.assertTrue(name.toLowerCase().contains("plier"), "'" + name + "' does not match the search term 'pliers'");
            hrefs.add(c.getAttribute("href"));
        }
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            Assert.assertTrue(driver.findElement(By.cssSelector("span[aria-label='brand']")).getText().contains("ForgeFlex"),
                    "Product " + href + " is not a ForgeFlex Tools product");
        }
        Thread.sleep(1000);
    }

    // IN-004: search "Hammers" then sort by Name (Z-A); only the search results are sorted
    @Test
    public void in004_searchAndSort() throws InterruptedException {
        WebElement searchInput = driver.findElement(By.cssSelector("[data-test='search-query']"));
        searchInput.clear();
        searchInput.sendKeys("Hammers");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        new Select(driver.findElement(By.cssSelector("select[data-test='sort']"))).selectByValue("name,desc");
        Thread.sleep(2000);

        List<WebElement> names = driver.findElements(By.cssSelector("a.card[data-test^='product-'] [data-test='product-name']"));
        Assert.assertTrue(names.size() > 0, "Products matching the search term should exist");
        String previous = null;
        for (WebElement n : names) {
            String name = n.getText().trim();
            Assert.assertTrue(name.toLowerCase().contains("hammer"), "'" + name + "' is not a search result for 'Hammers'");
            if (previous != null) {
                Assert.assertTrue(previous.compareToIgnoreCase(name) >= 0, "Name (Z - A) is not ordered: '" + previous + "' then '" + name + "'");
            }
            previous = name;
        }
        Thread.sleep(1000);
    }

    // IN-005: selecting "Long Nose Pliers" opens its detail page
    @Test
    public void in005_homeAndProductDetails() throws InterruptedException {
        driver.findElement(By.cssSelector("a.card[data-test='product-01M98TKTC65TSJ98P3PADZNHNZ']")).click();
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("/product/01M98TKTC65TSJ98P3PADZNHNZ"),
                "Long Nose Pliers detail page should open but URL is " + driver.getCurrentUrl());
        Assert.assertEquals(driver.findElement(By.cssSelector("h1[data-test='product-name']")).getText().trim(), "Long Nose Pliers");
        Thread.sleep(1000);
    }

    // IN-006: category "Hammer" + sort Price (High - Low)
    @Test
    public void in006_sortWithCategoryFilter() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='category-01M98TKTA7R5R7Q3JEX6JMBYTB']")).click(); // Hammer
        Thread.sleep(2000);
        new Select(driver.findElement(By.cssSelector("select[data-test='sort']"))).selectByValue("price,desc");
        Thread.sleep(2000);

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Hammer products should be displayed");
        List<String> hrefs = new ArrayList<String>();
        double previous = Double.MAX_VALUE;
        for (WebElement c : cards) {
            double price = Double.parseDouble(c.findElement(By.cssSelector("[data-test='product-price']"))
                    .getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(price <= previous, "Prices are not sorted High-Low: " + previous + " then " + price);
            previous = price;
            hrefs.add(c.getAttribute("href"));
        }
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            Assert.assertEquals(driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim(), "Hammer",
                    "Product " + href + " is not a Hammer");
        }
        Thread.sleep(1000);
    }

    // IN-007: category "Pliers" + brand "ForgeFlex Tools" + price range 1-50
    @Test
    public void in007_priceRangeWithCategoryAndBrand() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='category-01M98TKTA7R5R7Q3JEX6JMBYTF']")).click(); // Pliers
        Thread.sleep(2000);
        driver.findElement(By.cssSelector("[data-test='brand-01M98TKSYJAF0VX8S85XH1PKYW']")).click(); // ForgeFlex Tools
        Thread.sleep(2000);

        WebElement maxHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-max"));
        for (int i = 0; i < 50; i++) {
            maxHandle.sendKeys(Keys.ARROW_LEFT); // 100 -> 50
        }
        Thread.sleep(2500);
        Assert.assertEquals(driver.findElement(By.cssSelector("span.ngx-slider-pointer-min")).getAttribute("aria-valuenow"), "1");
        Assert.assertEquals(maxHandle.getAttribute("aria-valuenow"), "50");

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Pliers products of ForgeFlex Tools between $1 and $50 should be displayed");
        List<String> hrefs = new ArrayList<String>();
        for (WebElement c : cards) {
            double price = Double.parseDouble(c.findElement(By.cssSelector("[data-test='product-price']"))
                    .getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(price >= 1 && price <= 50, "Price " + price + " is outside range 1-50");
            hrefs.add(c.getAttribute("href"));
        }
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            Assert.assertEquals(driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim(), "Pliers",
                    "Product " + href + " is not a Pliers product");
            Assert.assertTrue(driver.findElement(By.cssSelector("span[aria-label='brand']")).getText().contains("ForgeFlex"),
                    "Product " + href + " is not a ForgeFlex Tools product");
        }
        Thread.sleep(1000);
    }

    // IN-008: search "Hammer" + price range maximum 12
    @Test
    public void in008_priceRangeWithSearch() throws InterruptedException {
        WebElement searchInput = driver.findElement(By.cssSelector("[data-test='search-query']"));
        searchInput.clear();
        searchInput.sendKeys("Hammer");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);

        WebElement maxHandle = driver.findElement(By.cssSelector("span.ngx-slider-pointer-max"));
        for (int i = 0; i < 88; i++) {
            maxHandle.sendKeys(Keys.ARROW_LEFT); // 100 -> 12
        }
        Thread.sleep(2500);
        Assert.assertEquals(maxHandle.getAttribute("aria-valuenow"), "12", "Maximum should be 12");

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Hammer products with a price of $12 or less should be displayed");
        for (WebElement c : cards) {
            String name = c.findElement(By.cssSelector("[data-test='product-name']")).getText().trim();
            double price = Double.parseDouble(c.findElement(By.cssSelector("[data-test='product-price']"))
                    .getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(name.toLowerCase().contains("hammer"), "'" + name + "' is not a search result for 'Hammer'");
            Assert.assertTrue(price <= 12, "Price " + price + " is above the maximum of 12");
        }
        Thread.sleep(1000);
    }

    // IN-009: category "Hammer" + search "Claw"
    @Test
    public void in009_searchWithCategoryFilter() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='category-01M98TKTA7R5R7Q3JEX6JMBYTB']")).click(); // Hammer
        Thread.sleep(2000);
        WebElement searchInput = driver.findElement(By.cssSelector("[data-test='search-query']"));
        searchInput.clear();
        searchInput.sendKeys("Claw");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Hammer products containing 'Claw' should be displayed");
        List<String> hrefs = new ArrayList<String>();
        for (WebElement c : cards) {
            String name = c.findElement(By.cssSelector("[data-test='product-name']")).getText().trim();
            Assert.assertTrue(name.toLowerCase().contains("claw"), "'" + name + "' does not contain 'Claw'");
            hrefs.add(c.getAttribute("href"));
        }
        for (String href : hrefs) {
            driver.navigate().to(href);
            Thread.sleep(1500);
            Assert.assertEquals(driver.findElement(By.cssSelector("span[aria-label='category']")).getText().trim(), "Hammer",
                    "Product " + href + " is not a Hammer");
        }
        Thread.sleep(1000);
    }

    // IN-010: sort Price (Low - High) + search "Hammer"
    @Test
    public void in010_searchWithSort() throws InterruptedException {
        new Select(driver.findElement(By.cssSelector("select[data-test='sort']"))).selectByValue("price,asc");
        Thread.sleep(2000);
        WebElement searchInput = driver.findElement(By.cssSelector("[data-test='search-query']"));
        searchInput.clear();
        searchInput.sendKeys("Hammer");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);

        List<WebElement> cards = driver.findElements(By.cssSelector("a.card[data-test^='product-']"));
        Assert.assertTrue(cards.size() > 0, "Search results should be displayed");
        double previous = 0;
        for (WebElement c : cards) {
            String name = c.findElement(By.cssSelector("[data-test='product-name']")).getText().trim();
            double price = Double.parseDouble(c.findElement(By.cssSelector("[data-test='product-price']"))
                    .getText().replace("$", "").replace(",", "").trim());
            Assert.assertTrue(name.toLowerCase().contains("hammer"), "'" + name + "' is not a search result for 'Hammer'");
            Assert.assertTrue(price >= previous, "Prices are not sorted Low-High: " + previous + " then " + price);
            previous = price;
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
