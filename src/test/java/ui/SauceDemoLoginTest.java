package ui;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;


public class SauceDemoLoginTest {

	public WebDriver driver;
	public WebDriverWait wait;
	
//	@BeforeClass
//	public void setUp() {
//
//		//driver = new ChromeDriver(); --Commenting because of issue in deploying
//
//		//Replacing with step 34-39
//		ChromeOptions options = new ChromeOptions();
//		options.addArguments("--headless=new");
//		options.addArguments("--no-sandbox");
//		options.addArguments("--disable-dev-shm-usage");
//		options.addArguments("--window-size=1920,1080");
//		driver = new ChromeDriver(options);
//
//		driver.manage().window().maximize();
//		wait = new WebDriverWait(driver, Duration.ofSeconds(15));
//	}
	
	@BeforeClass
	public void setUp() {
	    ChromeOptions options = new ChromeOptions();
	    options.addArguments("--headless=new", "--no-sandbox",
	                         "--disable-dev-shm-usage", "--window-size=1920,1080");
	    driver = new ChromeDriver(options);
	}
	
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

	    wait.until(ExpectedConditions.elementToBeClickable(By.id("react-burger-menu-btn"))).click();

	    WebElement logout = wait.until(
	        ExpectedConditions.visibilityOfElementLocated(By.id("logout_sidebar_link")));
	    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", logout);

	    wait.until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));
	    Assert.assertTrue(driver.findElement(By.id("login-button")).isDisplayed());
	}
	
	@AfterMethod
	public void captureOnFailure(ITestResult result) throws Exception {
	    if (result.getStatus() == ITestResult.FAILURE && driver != null) {
	        System.out.println("FAILED PAGE URL:   " + driver.getCurrentUrl());
	        Files.createDirectories(Paths.get("screenshots"));
	        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
	        Files.write(Paths.get("screenshots", result.getName() + ".png"), png);
	    }
	}
	
	@AfterClass(alwaysRun = true)
	public void tearDown() {
	    if (driver != null) driver.quit();
	}
}
