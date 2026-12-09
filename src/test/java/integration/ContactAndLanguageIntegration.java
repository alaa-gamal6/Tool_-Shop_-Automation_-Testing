package integration;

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

public class ContactAndLanguageIntegration {

    WebDriver driver;
    WebDriverWait wait;

    private String registerAndLoginFreshUser() {
        String uniqueEmail = "alaa" + System.currentTimeMillis() + "@gmail.com";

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
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='email']")).sendKeys(uniqueEmail);
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='password']")).sendKeys("Alaa@123.");
        driver.findElement(By.cssSelector("form[data-test='register-form'] button[data-test='register-submit']")).click();

        wait.until(ExpectedConditions.urlContains("/auth/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[data-test='login-form'] input[data-test='email']"))).sendKeys(uniqueEmail);
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='password']")).sendKeys("Alaa@123.");
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='login-submit']")).click();

        wait.until(ExpectedConditions.urlContains("/account"));
        return uniqueEmail;
    }

    @BeforeClass
    public void beforeClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeMethod
    public void beforeMethod() throws InterruptedException {
        driver.navigate().to("https://practicesoftwaretesting.com/contact");
        Thread.sleep(2000);
    }

    @Test
    public void testCase1() throws InterruptedException {
        // Select FR and refresh the page
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='language-select']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("ul#dropdown-animated a[data-test='lang-fr']"))).click();
        Thread.sleep(800);
        String frContactNav = driver.findElement(By.cssSelector("a[data-test='nav-contact']")).getText().trim();
        driver.navigate().refresh();
        Thread.sleep(1500);

        String activeLang = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("button[data-test='language-select']"))).getText().trim();
        Assert.assertTrue(activeLang.contains("FR"), "Selected language FR should persist after refresh.");
        Assert.assertEquals(driver.findElement(By.cssSelector("a[data-test='nav-contact']")).getText().trim(),
                frContactNav, "Page text should stay in French after reload.");
    }

    @Test
    public void testCase2() throws InterruptedException {
        // Select ES, navigate to Home, then open Combination Pliers product page
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='language-select']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("ul#dropdown-animated a[data-test='lang-es']"))).click();
        Thread.sleep(800);

        driver.findElement(By.cssSelector("a[data-test='nav-home']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("img[alt='Combination Pliers']")));
        Assert.assertTrue(driver.findElement(By.cssSelector("button[data-test='language-select']")).getText().contains("ES"),
                "Language ES should persist on Home page.");

        driver.findElement(By.cssSelector("img[alt='Combination Pliers']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h1[data-test='product-name']")));
        Assert.assertTrue(driver.findElement(By.cssSelector("button[data-test='language-select']")).getText().contains("ES"),
                "Language ES should persist on Product page.");
        Thread.sleep(1000);
    }

    @Test
    public void testCase3() throws InterruptedException {
        // Register a fresh account first, then test TR language persistence across Sign in & Sign out
        String email = registerAndLoginFreshUser();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='nav-menu']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[data-test='nav-sign-out']"))).click();

        driver.navigate().to("https://practicesoftwaretesting.com/");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='language-select']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("ul#dropdown-animated a[data-test='lang-tr']"))).click();
        Thread.sleep(800);

        // Sign in
        driver.findElement(By.cssSelector("a[data-test='nav-sign-in']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[data-test='login-form'] input[data-test='email']"))).sendKeys(email);
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='password']")).sendKeys("Alaa@123.");
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='login-submit']")).click();

        wait.until(ExpectedConditions.urlContains("/account"));
        Assert.assertTrue(driver.findElement(By.cssSelector("button[data-test='language-select']")).getText().contains("TR"),
                "Language TR should remain after signing in.");

        // Sign out
        driver.findElement(By.cssSelector("button[data-test='nav-menu']")).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[data-test='nav-sign-out']"))).click();
        Thread.sleep(1000);

        Assert.assertTrue(driver.findElement(By.cssSelector("button[data-test='language-select']")).getText().contains("TR"),
                "Language TR should remain after signing out.");
    }
    @Test
    public void testCase4() throws InterruptedException {
        // Guest user submits a message on Contact page
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[data-test='first-name']"))).sendKeys("Sara");
        driver.findElement(By.cssSelector("input[data-test='last-name']")).sendKeys("Ali");
        driver.findElement(By.cssSelector("input[data-test='email']")).sendKeys("sara@example.com");
        new Select(driver.findElement(By.cssSelector("select[data-test='subject']")))
                .selectByVisibleText("Payments");
        driver.findElement(By.cssSelector("textarea[data-test='message']"))
                .sendKeys("Question about payment options and supported methods");
        driver.findElement(By.cssSelector("input[data-test='contact-submit']")).click();

        String successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.alert.alert-success"))).getText();
        Assert.assertTrue(successMsg.contains("Thanks for your message! We will contact you shortly."),
                "Expected confirmation message, got: " + successMsg);
        Thread.sleep(1000);
    }

    @Test
    public void testCase5() throws InterruptedException {
        // Signed-in user sends a message and verifies it appears in /account/messages
        registerAndLoginFreshUser();

        driver.navigate().to("https://practicesoftwaretesting.com/contact");
        String messageBody = "Hello, I would like to ask about the status of my order please";

        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("select[data-test='subject']")))).selectByVisibleText("Customer service");
        driver.findElement(By.cssSelector("textarea[data-test='message']")).sendKeys(messageBody);
        driver.findElement(By.cssSelector("input[data-test='contact-submit']")).click();

        String successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.alert.alert-success"))).getText();
        Assert.assertTrue(successMsg.contains("Thanks for your message!"),
                "Message submission failed: " + successMsg);

        // Navigate to My Messages via nav menu
        driver.findElement(By.cssSelector("button[data-test='nav-menu']")).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[data-test='nav-my-messages']"))).click();

        String messagesText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-messages"))).getText();
        Assert.assertTrue(messagesText.contains("Customer service") || messagesText.contains(messageBody),
                "Sent message did not appear in My Messages page.");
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