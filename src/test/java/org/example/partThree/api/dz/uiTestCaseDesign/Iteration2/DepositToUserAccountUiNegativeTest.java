package org.example.partThree.api.dz.uiTestCaseDesign.Iteration2;

import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static io.restassured.RestAssured.given;

public class DepositToUserAccountUiNegativeTest {
	static String username = "Aabbcc22n";
	static String password = "Aabbcc22n!";

	static WebDriver driver = new ChromeDriver();
	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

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
		//создание счёта пользователя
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
				.statusCode(HttpStatus.SC_CREATED);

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
		enterAmountField.sendKeys("5000.01");

		WebElement depositButton = driver.findElement(By.xpath(".//*[@class='btn btn-primary shadow-custom mt-4']"));
		depositButton.click();

		Alert alert = driver.switchTo().alert();
		String alertText = alert.getText();
		System.out.println("Текст алерта: " + alertText);

		Assertions.assertTrue(alertText.contains("Please deposit less or equal to 5000$"));
		alert.accept();

	}
	@AfterAll
	public static void driverQuit () {
		driver.quit();
	}
}
