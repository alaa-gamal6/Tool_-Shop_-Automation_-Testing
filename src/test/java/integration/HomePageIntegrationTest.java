package integration;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class HomePageIntegrationTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void beforeClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);
    }

    @BeforeMethod
    public void beforeMethod() throws InterruptedException {
        driver.navigate().to("https://practicesoftwaretesting.com/");
        Thread.sleep(2000);
    }

    // IN-004: search for " Hammers" then sort by Name (Z-A)
    @Test
    public void testCase1() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='search-query']")).sendKeys(" Hammers");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        Assert.assertTrue(getProductNames().size() > 0, "Search returned no products");

        new Select(driver.findElement(By.cssSelector("[data-test='sort']"))).selectByValue("name,desc");
        Thread.sleep(2000);
        waitUntil(() -> isNamesSorted(getProductNames(), true));

        List<String> names = getProductNames();
        Assert.assertTrue(isNamesSorted(names, true), "Search results are not sorted Z-A: " + names);
    }

    // IN-005: selecting "Long Nose Plier" opens its details page
    @Test
    public void testCase2() throws InterruptedException {
        By cardName = By.xpath("//a[contains(@class,'card')]//*[@data-test='product-name']"
                + "[contains(normalize-space(.),'Long Nose Plier')]");
        WebElement name = wait.until(ExpectedConditions.elementToBeClickable(cardName));
        String expectedUrl = name.findElement(By.xpath("./ancestor::a[contains(@class,'card')]"))
                .getAttribute("href");

        name.click();
        Thread.sleep(1000);
        wait.until(ExpectedConditions.urlContains("/product/"));
        Assert.assertEquals(driver.getCurrentUrl(), expectedUrl);
    }

    // IN-010: sort by Price (Low - High), then search "Hammer"; sort must stay applied
    @Test
    public void testCase3() throws InterruptedException {
        new Select(driver.findElement(By.cssSelector("[data-test='sort']"))).selectByValue("price,asc");
        Thread.sleep(2000);

        driver.findElement(By.cssSelector("[data-test='search-query']")).sendKeys("Hammer");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        waitUntil(() -> allNamesContain("hammer"));

        List<String> names = getProductNames();
        Assert.assertTrue(allNamesContain("hammer"), "Results are not hammer products: " + names);

        List<Double> prices = getProductPrices();
        Assert.assertTrue(isPricesSorted(prices, false), "Prices are not sorted Low-High: " + prices);
    }

    @AfterMethod
    public void afterMethod() {
    }

    @AfterClass
    public void afterClass() {
        driver.quit();
    }

    // ---------- helpers ----------

    private List<String> getProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement e : driver.findElements(By.cssSelector("a.card [data-test='product-name']"))) {
            names.add(e.getText().trim());
        }
        return names;
    }

    private List<Double> getProductPrices() {
        List<Double> prices = new ArrayList<>();
        for (WebElement e : driver.findElements(By.cssSelector("a.card [data-test='product-price']"))) {
            prices.add(Double.parseDouble(e.getText().replace("$", "").replace(",", "").trim()));
        }
        return prices;
    }

    private boolean allNamesContain(String text) {
        List<String> names = getProductNames();
        if (names.isEmpty()) return false;
        for (String n : names) {
            if (!n.toLowerCase().contains(text.toLowerCase())) return false;
        }
        return true;
    }

    private boolean isNamesSorted(List<String> names, boolean descending) {
        for (int i = 0; i < names.size() - 1; i++) {
            int cmp = String.CASE_INSENSITIVE_ORDER.compare(names.get(i), names.get(i + 1));
            if (descending ? cmp < 0 : cmp > 0) return false;
        }
        return true;
    }

    private boolean isPricesSorted(List<Double> prices, boolean descending) {
        for (int i = 0; i < prices.size() - 1; i++) {
            int cmp = Double.compare(prices.get(i), prices.get(i + 1));
            if (descending ? cmp < 0 : cmp > 0) return false;
        }
        return true;
    }

    // waits for an Ajax update; if it never happens, the assertion after it reports the failure
    private void waitUntil(BooleanSupplier condition) {
        try {
            wait.until(d -> condition.getAsBoolean());
        } catch (TimeoutException ignored) {
        }
    }
}