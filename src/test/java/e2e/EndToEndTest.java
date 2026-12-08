package e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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
import java.util.List;

public class EndToEndTest {

    static final String HOME = "https://practicesoftwaretesting.com/";

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void beforeClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeMethod
    public void beforeMethod() throws InterruptedException {
        driver.navigate().to(HOME);
        // clean state before every test: logged out and empty cart
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.navigate().to(HOME);
        Thread.sleep(2000);
    }

    // E2E-1 (guest): search for a product -> open its details -> add to cart -> open the cart
    @Test
    public void testCase1() throws InterruptedException {
        search("Combination Pliers");

        String cardPrice = openProductFromList("Combination Pliers");
        assertProductDetails("Combination Pliers", cardPrice);

        addToCart();
        waitForCartBadge("1");

        openCart();
    }

    // E2E-2 (registered user): register -> login -> add two different products -> open the cart
    @Test
    public void testCase2() throws InterruptedException {
        String email = "alaa" + System.currentTimeMillis() + "@gmail.com";
        registerAndLogin(email, "Alaa@123");

        driver.navigate().to(HOME);
        Thread.sleep(2000);

        String firstPrice = openProductFromList("Combination Pliers");
        assertProductDetails("Combination Pliers", firstPrice);
        addToCart();
        waitForCartBadge("1");

        driver.navigate().back();
        Thread.sleep(2000);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("a.card")));

        String secondPrice = openProductFromList("Long Nose Plier");
        assertProductDetails("Long Nose Plier", secondPrice);
        addToCart();
        waitForCartBadge("2");

        openCart();
    }

    // E2E-3 (guest): sort by price (low-high) -> search "Hammer" -> open the first result
    // -> set quantity 3 -> add to cart -> open the cart
    @Test
    public void testCase3() throws InterruptedException {
        new Select(driver.findElement(By.cssSelector("[data-test='sort']"))).selectByValue("price,asc");
        Thread.sleep(2000);

        search("Hammer");
        try {
            wait.until(d -> allNamesContain("hammer"));
        } catch (TimeoutException ignored) {
        }
        Assert.assertTrue(allNamesContain("hammer"), "Search results are not hammer products");

        WebElement firstCard = driver.findElements(By.cssSelector("a.card")).get(0);
        String cardName = firstCard.findElement(By.cssSelector("[data-test='product-name']")).getText().trim();
        String cardPrice = firstCard.findElement(By.cssSelector("[data-test='product-price']"))
                .getText().replace("$", "").trim();
        firstCard.click();
        Thread.sleep(1000);
        wait.until(ExpectedConditions.urlContains("/product/"));
        assertProductDetails(cardName, cardPrice);

        WebElement quantity = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='quantity']")));
        quantity.clear();
        quantity.sendKeys("3");
        Assert.assertEquals(quantity.getAttribute("value"), "3");

        addToCart();
        waitForCartBadge("3");

        openCart();
    }

    @AfterMethod
    public void afterMethod() {
    }

    @AfterClass
    public void afterClass() {
        driver.quit();
    }

    // ---------- helpers ----------

    private void search(String text) throws InterruptedException {
        WebElement field = driver.findElement(By.cssSelector("[data-test='search-query']"));
        field.clear();
        field.sendKeys(text);
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
    }

    private By cardNameLocator(String productName) {
        return By.xpath("//a[contains(@class,'card')]//*[@data-test='product-name']"
                + "[contains(normalize-space(.),'" + productName + "')]");
    }

    // clicks the product card and returns the price shown on the card (without "$")
    private String openProductFromList(String productName) throws InterruptedException {
        WebElement name = wait.until(ExpectedConditions.elementToBeClickable(cardNameLocator(productName)));
        WebElement card = name.findElement(By.xpath("./ancestor::a[contains(@class,'card')]"));
        String cardPrice = card.findElement(By.cssSelector("[data-test='product-price']"))
                .getText().replace("$", "").trim();
        name.click();
        Thread.sleep(1000);
        wait.until(ExpectedConditions.urlContains("/product/"));
        return cardPrice;
    }

    private void assertProductDetails(String expectedName, String expectedPrice) {
        WebElement name = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='product-name']")));
        Assert.assertTrue(name.getText().contains(expectedName),
                "Wrong product page: " + name.getText());
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-test='unit-price']")).getText().trim(),
                expectedPrice, "Price on the product page differs from the price on the card");
    }

    private void addToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='add-to-cart']"))).click();
    }

    private void waitForCartBadge(String expected) {
        wait.until(ExpectedConditions.textToBe(By.cssSelector("[data-test='cart-quantity']"), expected));
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-test='cart-quantity']")).getText().trim(),
                expected);
    }

    private void openCart() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        Thread.sleep(1000);
        wait.until(ExpectedConditions.urlContains("/checkout"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/checkout"));
    }

    private boolean allNamesContain(String text) {
        List<WebElement> names = driver.findElements(By.cssSelector("a.card [data-test='product-name']"));
        if (names.isEmpty()) return false;
        for (WebElement n : names) {
            if (!n.getText().toLowerCase().contains(text.toLowerCase())) return false;
        }
        return true;
    }

    private void registerAndLogin(String email, String password) throws InterruptedException {
        driver.navigate().to(HOME + "auth/register");
        Thread.sleep(2000);

        driver.findElement(By.cssSelector("[data-test='first-name']")).sendKeys("alaa");
        driver.findElement(By.cssSelector("[data-test='last-name']")).sendKeys("gamal");
        driver.findElement(By.cssSelector("[data-test='dob']")).sendKeys("2007-06-26");
        new Select(driver.findElement(By.cssSelector("[data-test='country']"))).selectByVisibleText("Egypt");
        driver.findElement(By.cssSelector("[data-test='postal_code']")).sendKeys("1234");
        driver.findElement(By.cssSelector("[data-test='house_number']")).sendKeys("12");

        // street, city and state are sometimes filled automatically and sometimes not
        waitForAutoFill();
        fillIfEmpty(By.cssSelector("[data-test='street']"), "menoag");
        fillIfEmpty(By.cssSelector("[data-test='city']"), "cairo");
        fillIfEmpty(By.cssSelector("[data-test='state']"), "Giza");

        driver.findElement(By.cssSelector("[data-test='phone']")).sendKeys("0101234567");
        driver.findElement(By.cssSelector("[data-test='email']")).sendKeys(email);
        driver.findElement(By.cssSelector("[data-test='password']")).sendKeys(password);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='register-submit']"))).click();
        Thread.sleep(2000);

        wait.until(ExpectedConditions.urlContains("/auth/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='email']")))
                .sendKeys(email);
        driver.findElement(By.cssSelector("[data-test='password']")).sendKeys(password);
        driver.findElement(By.cssSelector("[data-test='login-submit']")).click();
        Thread.sleep(2000);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
    }

    private void waitForAutoFill() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4)).until(d ->
                    hasValue(d.findElement(By.cssSelector("[data-test='street']")))
                            && hasValue(d.findElement(By.cssSelector("[data-test='city']")))
                            && hasValue(d.findElement(By.cssSelector("[data-test='state']"))));
        } catch (TimeoutException ignored) {
        }
    }

    private boolean hasValue(WebElement field) {
        String value = field.getAttribute("value");
        return value != null && !value.trim().isEmpty();
    }

    private void fillIfEmpty(By locator, String value) {
        WebElement field = driver.findElement(locator);
        if (!hasValue(field)) {
            field.sendKeys(value);
        }
    }
}