package integration;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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

public class MyAccountIntegration {

    WebDriver driver;
    WebDriverWait wait;
    String testEmail;

    private void loginWithTestUser() {
        driver.navigate().to("https://practicesoftwaretesting.com/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[data-test='login-form'] input[data-test='email']"))).sendKeys(testEmail);
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='password']")).sendKeys("Alaa@123.");
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='login-submit']")).click();
        wait.until(ExpectedConditions.urlContains("/account"));
    }

    @BeforeClass
    public void beforeClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(8));

        testEmail = "alaa" + System.currentTimeMillis() + "@gmail.com";
        driver.navigate().to("https://practicesoftwaretesting.com/auth/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[data-test='register-form'] input[data-test='first-name']"))).sendKeys("alaa");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='last-name']")).sendKeys("gama");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='dob']")).sendKeys("2007-06-26");
        new Select(driver.findElement(By.cssSelector("form[data-test='register-form'] select[data-test='country']")))
                .selectByValue("EG");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='postal_code']")).sendKeys("1234");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='house_number']")).sendKeys("12");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='street']")).sendKeys("menoag");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='city']")).sendKeys("cairo");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='state']")).sendKeys("Giza");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='phone']")).sendKeys("0101234567");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='email']")).sendKeys(testEmail);
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='password']")).sendKeys("Alaa@123.");
        driver.findElement(By.cssSelector("form[data-test='register-form'] button[data-test='register-submit']")).click();
        wait.until(ExpectedConditions.urlContains("/auth/login"));
    }

    @BeforeMethod
    public void beforeMethod() throws InterruptedException {
        driver.navigate().to("https://practicesoftwaretesting.com/");
        Thread.sleep(1000);
    }

    @Test
    public void testCase1() throws InterruptedException {
        // Product Detail <-> Favorites Integration
        loginWithTestUser();
        driver.navigate().to("https://practicesoftwaretesting.com/");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("img[alt='Bolt Cutters']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='add-to-favorites']"))).click();
        Thread.sleep(1000);

        driver.navigate().to("https://practicesoftwaretesting.com/account/favorites");
        String favText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-favorites"))).getText();
        Assert.assertTrue(favText.contains("Bolt Cutters"),
                "Bolt Cutters should appear in Favorites after adding.");

        // Remove from Favorites and verify empty message returns
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-favorites .btn-danger"))).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("app-favorites"), "There are no favorites yet."));
    }

    @Test
    public void testCase2() throws InterruptedException {
        // Checkout <-> Invoices Integration
        loginWithTestUser();

        driver.navigate().to("https://practicesoftwaretesting.com/");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("img[alt='Combination Pliers']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='add-to-cart']"))).click();
        Thread.sleep(1000);

        driver.navigate().to("https://practicesoftwaretesting.com/checkout");
        String cartTotal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-cart td[data-test='cart-total']"))).getText().trim();
        driver.findElement(By.cssSelector("app-cart button[data-test='proceed-1']")).click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login button[data-test='proceed-2']"))).click();

        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-address select[data-test='country']")))).selectByValue("EG");
        driver.findElement(By.cssSelector("app-address input[data-test='postal_code']")).sendKeys("1234");
        driver.findElement(By.cssSelector("app-address input[data-test='house_number']")).sendKeys("12");
        driver.findElement(By.cssSelector("app-address input[data-test='street']")).clear();
        driver.findElement(By.cssSelector("app-address input[data-test='street']")).sendKeys("menoag");
        driver.findElement(By.cssSelector("app-address input[data-test='city']")).clear();
        driver.findElement(By.cssSelector("app-address input[data-test='city']")).sendKeys("cairo");
        driver.findElement(By.cssSelector("app-address input[data-test='state']")).clear();
        driver.findElement(By.cssSelector("app-address input[data-test='state']")).sendKeys("Giza");
        driver.findElement(By.cssSelector("app-address button[data-test='proceed-3']")).click();

        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment select[data-test='payment-method']")))).selectByValue("cash-on-delivery");
        driver.findElement(By.cssSelector("app-payment button[data-test='finish']")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("app-payment"), "Payment was successful"));

        // Verify invoice row in /account/invoices
        driver.navigate().to("https://practicesoftwaretesting.com/account/invoices");
        String firstRowText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-invoices table.table tbody tr"))).getText();
        Assert.assertTrue(firstRowText.contains("INV-"), "Invoice number should start with INV-.");
        Assert.assertTrue(firstRowText.contains(cartTotal), "Invoice total should match cart total: " + cartTotal);
    }

    @Test
    public void testCase3() throws InterruptedException {
        // Profile Update <-> Contact Greeting Integration
        loginWithTestUser();

        driver.navigate().to("https://practicesoftwaretesting.com/account/profile");
        WebElement firstNameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-profile input[data-test='first-name']")));
        firstNameInput.clear();
        firstNameInput.sendKeys("AlaaUpdated");

        WebElement phoneInput = driver.findElement(By.cssSelector("app-profile input[data-test='phone']"));
        phoneInput.clear();
        phoneInput.sendKeys("0109998887");

        driver.findElement(By.cssSelector("app-profile button[data-test='update-profile-submit']")).click();
        Thread.sleep(1000);

        driver.navigate().refresh();
        String savedName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-profile input[data-test='first-name']"))).getAttribute("value");
        Assert.assertEquals(savedName, "AlaaUpdated", "Updated first name did not persist after refresh.");

        // Check updated name reflects in Contact page greeting
        driver.navigate().to("https://practicesoftwaretesting.com/contact");
        String contactPageText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.container"))).getText();
        Assert.assertTrue(contactPageText.contains("AlaaUpdated"),
                "Contact page greeting should reflect updated profile first name.");
    }

    @Test(enabled = false)
    public void testCase4() throws InterruptedException {
        Thread.sleep(1000);
    }

    @Test(enabled = false)
    public void testCase5() throws InterruptedException {
        Thread.sleep(1000);
    }

    @AfterMethod
    public void afterMethod() {
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
    }

    @AfterClass
    public void afterClass() {
        driver.quit();
    }
}