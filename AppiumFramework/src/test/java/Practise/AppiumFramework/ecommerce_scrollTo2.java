package Practise.AppiumFramework;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.google.common.collect.ImmutableList;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;

public class ecommerce_scrollTo2 extends Base {

    private AndroidDriver driver;

    // ----------------------- Setup -----------------------
    @BeforeClass
    public void setup() throws Exception {
        driver = Capabilities();  // initialize driver from Base
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // ----------------------- Test Steps -----------------------
    @Test(priority = 1)
    public void enterUserDetailsTest() {
        driver.findElement(By.id("com.androidsample.generalstore:id/nameField")).sendKeys("Rahul");
        driver.findElement(By.id("com.androidsample.generalstore:id/btnLetsShop")).click();
    }

    @Test(priority = 2)
    public void addProductToCartTest() {
        addProductToCart("Air Jordan 4 Retro");
    }

    @Test(priority = 3)
    public void openCartTest() {
        driver.findElement(By.id("com.androidsample.generalstore:id/appbar_btn_cart")).click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(driver -> !driver.findElements(By.id("com.androidsample.generalstore:id/productName")).isEmpty());
    }

    @Test(priority = 4)
    public void verifyProductInCartTest() {
        verifyProductInCart("Air Jordan 4 Retro");
    }

    @Test(priority = 5)
    public void validateCartTotalTest() {
        validateCartTotalDynamic();
    }

//    @Test(priority = 6)
    public void agreeTermsAndVisitWebsiteTest() {
        driver.findElement(By.xpath("//android.widget.CheckBox[@text='Send me e-mails on discounts related to selected products in future']")).click();
        longPressTerms();
        verifyAndCloseTermsPopup();
        driver.findElement(By.id("com.androidsample.generalstore:id/btnProceed")).click();
    }

//    @Test(priority = 7)
    public void webViewTest() throws Exception {
        getAllContexts();
        switchToWebView();
        sendKeysToSearchBar("hello");
        ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        switchToNative();
    }

    // ----------------------- Helper Methods -----------------------
    public void scrollTo(By by, String elementName, String scrollDirection) {
        int maxScrollAttempts = 15;
        int currentAttempt = 0;

        while (currentAttempt < maxScrollAttempts) {
            currentAttempt++;

            Dimension size = driver.manage().window().getSize();
            Point midPoint = new Point(size.width / 2, size.height / 2);

            int bottom = midPoint.y + (int)(midPoint.y * 0.2);
            int top = midPoint.y - (int)(midPoint.y * 0.2);
            int mid = midPoint.y - (int)(midPoint.y * 0.3);

            Point start, end;

            if (scrollDirection.equalsIgnoreCase("down")) {
                start = new Point(midPoint.x, bottom);
                end = new Point(midPoint.x, top);
            } else if (scrollDirection.equalsIgnoreCase("mid")) {
                start = new Point(midPoint.x, bottom);
                end = new Point(midPoint.x, mid);
            } else {
                start = new Point(midPoint.x, top);
                end = new Point(midPoint.x, bottom);
            }

            PointerInput input = new PointerInput(PointerInput.Kind.TOUCH, "finger1");
            Sequence swipe = new Sequence(input, 0);

            swipe.addAction(input.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), start.x, start.y));
            swipe.addAction(input.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            swipe.addAction(input.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), end.x, end.y));
            swipe.addAction(input.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

            driver.perform(ImmutableList.of(swipe));

            if (isVisible(by)) return;
        }

        throw new RuntimeException(elementName + " not found after scrolling.");
    }

    public boolean isVisible(By by) {
        return !driver.findElements(by).isEmpty();
    }

    public void addProductToCart(String productName) {
        int maxScrolls = 15;
        int scrollCount = 0;
        boolean found = false;

        By productNameBy = By.id("com.androidsample.generalstore:id/productName");
        By addToCartBy = By.id("com.androidsample.generalstore:id/productAddCart");

        while (!found && scrollCount < maxScrolls) {
            List<WebElement> names = driver.findElements(productNameBy);
            List<WebElement> buttons = driver.findElements(addToCartBy);

            for (int i = 0; i < names.size(); i++) {
                try {
                    if (names.get(i).getText().equalsIgnoreCase(productName)) {
                        if (i < buttons.size()) {
                            buttons.get(i).click();
                            System.out.println(productName + " added to cart");
                            found = true;
                            break;
                        }
                    }
                } catch (IndexOutOfBoundsException e) {
                    break;
                }
            }

            if (!found) {
                scrollCount++;
                scrollTo(productNameBy, productName, "down");
            }
        }

        if (!found) throw new RuntimeException("Product not found: " + productName);
    }

    public void verifyProductInCart(String expectedProductName) {
        List<WebElement> cartProducts = driver.findElements(By.id("com.androidsample.generalstore:id/productName"));
        boolean found = cartProducts.stream().anyMatch(p -> p.getText().equalsIgnoreCase(expectedProductName));
        Assert.assertTrue(found, "Expected product not found in cart: " + expectedProductName);
    }

    public void validateCartTotalDynamic() {
        List<WebElement> priceElements = driver.findElements(By.id("com.androidsample.generalstore:id/productPrice"));

        double calculatedSum = priceElements.stream()
                .mapToDouble(e -> Double.parseDouble(e.getText().replace("$", "").trim()))
                .sum();

        System.out.println("Calculated Total: $" + calculatedSum);

        WebElement totalElement = driver.findElement(By.id("com.androidsample.generalstore:id/totalAmountLbl"));
        double displayedTotal = Double.parseDouble(totalElement.getText().replace("$", "").trim());

        System.out.println("Displayed Total: $" + displayedTotal);
        Assert.assertEquals(displayedTotal, calculatedSum, 0.01, "Cart total mismatch!");
    }

    public void longPressTerms() {
        WebElement terms = driver.findElement(By.id("com.androidsample.generalstore:id/termsButton"));
        Point location = terms.getLocation();
        Dimension size = terms.getSize();
        int centerX = location.getX() + size.getWidth() / 2;
        int centerY = location.getY() + size.getHeight() / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 1);

        longPress.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY));
        longPress.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        longPress.addAction(new Pause(finger, Duration.ofSeconds(2)));
        longPress.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(longPress));
    }

    public void verifyAndCloseTermsPopup() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        By titleBy = By.id("com.androidsample.generalstore:id/alertTitle");
        By messageBy = By.id("android:id/message");
        By closeBy = By.id("android:id/button1");

        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(titleBy));
        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(messageBy));

        Assert.assertEquals(title.getText().trim(), "Terms Of Conditions");
        Assert.assertTrue(message.getText().trim().length() > 0);

        driver.findElement(closeBy).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(titleBy));
    }

    public void getAllContexts() {
        Set<String> contexts = driver.getContextHandles();
        System.out.println("Available contexts:");
        contexts.forEach(System.out::println);
    }

    public void switchToWebView() throws Exception {
        Thread.sleep(7000);
        Set<String> contexts = driver.getContextHandles();
        for (String context : contexts) {
            if (context.contains("WEBVIEW")) {
                driver.context(context);
                System.out.println("Switched to " + context);
                return;
            }
        }
        throw new RuntimeException("No WEBVIEW found");
    }

    public void switchToNative() throws Exception {
        Thread.sleep(7000);
        if (!"NATIVE_APP".equalsIgnoreCase(driver.getContext())) {
            driver.context("NATIVE_APP");
            System.out.println("Switched to NATIVE_APP");
        }
    }

    public void sendKeysToSearchBar(String text) {
        driver.findElement(By.name("q")).sendKeys(text);
        driver.findElement(By.name("q")).sendKeys(Keys.ENTER);
    }

    // ----------------------- Tear Down -----------------------
    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}