package features;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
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

public class MyAccountTest {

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

        // Register one fresh account once for all tests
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
    public void testCase1() {
        loginWithTestUser();

        String title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-overview h1[data-test='page-title']"))).getText().trim();
        String welcomeText = driver.findElement(By.cssSelector("app-overview p")).getText().trim();
        Assert.assertEquals(title, "My account", "Page title mismatch.");
        Assert.assertEquals(welcomeText, "Here you can manage your profile, favorites and orders.",
                "Welcome text mismatch.");

        Assert.assertTrue(driver.findElement(By.cssSelector("a[data-test='nav-favorites']")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.cssSelector("a[data-test='nav-profile']")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.cssSelector("a[data-test='nav-invoices']")).isDisplayed());
        Assert.assertTrue(driver.findElement(By.cssSelector("a[data-test='nav-messages']")).isDisplayed());
    }

    @Test
    public void testCase2() {
        loginWithTestUser();

        // Favorites
        driver.findElement(By.cssSelector("a[data-test='nav-favorites']")).click();
        wait.until(ExpectedConditions.urlContains("/account/favorites"));
        Assert.assertEquals(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-favorites h1[data-test='page-title']"))).getText().trim(), "Favorites");

        // Profile
        driver.navigate().to("https://practicesoftwaretesting.com/account");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[data-test='nav-profile']"))).click();
        wait.until(ExpectedConditions.urlContains("/account/profile"));
        Assert.assertEquals(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-profile h1[data-test='page-title']"))).getText().trim(), "Profile");

        // Invoices
        driver.navigate().to("https://practicesoftwaretesting.com/account");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[data-test='nav-invoices']"))).click();
        wait.until(ExpectedConditions.urlContains("/account/invoices"));
        Assert.assertEquals(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-invoices h1[data-test='page-title']"))).getText().trim(), "Invoices");

        // Messages
        driver.navigate().to("https://practicesoftwaretesting.com/account");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[data-test='nav-messages']"))).click();
        wait.until(ExpectedConditions.urlContains("/account/messages"));
        Assert.assertEquals(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-messages h1[data-test='page-title']"))).getText().trim(), "Messages");
    }

    @Test
    public void testCase3() {
        loginWithTestUser();

        driver.navigate().to("https://practicesoftwaretesting.com/account/favorites");
        String bodyText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-favorites"))).getText();

        Assert.assertTrue(bodyText.contains("There are no favorites yet. In order to add favorites, please go to the product listing and mark some products as your favorite."),
                "Expected empty favorites message, got: " + bodyText);
    }

    @Test
    public void testCase4() {
        loginWithTestUser();

        driver.navigate().to("https://practicesoftwaretesting.com/account/messages");
        String messagesText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-messages"))).getText();

        Assert.assertTrue(messagesText.contains("There are no messages yet."),
                "Expected empty messages text, got: " + messagesText);

        driver.findElement(By.cssSelector("app-messages a#contact-link")).click();
        wait.until(ExpectedConditions.urlContains("/contact"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/contact"),
                "Clicking contact form link did not navigate to /contact.");
    }
     @Test
    public void testCase5() {
        // Ensure signed out and verify protected pages redirect to /auth/login
        driver.navigate().to("https://practicesoftwaretesting.com/account");
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Signed-out user was not redirected from /account to /auth/login.");

        driver.navigate().to("https://practicesoftwaretesting.com/account/favorites");
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Signed-out user was not redirected from /account/favorites to /auth/login.");

        driver.navigate().to("https://practicesoftwaretesting.com/account/invoices");
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "Signed-out user was not redirected from /account/invoices to /auth/login.");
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