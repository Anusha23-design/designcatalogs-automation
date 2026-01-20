package tests;

import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import pages.RegisterPage;
import java.time.Duration;

public class BaseTest {
    protected static WebDriver driver; // ✅ static so all tests share one browser session

    @BeforeSuite
    @Step("Setup browser and perform login before running all tests")
    public void setUpSuite() throws InterruptedException {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));

        // ✅ Perform login once here
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.openHomePage();
        registerPage.clickRegisterLink();
        registerPage.clickLoginHere();
        registerPage.clickEmailLoginOption();
        registerPage.enterEmail("karthik.dhanya@designheroes.com");
        registerPage.enterPassword("Aritha@123");
        registerPage.clickLoginButton();
        // ⭐ IMPORTANT FIX ⭐
        driver.navigate().to("https://designcatalogs.com/en/");
        Thread.sleep(1500);

        System.out.println("✅ Logged in successfully — session ready for all tests.");
    }

    @AfterSuite
    @Step("Close browser after all tests")
    public void tearDownSuite() {
        if (driver != null) {
            driver.quit();
            System.out.println("🧹 Browser closed after suite.");
        }
    }
}
