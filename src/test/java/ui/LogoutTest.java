package ui;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

public class LogoutTest extends LoginTest {

@Test(priority = 3, groups= "Smoke", dependsOnMethods = "loginTest", description = "This is logout test")
public void LogoutFromAmazonTest() {
  
    WebElement accountMenu = wait.until(
            ExpectedConditions.visibilityOfElementLocated(By.id("nav-link-accountList")));
    new Actions(driver).moveToElement(accountMenu).perform();

    // Click "Sign Out"
    wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-item-signout"))).click();

    // Amazon lands on the sign-in page after logout, so return to the home page
    driver.get("https://www.amazon.in");

    // Verify logout: the greeting should say "Hello, sign in" again
    String greeting = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.id("nav-link-accountList-nav-line-1"))).getText();
    softasserts.assertTrue(greeting.toLowerCase().contains("sign in"),
            "Logout failed. Greeting was: " + greeting);
}
}