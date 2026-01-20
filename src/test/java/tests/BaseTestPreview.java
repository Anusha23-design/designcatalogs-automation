package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.time.Duration;

public class BaseTestPreview {

    protected static WebDriver driver;
    protected static WebDriverWait wait;

    public static final String PREVIEW_BASE =
            "https://preview.designcatalogs.com";

    @BeforeSuite
    public void setUpSuite() {

        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // 1️⃣ Initial load WITH nginx auth
        driver.get(PREVIEW_BASE + "/login");

        // 2️⃣ Click "Login via email and password"
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//p[contains(text(),'Login via email and password')]")
        )).click();

        // 3️⃣ Enter credentials
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("email")))
                .sendKeys("shilpaCPreview@mailinator.com");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password")))
                .sendKeys("Shilpa@123");

        // 4️⃣ Login
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Log in']")
        )).click();

        // 5️⃣ WAIT for homepage element (NOT URL)
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//header")   // homepage header exists only after login
        ));

        System.out.println("✅ Login successful, staying on same session");
    }

    @AfterSuite
    public void tearDownSuite() {
        if (driver != null) driver.quit();
    }
}

