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
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static io.restassured.RestAssured.given;

public class ChangeUserNameNegativeTest {

	static String username = "Aabbcc18n";
	static String password = "Aabbcc18n!";
	static String wrongname = "Aabbcc1 Aabbcc1";

	static WebDriver driver = new ChromeDriver();
	WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

	//api-часть
	//сознание пользователя
	@BeforeAll
	public static void authorizationUserUi() {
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
	//смена имени Пользователя на веб-форме (негативный тест)
	@Test
	public void changeUserNameUiNegativeTest() {
		WebElement userProfile = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='user-name' and contains(text(),'Noname')]")));
		userProfile.click();

		WebElement enterNewNameField = driver.findElement(By.xpath(".//*[@placeholder='Enter new name']"));
		enterNewNameField.click();
		enterNewNameField.clear();
		enterNewNameField.sendKeys(wrongname);

		WebElement saveChangesButton = driver.findElement(By.xpath(".//*[@class='btn btn-primary mt-3' and contains(text(),'Save Changes')]"));
		saveChangesButton.click();

		wait.until(ExpectedConditions.alertIsPresent());
		Alert alert = driver.switchTo().alert();

		String alertText = alert.getText();
		System.out.println("Текст алерта: " + alertText);

		Assertions.assertFalse(alertText.contains("Name must contain two words with letters only"), "Неверный текст алерта! Получено: " + alertText);
		alert.accept();

		WebElement updateUserProfile = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath(".//*[@class='user-name']")));

		String currentName = updateUserProfile.getText();
		Assertions.assertFalse(currentName.contains(wrongname), "Имя не изменилось на неверное: " + wrongname);
	}

	@AfterAll
	public static void driverQuit() {
		driver.quit();
	}
}
