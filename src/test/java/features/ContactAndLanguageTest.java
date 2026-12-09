package features;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ContactAndLanguageTest {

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
        driver.navigate().to("https://practicesoftwaretesting.com/contact");
        Thread.sleep(2000);
    }

    @Test
    public void testCase1() throws InterruptedException {
        WebElement langBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("button[data-test='language-select']")));
        Assert.assertTrue(langBtn.getText().trim().contains("EN"),
                "Default language should be EN, but got: " + langBtn.getText());

        langBtn.click();
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("ul#dropdown-animated.dropdown-menu.show")));

        List<String> expectedLangs = Arrays.asList("de", "el", "en", "es", "fr", "nl", "tr");
        for (String code : expectedLangs) {
            WebElement item = dropdown.findElement(By.cssSelector("a[data-test='lang-" + code + "']"));
            Assert.assertTrue(item.isDisplayed(), "Language option not visible: " + code.toUpperCase());
            Assert.assertEquals(item.getText().trim(), code.toUpperCase());
        }
        Thread.sleep(1000);
    }

    @Test
    public void testCase2() throws InterruptedException {
        String enHome = driver.findElement(By.cssSelector("a[data-test='nav-home']")).getText().trim();
        String enContact = driver.findElement(By.cssSelector("a[data-test='nav-contact']")).getText().trim();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='language-select']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("ul#dropdown-animated a[data-test='lang-de']"))).click();
        Thread.sleep(1000);

        String activeLang = driver.findElement(By.cssSelector("button[data-test='language-select']")).getText().trim();
        Assert.assertTrue(activeLang.contains("DE"), "Expected active language DE, got: " + activeLang);

        String deHome = driver.findElement(By.cssSelector("a[data-test='nav-home']")).getText().trim();
        String deContact = driver.findElement(By.cssSelector("a[data-test='nav-contact']")).getText().trim();

        Assert.assertNotEquals(deHome, enHome, "Home nav label did not translate to German.");
        Assert.assertNotEquals(deContact, enContact, "Contact nav label did not translate to German.");
    }

    @Test
    public void testCase3() throws InterruptedException {
        List<String> langs = Arrays.asList("el", "es", "fr", "nl", "tr");

        for (String code : langs) {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button[data-test='language-select']"))).click();
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("ul#dropdown-animated a[data-test='lang-" + code + "']"))).click();
            Thread.sleep(800);
            String activeLang = driver.findElement(By.cssSelector("button[data-test='language-select']")).getText().trim();
            Assert.assertTrue(activeLang.contains(code.toUpperCase()),
                    "Language selector did not update to " + code.toUpperCase());

            String navText = driver.findElement(By.cssSelector("ul.navbar-nav")).getText();
            Assert.assertFalse(navText.contains("nav.") || navText.contains("pages."),
                    "Raw translation key found in navigation for language: " + code.toUpperCase());
        }
        Thread.sleep(1000);
    }

    @Test
    public void testCase4() throws InterruptedException {
        WebElement langBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='language-select']")));
        langBtn.click();

        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("ul#dropdown-animated")));
        Assert.assertTrue(dropdown.isDisplayed(), "Language dropdown should be open.");

        // Click outside the dropdown (on the navbar brand / page body)
        driver.findElement(By.cssSelector("div.container")).click();
        Thread.sleep(500);

        Assert.assertFalse(dropdown.isDisplayed(), "Language dropdown should close when clicking outside.");
        Assert.assertTrue(langBtn.getText().trim().contains("EN"),
                "Previously selected language EN should remain active.");
        Thread.sleep(1000);
    }

    @Test
    public void testCase5() throws InterruptedException {
        // Submit Contact form with empty required fields
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[data-test='contact-submit']"))).click();
        Thread.sleep(800);

        String pageText = driver.findElement(By.cssSelector("div.container")).getText();
        Assert.assertTrue(pageText.contains("is required"),
                "Validation errors should appear when required fields are empty.");
        Assert.assertFalse(pageText.contains("Thanks for your message!"),
                "Form must not be submitted when required fields are empty.");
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