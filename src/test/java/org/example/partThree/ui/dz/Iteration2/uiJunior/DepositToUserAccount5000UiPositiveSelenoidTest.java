package org.example.partThree.ui.dz.Iteration2.uiJunior;

import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateAccountByUserStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateUserByAdminStep;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;


public class DepositToUserAccount5000UiPositiveSelenoidTest {
	static String username;
	static String password;
	static long accountId;

	static WebDriver driver;
	static WebDriverWait wait;

	@BeforeAll
	public static void setupSelenoid() throws MalformedURLException {
		ChromeOptions options = new ChromeOptions();
		options.setBrowserVersion("125.0");
		options.addArguments("--window-size=1920,1080");
		options.setCapability("selenoid:options", Map.of(
				"enableVNC", true,
				"enableLog", true
		));

		driver = new RemoteWebDriver(new URL("http://localhost:4444/wd/hub"), options);
		wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		//api-часть
		//создание пользователя
		CreateUserByAdminStep createUserByAdminStep = new CreateUserByAdminStep();
		createUserByAdminStep.createUserByAdmin();
		username = createUserByAdminStep.username;
		password = createUserByAdminStep.password;


		//api-часть
		//создание счёта пользователя
		CreateAccountByUserStep createAccountByUserStep = new CreateAccountByUserStep(username, password);
		createAccountByUserStep.createAccountByUser();
		accountId = createAccountByUserStep.accountId;


		//ui-часть
		//авторизация на веб-форме
		driver.manage().window().maximize();
		// driver.get("http://host.docker.internal:3000/");  //работает только через него !!!!
		driver.get("http://172.30.224.1:3000/");    // или работает только через него !!!!

		WebElement usernameButtonLocator = driver.findElement(By.xpath(".//*[@placeholder='Username']"));
		usernameButtonLocator.sendKeys(username);

		WebElement passwordButtonLocator = driver.findElement(By.xpath(".//*[@placeholder='Password']"));
		passwordButtonLocator.sendKeys(password);

		WebElement loginButtonLocator = driver.findElement(By.xpath(".//*[@class='btn btn-primary w-100' and text()='Login']"));
		loginButtonLocator.click();
	}

	//ui-часть
	//депозит денег пользователем
	@Test
	public void depositToUserAccountUiPositiveTest() {
		WebElement depositMoneyButton = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='custom-btn action-btn shadow-custom' and contains(text(),'Deposit Money')]")));
		depositMoneyButton.click();

		WebElement chooseAnAccountField = driver.findElement(By.xpath(".//*[@class='form-control account-selector']"));
		chooseAnAccountField.click();

		Select select = new Select(chooseAnAccountField);
		select.selectByIndex(1);


		WebElement enterAmountField = driver.findElement(By.xpath(".//*[@placeholder='Enter amount']"));
		enterAmountField.click();
		enterAmountField.sendKeys("5000.00");

		WebElement depositButton = driver.findElement(By.xpath(".//*[@class='btn btn-primary shadow-custom mt-4']"));
		depositButton.click();

		wait.until(ExpectedConditions.alertIsPresent());
		Alert alert = driver.switchTo().alert();
		String alertText = alert.getText();
		alert.accept();
		Assertions.assertTrue(alertText.contains("Successfully deposited $5000.00 to account ACC" + accountId));


		// проверка на UI что деньги - зачислены
		WebElement depositMoneyButtonAgain = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='custom-btn action-btn shadow-custom' and contains(text(),'Deposit Money')]")));
		depositMoneyButtonAgain.click();

		WebElement chooseAnAccountFieldAgain = driver.findElement(By.xpath(".//*[@class='form-control account-selector']"));
		chooseAnAccountFieldAgain.click();

		Select selectAgain = new Select(chooseAnAccountFieldAgain);
		selectAgain.selectByVisibleText("ACC" + accountId + " (Balance: $5000.00)");
		WebElement optionSelectAgain = selectAgain.getFirstSelectedOption();
		String selectedOption = optionSelectAgain.getText();
		Assertions.assertTrue(selectedOption.contains("Balance: $5000.00"));
	}

	@AfterAll
	public static void driverQuit() {
		driver.quit();
	}
}
