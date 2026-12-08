package e2e;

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

public class EndToEndTest {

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
        driver.navigate().to("https://practicesoftwaretesting.com/");
        Thread.sleep(2000);
    }

    @Test
    public void testCase1() throws InterruptedException {
        // 1. Open Combination Pliers from Home page
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("img[alt='Combination Pliers']"))).click();

        String productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("h1[data-test='product-name']"))).getText().trim();
        String unitPrice = driver.findElement(By.cssSelector("span[data-test='unit-price']")).getText().trim();
        Assert.assertEquals(productName, "Combination Pliers", "Product title mismatch on detail page.");

        // 2. Add to cart and navigate to checkout
        driver.findElement(By.cssSelector("button[data-test='add-to-cart']")).click();
        Thread.sleep(1000);
        driver.navigate().to("https://practicesoftwaretesting.com/checkout");

        // 3. Verify cart item, quantity, and price consistency
        String cartTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-cart span[data-test='product-title']"))).getText().trim();
        String cartQty = driver.findElement(By.cssSelector("app-cart input[data-test='product-quantity']"))
                .getAttribute("value");
        String cartTotal = driver.findElement(By.cssSelector("app-cart td[data-test='cart-total']"))
                .getText().trim();

        Assert.assertTrue(cartTitle.contains("Combination Pliers"), "Cart does not contain Combination Pliers.");
        Assert.assertEquals(cartQty, "1", "Expected cart quantity to be 1.");
        Assert.assertEquals(cartTotal, "$" + unitPrice, "Cart total does not match product unit price.");

        // 4. Proceed to Sign in step, Continue as Guest, then click Proceed to checkout (guest)
        driver.findElement(By.cssSelector("app-cart button[data-test='proceed-1']")).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login a[href='#guest-tab']"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-login input[data-test='guest-email']"))).sendKeys("guest.e2e@gmail.com");
        driver.findElement(By.cssSelector("app-login input[data-test='guest-first-name']")).sendKeys("Ahmed");
        driver.findElement(By.cssSelector("app-login input[data-test='guest-last-name']")).sendKeys("Taher");
        driver.findElement(By.cssSelector("app-login input[data-test='guest-submit']")).click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login button[data-test='proceed-2-guest']"))).click();

        // 5. Complete Billing Address and assert postcode auto-lookup fills street, city, and state
        Select countrySelect = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-address select[data-test='country']"))));
        countrySelect.selectByValue("EG");
        driver.findElement(By.cssSelector("app-address input[data-test='postal_code']")).sendKeys("11511");
        driver.findElement(By.cssSelector("app-address input[data-test='house_number']")).sendKeys("12");
        Thread.sleep(1500);

        String autoStreet = driver.findElement(By.cssSelector("app-address input[data-test='street']")).getAttribute("value");
        String autoCity = driver.findElement(By.cssSelector("app-address input[data-test='city']")).getAttribute("value");
        String autoState = driver.findElement(By.cssSelector("app-address input[data-test='state']")).getAttribute("value");

        Assert.assertFalse(autoStreet.isEmpty(), "Bug: Street was not auto-filled after postcode lookup.");
        Assert.assertFalse(autoCity.isEmpty(), "Bug: City was not auto-filled after postcode lookup.");
        Assert.assertFalse(autoState.isEmpty(), "Bug: State was not auto-filled after postcode lookup.");

        WebElement proceedToPaymentBtn = driver.findElement(By.cssSelector("app-address button[data-test='proceed-3']"));
        Assert.assertTrue(proceedToPaymentBtn.isEnabled(), "Proceed to checkout button should be enabled.");
        proceedToPaymentBtn.click();

        // 6. Select Cash on Delivery and complete payment
        Select paymentSelect = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment select[data-test='payment-method']"))));
        paymentSelect.selectByValue("cash-on-delivery");

        WebElement finishBtn = driver.findElement(By.cssSelector("app-payment button[data-test='finish']"));
        Assert.assertTrue(finishBtn.isEnabled(), "Check payment button should be enabled after selecting COD.");
        finishBtn.click();

        String successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment div.alert.alert-success"))).getText();
        Assert.assertTrue(successMsg.contains("Payment was successful"),
                "Expected 'Payment was successful' message, but got: " + successMsg);
        Thread.sleep(1000);
    }

    @Test
    public void testCase2() throws InterruptedException {
        String uniqueEmail = "alaa" + System.currentTimeMillis() + "@gmail.com";

        // 1. Navigate to Register page
        driver.navigate().to("https://practicesoftwaretesting.com/auth/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[data-test='register-form'] input[data-test='first-name']"))).sendKeys("alaa");
        driver.findElement(By.cssSelector("form[data-test='register-form'] input[data-test='last-name']")).sendKeys("gamal");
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

        // 2. Assert redirect to Login page and sign in
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "User was not redirected to /auth/login after registration.");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[data-test='login-form'] input[data-test='email']"))).sendKeys(uniqueEmail);
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='password']")).sendKeys("Alaa@123.");
        driver.findElement(By.cssSelector("form[data-test='login-form'] input[data-test='login-submit']")).click();

        // Wait for redirect to My Account, then go to Home page
        wait.until(ExpectedConditions.urlContains("/account"));
        driver.navigate().to("https://practicesoftwaretesting.com/");

        // 3. Verify Home page prices are in dollars and open Pliers
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span[data-test='product-price']")));
        String firstPrice = driver.findElement(By.cssSelector("span[data-test='product-price']")).getText();
        Assert.assertTrue(firstPrice.startsWith("$"), "Expected product prices to be displayed in dollars.");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("img[alt='Pliers']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='add-to-cart']"))).click();
        Thread.sleep(1000);

        // 4. Go to Checkout and verify cart total
        driver.navigate().to("https://practicesoftwaretesting.com/checkout");
        String cartTotal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-cart td[data-test='cart-total']"))).getText().trim();
        driver.findElement(By.cssSelector("app-cart button[data-test='proceed-1']")).click();

        // Continue past signed-in step
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login button[data-test='proceed-2']"))).click();

        // 5. Complete Billing Address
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

        // 6. Pay with Credit Card
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment select[data-test='payment-method']")))).selectByValue("credit-card");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment input[data-test='credit_card_number']"))).sendKeys("1234-1234-1234-3456");
        driver.findElement(By.cssSelector("app-payment input[data-test='expiration_date']")).sendKeys("03/2032");
        driver.findElement(By.cssSelector("app-payment input[data-test='cvv']")).sendKeys("1232");
        driver.findElement(By.cssSelector("app-payment input[data-test='card_holder_name']")).sendKeys("alaa");
        driver.findElement(By.cssSelector("app-payment button[data-test='finish']")).click();

        String paymentSuccess = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment div.alert.alert-success"))).getText();
        Assert.assertTrue(paymentSuccess.contains("Payment was successful"),
                "Expected payment confirmation message.");

        // 7. Verify invoice in /account/invoices
        driver.navigate().to("https://practicesoftwaretesting.com/account/invoices");
        String invoicesTableText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("table"))).getText();
        Assert.assertTrue(invoicesTableText.contains(cartTotal),
                "New invoice total does not match cart total: " + cartTotal);
        Thread.sleep(1000);
    }

    @Test
    public void testCase3() throws InterruptedException {
        // 1. Add Combination Pliers to cart and open checkout
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("img[alt='Combination Pliers']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[data-test='add-to-cart']"))).click();
        Thread.sleep(1000);
        driver.navigate().to("https://practicesoftwaretesting.com/checkout");

        // 2. Proceed to Sign in step -> Continue as Guest tab -> submit empty form
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-cart button[data-test='proceed-1']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login a[href='#guest-tab']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login input[data-test='guest-submit']"))).click();

        // 3. Assert required validation messages and that user stays on Guest tab
        String guestTabText = driver.findElement(By.cssSelector("div#guest-tab")).getText();
        Assert.assertTrue(guestTabText.contains("Email is required"), "Missing 'Email is required' error.");
        Assert.assertTrue(guestTabText.contains("First name is required"), "Missing 'First name is required' error.");
        Assert.assertTrue(guestTabText.contains("Last name is required"), "Missing 'Last name is required' error.");
        Assert.assertFalse(driver.findElement(By.cssSelector("app-address select[data-test='country']")).isDisplayed(),
                "User should not advance to Billing Address with empty guest fields.");

        // 4. Fill valid Guest details, submit, then click Proceed to checkout (guest)
        driver.findElement(By.cssSelector("app-login input[data-test='guest-email']")).sendKeys("atahr9999@gmail.com");
        driver.findElement(By.cssSelector("app-login input[data-test='guest-first-name']")).sendKeys("Ahmed");
        driver.findElement(By.cssSelector("app-login input[data-test='guest-last-name']")).sendKeys("taher");
        driver.findElement(By.cssSelector("app-login input[data-test='guest-submit']")).click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("app-login button[data-test='proceed-2-guest']"))).click();
 // 5. Verify Billing Address Proceed button is disabled when empty, then fill valid address
        WebElement proceed3Btn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-address button[data-test='proceed-3']")));
        Assert.assertFalse(proceed3Btn.isEnabled(),
                "Proceed to checkout button must be disabled when Billing Address is empty.");

        new Select(driver.findElement(By.cssSelector("app-address select[data-test='country']"))).selectByValue("AD");
        driver.findElement(By.cssSelector("app-address input[data-test='postal_code']")).sendKeys("31243");
        driver.findElement(By.cssSelector("app-address input[data-test='house_number']")).sendKeys("8");
        driver.findElement(By.cssSelector("app-address input[data-test='street']")).sendKeys("Hayes Street");
        driver.findElement(By.cssSelector("app-address input[data-test='city']")).sendKeys("Rubenberg");
        driver.findElement(By.cssSelector("app-address input[data-test='state']")).sendKeys("North Dakota");

        Assert.assertTrue(proceed3Btn.isEnabled(),
                "Proceed to checkout button should be enabled after filling valid Billing Address.");
        proceed3Btn.click();

        // 6. Complete Payment with Cash on Delivery
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment select[data-test='payment-method']")))).selectByValue("cash-on-delivery");
        driver.findElement(By.cssSelector("app-payment button[data-test='finish']")).click();

        String successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("app-payment div.alert.alert-success"))).getText();
        Assert.assertTrue(successMsg.contains("Payment was successful"),
                "Expected 'Payment was successful' message, but got: " + successMsg);
        Thread.sleep(1000);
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