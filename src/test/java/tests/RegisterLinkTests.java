package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class RegisterLinkTests {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test(description = "Verify register link and login flow works properly and profile appears after login")
    @Description("Clicks Activate/Register, navigates to login, logs in and verifies 'designfinder x Karthik' profile link")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyRegisterAndLoginFlow() throws InterruptedException {
        driver.get("https://designcatalogs.com/");

        // Click on Activate/Register link
        WebElement registerLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(@href,'/register') or contains(@href,'/en/register')]"))
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", registerLink);

        wait.until(ExpectedConditions.urlContains("register"));

        // ---- FIX: Scroll to "login here" and click via JS ----
        WebElement loginHere = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(@href,'/login')]"))
        );

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", loginHere);
        Thread.sleep(500); // small delay for animation
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", loginHere);

        // Wait for login page
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("login"),
                ExpectedConditions.presenceOfElementLocated(By.xpath("//p[contains(text(),'Login via email and password')]"))
        ));

        // Click on "Login via email and password"
        WebElement emailLoginOption = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//p[contains(text(),'Login via email and password')]"))
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", emailLoginOption);

        // Enter email
        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@name='email' and @placeholder='Email']"))
        );
        emailInput.clear();
        emailInput.sendKeys("karthik.dhanya@designheroes.com");

        // Enter password
        WebElement passwordInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@name='password' and @placeholder='Password']"))
        );
        passwordInput.clear();
        passwordInput.sendKeys("Aritha@123");

        // Click on Log in button
        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(normalize-space(.),'Log in')]"))
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", loginButton);

        // ==== Verify profile link appears with 'Karthik' ====
        By profileLinkLocator = By.xpath("//a[contains(@href,'/profile') and contains(normalize-space(.),'Karthik')]");
        WebElement profileLink = wait.until(ExpectedConditions.visibilityOfElementLocated(profileLinkLocator));

        Assert.assertTrue(profileLink.isDisplayed(), "Profile link not visible after login.");
        String profileText = profileLink.getText().trim();
        Assert.assertTrue(profileText.contains("Karthik"), "Expected profile to show 'Karthik' but was: " + profileText);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
