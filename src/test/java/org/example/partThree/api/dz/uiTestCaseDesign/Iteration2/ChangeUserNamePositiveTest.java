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

public class ChangeUserNamePositiveTest {

	static String username = "Aabbcc16";
	static String password = "Aabbcc16!";
	static String name = "Aabbcc Aabbcc";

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
	//смена имени Пользователя на веб-форме (позитивный тест)
	@Test
	public void changeUserNameUiPositiveTest() {
		WebElement userProfile = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='user-name' and contains(text(),'Noname')]")));
		userProfile.click();

		WebElement enterNewNameField = driver.findElement(By.xpath(".//*[@placeholder='Enter new name']"));
		enterNewNameField.click();
		enterNewNameField.sendKeys(name);

		WebElement saveChangesButton = driver.findElement(By.xpath(".//*[@class='btn btn-primary mt-3' and contains(text(),'Save Changes')]"));
		saveChangesButton.click();

		wait.until(ExpectedConditions.alertIsPresent());
		Alert alert = driver.switchTo().alert();
		alert.accept();

		driver.navigate().refresh();

		WebElement updateUserProfile = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath(".//*[@class='user-name']")));
		wait.until(ExpectedConditions.textToBePresentInElement(updateUserProfile, name));

		String updatedName = updateUserProfile.getText();
		Assertions.assertTrue(updatedName.contains(name), "Имя не изменилось на " + name);
	}

	@AfterAll
	public static void driverQuit() {
		driver.quit();
	}
}
