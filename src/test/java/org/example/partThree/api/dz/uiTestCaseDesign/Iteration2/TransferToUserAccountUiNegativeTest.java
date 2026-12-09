package org.example.partThree.api.dz.uiTestCaseDesign.Iteration2;

import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static io.restassured.RestAssured.given;

public class TransferToUserAccountUiNegativeTest {

	static String username = "Aabbcc48n";
	static String password = "Aabbcc48n!";

	static String recipientName = "Vasya";
	static double amount = 10000.01;

	static String acc1;
	static String recipientAccountNumber;


	static WebDriver driver = new ChromeDriver();
	static WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	//api-часть
	//сознание пользователя
	@BeforeAll
	public static void authorizationUserUiPositiveTest() {
		given()
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.auth().preemptive().basic("admin", "admin")
				.log().all()
				.body("{\n" +
						"  \"username\": \"" + username + "\",\n" +
						"  \"password\": \"" + password + "\",\n" +
						"  \"role\": \"USER\"\n" +
						"}")
				.post("http://localhost:4111/api/v1/admin/users")
				.then()
				.log().all()
				.statusCode(HttpStatus.SC_CREATED)
				.assertThat()
				.body("username", Matchers.equalTo(username))
				.body("password", Matchers.not(Matchers.equalTo(password)))
				.body("role", Matchers.equalTo("USER"));

		given()
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.log().all()
				.auth().preemptive().basic(username, password)
				.get("http://localhost:4111/api/v1/customer/profile")
				.then()
				.log().all()
				.assertThat()
				.statusCode(HttpStatus.SC_OK)
				.body("id", Matchers.notNullValue())
				.body("username", Matchers.notNullValue())
				.body("password", Matchers.notNullValue())
				.body("role", Matchers.equalTo("USER"));

		//api-часть
		//создание 01 счёта пользователя
		acc1 =
		given()
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.auth().preemptive().basic(username, password)
				.log().all()
				.post("http://localhost:4111/api/v1/accounts")
				.then()
				.log().all()
				.assertThat()
				.body("id", Matchers.notNullValue())
				.body("accountNumber", Matchers.notNullValue())
				.body("balance", Matchers.notNullValue())
				.body("transactions", Matchers.notNullValue())
				.statusCode(HttpStatus.SC_CREATED)
				.extract().path("accountNumber");

		given()
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.auth().preemptive().basic(username, password)
				.log().all()
				.get("http://localhost:4111/api/v1/customer/accounts")
				.then()
				.log().all()
				.assertThat()
				.statusCode(HttpStatus.SC_OK)
				.body("id", Matchers.notNullValue())
				.body("accountNumber", Matchers.notNullValue())
				.body("balance", Matchers.notNullValue())
				.body("transactions", Matchers.notNullValue());

		//api-часть
		//создание 02 счёта пользователя
		recipientAccountNumber =
				given()
						.contentType(ContentType.JSON)
						.accept(ContentType.JSON)
						.auth().preemptive().basic(username, password)
						.log().all()
						.post("http://localhost:4111/api/v1/accounts")
						.then()
						.log().all()
						.assertThat()
						.body("id", Matchers.notNullValue())
						.body("accountNumber", Matchers.notNullValue())
						.body("balance", Matchers.notNullValue())
						.body("transactions", Matchers.notNullValue())
						.statusCode(HttpStatus.SC_CREATED)
						.extract().path("accountNumber");

		given()
				.contentType(ContentType.JSON)
				.accept(ContentType.JSON)
				.auth().preemptive().basic(username, password)
				.log().all()
				.get("http://localhost:4111/api/v1/customer/accounts")
				.then()
				.log().all()
				.assertThat()
				.statusCode(HttpStatus.SC_OK)
				.body("id", Matchers.notNullValue())
				.body("accountNumber", Matchers.notNullValue())
				.body("balance", Matchers.notNullValue())
				.body("transactions", Matchers.notNullValue());


		//ui-часть
		//авторизация на веб-форме
		driver.manage().window().maximize();
		driver.get("http://localhost:3000/");

		WebElement usernameButtonLocator = driver.findElement(By.xpath(".//*[@placeholder='Username']"));
		usernameButtonLocator.sendKeys(username);

		WebElement passwordButtonLocator = driver.findElement(By.xpath(".//*[@placeholder='Password']"));
		passwordButtonLocator.sendKeys(password);

		WebElement loginButtonLocator = driver.findElement(By.xpath(".//*[@class='btn btn-primary w-100' and text()='Login']"));
		loginButtonLocator.click();


		//ui-часть
		//депозит денег пользователем
		WebElement depositMoneyButton = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='custom-btn action-btn shadow-custom' and contains(text(),'Deposit Money')]")));
		depositMoneyButton.click();

		WebElement chooseAnAccountField = driver.findElement(By.xpath(".//*[@class='form-control account-selector']"));
		chooseAnAccountField.click();

		Select select = new Select(chooseAnAccountField);
		select.selectByIndex(0);

		WebElement enterAmountField = driver.findElement(By.xpath(".//*[@placeholder='Enter amount']"));
		enterAmountField.click();
		enterAmountField.sendKeys(String.valueOf(amount));

		WebElement depositButton = driver.findElement(By.xpath(".//*[@class='btn btn-primary shadow-custom mt-4']"));
		depositButton.click();

		wait.until(ExpectedConditions.alertIsPresent());
		Alert alert = driver.switchTo().alert();
		alert.accept();
	}

	@Test
	public void transferToUserAccountUiPositiveTest() {
		WebElement homeButton = driver.findElement(By.xpath(".//*[@class='btn btn-outline-primary position-fixed']"));
		homeButton.click();

		WebElement makeATransferButton = driver.findElement(By.xpath(".//*[@class='custom-btn action-btn shadow-custom' and contains(text(),'Make a Transfer')]"));
		makeATransferButton.click();

		WebElement selectYourAccountField = driver.findElement(By.xpath(".//*[@class='form-control account-selector']"));
		selectYourAccountField.click();

		Select select = new Select(selectYourAccountField);
		select.selectByIndex(0);

		WebElement recipientNameField = driver.findElement(By.xpath(".//*[@placeholder='Enter recipient name']"));
		recipientNameField.sendKeys(recipientName);

		WebElement recipientAccountNumberField = driver.findElement(By.xpath(".//*[@placeholder='Enter recipient account number']"));
		recipientAccountNumberField.sendKeys(recipientAccountNumber);

		WebElement amountField = driver.findElement(By.xpath(".//*[@placeholder='Enter amount']"));
		amountField.sendKeys(String.valueOf(amount));

		WebElement confirmCheckBox = driver.findElement(By.xpath(".//*[@id='confirmCheck']"));
		confirmCheckBox.click();

		WebElement sendTransferButton = driver.findElement(By.xpath(".//*[@class='btn-primary shadow-custom green-btn mt-4']"));
		sendTransferButton.click();

		Alert alert = driver.switchTo().alert();
		String alertText = alert.getText();

		Assertions.assertFalse(alertText.contains("Error: Transfer amount cannot exceed 10000"));
	}

	@AfterAll
	public static void driverQuit() {
		driver.quit();
	}
}
