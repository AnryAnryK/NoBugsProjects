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

public class ChangeUserNameWithDigitNegativeSelenoidTest {
	static String username = RandomData.getUsername();
	static String password = RandomData.getPassword();
	static String wrongname = "Aabbcc1 Aabbcc1";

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
		//сознание пользователя

		CreateUserByAdminStep createUserByAdminStep = new CreateUserByAdminStep();
		createUserByAdminStep.createUserByAdmin();
		username = createUserByAdminStep.username;
		password = createUserByAdminStep.password;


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

		Assertions.assertTrue(alertText.contains("Name must contain two words with letters only"), "Текст алерта! Получено: " + alertText);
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
