package features;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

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

    // TC-002: clicking a product card opens the product details page
    @Test
    public void testCase1() throws InterruptedException {
        driver.findElement(By.cssSelector("a.card")).click();
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("/product/"));
    }

    // Compare icon moves the user to the Comparison page
    @Test
    public void testCase2() throws InterruptedException {
        driver.findElement(By.cssSelector("svg[data-icon='scale-balanced']")).click();
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("/comparison"));
    }

    // TC-002 (search): existing product "Combination Pliers"
    @Test
    public void testCase3() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='search-query']")).sendKeys("Combination Pliers");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        List<WebElement> names = driver.findElements(By.cssSelector("a.card [data-test='product-name']"));
        Assert.assertTrue(names.size() > 0);
        for (WebElement name : names) {
            Assert.assertTrue(name.getText().contains("Combination Pliers"));
        }
    }

    // TC-003: non existing product "qwerff"
    @Test
    public void testCase4() throws InterruptedException {
        driver.findElement(By.cssSelector("[data-test='search-query']")).sendKeys("qwerff");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        Assert.assertEquals(driver.findElements(By.cssSelector("a.card")).size(), 0);
    }

    // TC-004: search with empty input, page remains as it is
    @Test
    public void testCase5() throws InterruptedException {
        String urlBefore = driver.getCurrentUrl();
        int cardsBefore = driver.findElements(By.cssSelector("a.card")).size();
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
        Thread.sleep(2000);
        Assert.assertEquals(driver.getCurrentUrl(), urlBefore);
        Assert.assertEquals(driver.findElements(By.cssSelector("a.card")).size(), cardsBefore);
    }

    @AfterMethod
    public void afterMethod() {
    }

    @AfterClass
    public void afterClass() {
        driver.quit();
    }
}