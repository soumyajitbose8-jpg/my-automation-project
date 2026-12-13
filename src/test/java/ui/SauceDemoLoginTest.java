package ui;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SauceDemoLoginTest {

	public WebDriver driver;
	public WebDriverWait wait;
	
	@Test
	public void loginTest() {
	    driver.get("https://www.saucedemo.com/");
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

	    driver.findElement(By.id("user-name")).sendKeys("standard_user");
	    driver.findElement(By.id("password")).sendKeys("secret_sauce");
	    driver.findElement(By.id("login-button")).click();

	    wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_list")));
	    Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
	}

	@Test(dependsOnMethods = "loginTest")
	public void logoutTest() {
	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

	    driver.findElement(By.id("react-burger-menu-btn")).click();
	    wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();

	    wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
	    Assert.assertTrue(driver.getCurrentUrl().equals("https://www.saucedemo.com/"));
	}
}
