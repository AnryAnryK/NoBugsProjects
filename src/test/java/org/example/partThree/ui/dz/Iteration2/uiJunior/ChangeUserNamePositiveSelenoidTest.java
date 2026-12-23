package org.example.partThree.ui.dz.Iteration2.uiJunior;

import org.example.partThree.api.dz.apiTestCaseDesign.Iteration2.apiSenior.randomizer.RandomData;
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
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

public class ChangeUserNamePositiveSelenoidTest {

	static String username = RandomData.getUsername();
	static String password = RandomData.getPassword();
	static String name = RandomData.getNewUsername10Plus10Characters();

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


		//ui-часть
		//авторизация на веб-форме
//		driver.get("http://169.254.115.25:3000/");
//		driver.get("http://host.docker.internal:3000/");  //работает только через него !!!!
		driver.get("http://172.30.224.1:3000/");    // или работает только через него !!!!
//		driver.get("http://192.168.1.70:3000/");  // если пишу UI-тесты с маминого компа
//		driver.get("http://192.168.65.254:3000/");
//		driver.get("http://192.168.1.6:3000/");
//		driver.get("http://127.0.0.1:3000/");

//		driver.get("http://localhost:3000/");

		WebElement usernameButtonLocator = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath(".//*[@placeholder='Username']")));
		usernameButtonLocator.sendKeys(username);

		WebElement passwordButtonLocator = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath(".//*[@placeholder='Password']")));
		passwordButtonLocator.sendKeys(password);

		WebElement loginButtonLocator = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='btn btn-primary w-100' and text()='Login']")));
		loginButtonLocator.click();
	}


	//ui-часть
//смена имени Пользователя на веб-форме (позитивный тест)
	@Test
	public void changeUserNameUiPositiveTest() {
		WebElement userProfile = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='user-name' and contains(text(),'Noname')]")));
		userProfile.click();

		WebElement enterNewNameField = wait.until(ExpectedConditions.elementToBeClickable(
				driver.findElement(By.xpath(".//*[@placeholder='Enter new name']"))));
		enterNewNameField.click();
		wait.until(ExpectedConditions.elementToBeClickable(enterNewNameField));
		enterNewNameField.sendKeys(name);


		WebElement saveChangesButton = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath(".//*[@class='btn btn-primary mt-3' and contains(text(),'Save Changes')]")));
		saveChangesButton.click();

		wait.until(ExpectedConditions.alertIsPresent());
		Alert alert = driver.switchTo().alert();
		String alertText = alert.getText();
		System.out.println("Alert text: " + alertText);
		alert.accept();
		Assertions.assertTrue(alertText.contains("Name updated successfully"),
				"Ожидался успешный апдейт имени, но alert: " + alertText + " | введённое имя: " + name);


		driver.navigate().refresh();

		WebElement updateUserProfile = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath(".//*[@class='user-name']")));
		wait.until(ExpectedConditions.textToBePresentInElement(updateUserProfile, name));

		String updatedName = updateUserProfile.getText();
		Assertions.assertTrue(updatedName.contains(name), "Имя изменилось на " + name);
	}

	@AfterAll
	public static void driverQuit() {
		driver.quit();
	}
}
