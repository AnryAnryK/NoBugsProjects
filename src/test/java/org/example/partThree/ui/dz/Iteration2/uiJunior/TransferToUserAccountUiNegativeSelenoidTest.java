package org.example.partThree.ui.dz.Iteration2.uiJunior;

import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.models.DepositRequest;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.BoundaryValues;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.RandomData;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateAccountByUserStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.CreateUserByAdminStep;
import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.DepositStep;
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

import static org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.Generate.generate;
import static org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.requests.steps.repeat.Repeat.repeat;

public class TransferToUserAccountUiNegativeSelenoidTest {

	static String username = RandomData.getUsername();
	static String password = RandomData.getPassword();

	static String recipientName = RandomData.getNewUsername10Plus10Characters();
	static double amount = RandomData.getAmountMore10000();

	static long acc1;
	static String recipientAccountNumber;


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
		//создание 01 счёта пользователя
		CreateAccountByUserStep createAccountByUserStep01 = new CreateAccountByUserStep(username, password);
		createAccountByUserStep01.createAccountByUser();
		acc1 = createAccountByUserStep01.accountId;


		//api-часть
		//создание 02 счёта пользователя
		CreateAccountByUserStep createAccountByUserStep02 = new CreateAccountByUserStep(username, password);
		createAccountByUserStep02.createAccountByUser();
		recipientAccountNumber = "ACC" + createAccountByUserStep02.accountId;


		//ui-часть
		//авторизация на веб-форме
		driver.manage().window().maximize();
//		driver.get("http://host.docker.internal:3000/");  //работает только через него !!!!
		driver.get("http://172.30.224.1:3000/");    // или работает только через него !!!!

		WebElement usernameButtonLocator = driver.findElement(By.xpath(".//*[@placeholder='Username']"));
		usernameButtonLocator.sendKeys(username);

		WebElement passwordButtonLocator = driver.findElement(By.xpath(".//*[@placeholder='Password']"));
		passwordButtonLocator.sendKeys(password);

		WebElement loginButtonLocator = driver.findElement(By.xpath(".//*[@class='btn btn-primary w-100' and text()='Login']"));
		loginButtonLocator.click();


		//api-часть
		//депозит денег пользователем
		repeat(3, () -> {
			DepositRequest deposit = generate(
					DepositRequest.class,
					DepositRequest::setId, acc1,
					DepositRequest::setBalance, BoundaryValues.BALANCE_5000_00.getBoundaryValue());
			new DepositStep(username, password).addDeposit(deposit);
		});
	}

	@Test
	public void transferToUserAccountUiNegativeTest() {
		WebElement makeATransferButton = driver.findElement(By.xpath(".//*[@class='custom-btn action-btn shadow-custom' and contains(text(),'Make a Transfer')]"));
		makeATransferButton.click();

		WebElement selectYourAccountField = driver.findElement(By.xpath(".//*[@class='form-control account-selector']"));
		selectYourAccountField.click();

		Select select = new Select(selectYourAccountField);
		select.selectByValue(String.valueOf(acc1));

		WebElement recipientNameField = driver.findElement(By.xpath(".//*[@placeholder='Enter recipient name']"));
		recipientNameField.sendKeys(recipientName);

		WebElement recipientAccountNumberField = driver.findElement(By.xpath(".//*[@placeholder='Enter recipient account number']"));
		recipientAccountNumberField.sendKeys(String.valueOf(recipientAccountNumber));

		WebElement amountField = driver.findElement(By.xpath(".//*[@placeholder='Enter amount']"));
		amountField.sendKeys(String.valueOf(amount));

		WebElement confirmCheckBox = driver.findElement(By.xpath(".//*[@id='confirmCheck']"));
		confirmCheckBox.click();

		WebElement sendTransferButton = driver.findElement(By.xpath(".//*[@class='btn-primary shadow-custom green-btn mt-4']"));
		sendTransferButton.click();

		Alert alert = wait.until(ExpectedConditions.alertIsPresent());
		String alertText = alert.getText();
		System.out.println("REAL ALERT TEXT: [" + alertText + "]");

		Assertions.assertTrue(alertText.contains("Error: Transfer amount cannot exceed 10000"));
	}

	@AfterAll
	public static void driverQuit() {
		driver.quit();
	}
}
