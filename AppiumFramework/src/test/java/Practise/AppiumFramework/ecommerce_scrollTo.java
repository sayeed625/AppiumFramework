package Practise.AppiumFramework;


import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.Alert;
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
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;


import com.google.common.collect.ImmutableList;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;


public class ecommerce_scrollTo extends Base {

    AndroidDriver driver;

    // Constructor to initialize driver
    public ecommerce_scrollTo() throws Exception {
        this.driver = Capabilities();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    // Method to enter user details and click LetsShop
    public void enterUserDetails(String name) {
        driver.findElement(By.id("com.androidsample.generalstore:id/nameField")).sendKeys(name);
        driver.findElement(By.xpath("//android.widget.Button[@resource-id='com.androidsample.generalstore:id/btnLetsShop']")).click();
    }

    // Scroll method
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

            // Check if element is visible after scroll
            if (isVisible(by)) {
                return;
            }
        }

        throw new RuntimeException(elementName + " not found after scrolling.");
    }

    // Helper to check visibility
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

                        // ⚠ retry safe click
                        if (i < buttons.size()) {
                            buttons.get(i).click();
                            System.out.println(productName + " added to cart");
                            found = true;
                            break;
                        }

                    }

                } catch (IndexOutOfBoundsException e) {
                    System.out.println("Index issue. Scrolling & retrying...");
                    break;  // break loop and scroll
                }
            }

            if (!found) {
                scrollCount++;
                scrollTo(productNameBy, productName, "down");
            }
        }

        if (!found) {
            throw new RuntimeException("Product not found: " + productName);
        }
    }

    
 // 1️⃣ Method to open the cart
    public void openCart() {
        driver.findElement(By.id("com.androidsample.generalstore:id/appbar_btn_cart")).click();

        // Wait until at least one product is visible in cart
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(driver -> !driver.findElements(By.id("com.androidsample.generalstore:id/productName")).isEmpty());
    }

    // 2️⃣ Method to verify a product in cart
    public void verifyProductInCart(String expectedProductName) {
        List<WebElement> cartProducts = driver.findElements(By.id("com.androidsample.generalstore:id/productName"));
        boolean found = false;

        for (WebElement product : cartProducts) {
            String actualName = product.getText();
            System.out.println("Cart Product: " + actualName);
            if (actualName.equalsIgnoreCase(expectedProductName)) {
                found = true;
                break;
            }
        }

        // Assertion
        Assert.assertTrue(found, "Expected product not found in cart: " + expectedProductName);
    }
    

    public void validateCartTotalDynamic() {
        // Locate all product price elements currently displayed in the cart
        List<WebElement> priceElements = driver.findElements(By.id("com.androidsample.generalstore:id/productPrice"));

        if (priceElements.isEmpty()) {
            throw new RuntimeException("No products found in the cart!");
        }

        double calculatedSum = 0.0;

        // Loop through all products and sum up their prices
        for (WebElement element : priceElements) {
            String priceText = element.getText();        // e.g., "$120.0"
            priceText = priceText.replace("$", "").trim();
            double price = Double.parseDouble(priceText);
            calculatedSum += price;
            System.out.println("Product Price: $" + price);
        }

        System.out.println("Calculated Total of All Products: $" + calculatedSum);

        // Get total displayed in the UI
        WebElement totalElement = driver.findElement(By.id("com.androidsample.generalstore:id/totalAmountLbl"));
        String totalText = totalElement.getText();      // e.g., "$ 280.97"
        totalText = totalText.replace("$", "").trim();
        double displayedTotal = Double.parseDouble(totalText);

        System.out.println("Displayed Total: $" + displayedTotal);

        // Validate calculated sum against displayed total
        Assert.assertEquals(displayedTotal, calculatedSum, 0.01, "Cart total does not match sum of products!");
    }
    
    public void clickcheckbox()
    {
    	driver.findElement(By.xpath("//android.widget.CheckBox[@text='Send me e-mails on discounts related to selected products in future']")).click(); 	
    }
    
    public void longPressTerms() {

        WebElement terms = driver.findElement(
                By.id("com.androidsample.generalstore:id/termsButton"));

        Point location = terms.getLocation();
        Dimension size = terms.getSize();

        int centerX = location.getX() + size.getWidth() / 2;
        int centerY = location.getY() + size.getHeight() / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 1);

        longPress.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), centerX, centerY));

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

        // Wait for popup
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(titleBy));
        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(messageBy));

        // Verify
        System.out.println("Popup Title   : " + title.getText());
        System.out.println("Popup Message : " + message.getText());

        Assert.assertEquals(title.getText().trim(), "Terms Of Conditions");
        Assert.assertTrue(message.getText().trim().length() > 0);

        // Close
        driver.findElement(closeBy).click();

        // Verify popup gone
        wait.until(ExpectedConditions.invisibilityOfElementLocated(titleBy));
    }
    
    public void clickvisittowebsitebutton()
    {
    	driver.findElement(By.xpath("//android.widget.Button[@resource-id='com.androidsample.generalstore:id/btnProceed']")).click();
    }
    
    
    public void getAllContexts() throws InterruptedException
    {
    	
    	Set<String> contexts = driver.getContextHandles();
        System.out.println("Available contexts:");
        for (String context : contexts) {
            System.out.println(context);
        }
    }
    
    public void switchToWebView() throws Exception{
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
        String current = driver.getContext();
        if (!"NATIVE_APP".equalsIgnoreCase(current)) {
            driver.context("NATIVE_APP");
            System.out.println("Switched from " + current + " to NATIVE_APP");
        } else {
            System.out.println("Already in NATIVE_APP");
        }
    }


    
    public void sendkeystosearchbar(String str)
    {
    	driver.findElement(By.name("q")).sendKeys("hello");
    	driver.findElement(By.name("q")).sendKeys(Keys.ENTER);
    }

    // Main method to run test
    public static void main(String[] args) throws Exception {
        ecommerce_scrollTo test = new ecommerce_scrollTo();

        // Enter user details and click LetsShop
        test.enterUserDetails("Rahul");

        // Scroll and add "Nike Blazer Mid '77" to cart
        test.addProductToCart("Air Jordan 4 Retro");
        Thread.sleep(2000);
//        test.addProductToCart("Converse All Star");
//        Thread.sleep(2000);
//        test.addProductToCart("Jordan Lift Off");
        
        
        test.openCart();
        

//        test.verifyProductInCart("Converse All Star");
        test.verifyProductInCart("Air Jordan 4 Retro");
//        test.verifyProductInCart("Jordan Lift Off");
        
        test.validateCartTotalDynamic();
        
        test.clickcheckbox();
        test.longPressTerms();
        test.verifyAndCloseTermsPopup();
        test.clickvisittowebsitebutton();
        
        test.getAllContexts(); 
        test.switchToWebView();
        test.sendkeystosearchbar("hello");
        
        ((AndroidDriver) test.driver).pressKey(new KeyEvent(AndroidKey.BACK));

        test.switchToNative();
        
    }
}
