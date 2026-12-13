package ui;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import java.time.Duration;

import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import java.nio.file.*;



public class LoginTest {

	public WebDriver driver;
	public WebDriverWait wait;

	// Replace with your own test account credentials
	private static final String EMAIL = "soumyajitbose26@gmail.com";
	private static final String PASSWORD = "Helloamazon@98";

	SoftAssert softasserts = new SoftAssert();

	@BeforeClass
	public void setUp() {

		//driver = new ChromeDriver(); --Commenting because of issue in deploying

		//Replacing with step 34-39
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new");
		options.addArguments("--no-sandbox");
		options.addArguments("--disable-dev-shm-usage");
		options.addArguments("--window-size=1920,1080");
		driver = new ChromeDriver(options);

		driver.manage().window().maximize();
		wait = new WebDriverWait(driver, Duration.ofSeconds(15));
	}

	@Test(priority = 1, groups = "Smoke", description = "This is application launch")
	public void launchAmazonTest() {
		driver.get("https://www.amazon.in");
		softasserts.assertTrue(driver.getTitle().contains("Amazon"), "Amazon.in did not load");
	}

	@Test(priority = 2, groups = "Smoke", dependsOnMethods = "launchAmazonTest", description = "This is login test")
	public void loginTest() {
		// Click "Hello, sign in"
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-link-accountList"))).click();

		// Enter email / mobile and continue
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("ap_email_login")))
		.sendKeys(EMAIL);
		driver.findElement(By.id("continue")).click();

		// Enter password and sign in
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("ap_password")))
		.sendKeys(PASSWORD);
		driver.findElement(By.id("signInSubmit")).click();

		// Verify login: greeting should no longer say "sign in"
		String greeting = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.id("nav-link-accountList-nav-line-1"))).getText();
		softasserts.assertFalse(greeting.toLowerCase().contains("sign in"),
				"Login failed. Greeting was: " + greeting);
	}


	@Test(priority = 3, groups = "Sanity", dependsOnMethods = "loginTest", description = "This is product search test")
	public void productSearchTest() {
		String product = "iPhone 17 Pro";

		// Start from the home page so the test works on its own
		driver.get("https://www.amazon.in");

		// Type the product name in the search box and submit
		WebElement searchBox = wait.until(
				ExpectedConditions.visibilityOfElementLocated(By.id("twotabsearchtextbox")));
		searchBox.clear();
		searchBox.sendKeys(product);
		driver.findElement(By.id("nav-search-submit-button")).click();

		// Wait for the result cards to load
		By resultLocator = By.cssSelector("div[data-component-type='s-search-result']");
		wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(resultLocator));
	}

	//Introduced after method due to issues in deploying
	@AfterMethod
	public void captureOnFailure(ITestResult result) throws Exception {
		if (result.getStatus() == ITestResult.FAILURE && driver != null) {
			System.out.println("FAILED PAGE URL:   " + driver.getCurrentUrl());
			System.out.println("FAILED PAGE TITLE: " + driver.getTitle());

			Path folder = Paths.get("screenshots");
			Files.createDirectories(folder);
			byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
			Files.write(folder.resolve(result.getName() + ".png"), png);
		}
	}

	@AfterClass
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

}