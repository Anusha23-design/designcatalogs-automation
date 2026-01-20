package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class RegisterPage extends BasePage {

    private WebDriverWait wait;
    private JavascriptExecutor js;

    // Locators
    private By registerLink = By.xpath("//a[contains(@href,'/register') or contains(@href,'/en/register')]");
    private By loginHereLink = By.xpath("//a[contains(@href,'/login')]");
    private By emailLoginOption = By.xpath("//p[contains(text(),'Login via email and password')]");
    private By emailField = By.xpath("//input[@name='email' and @placeholder='Email']");
    private By passwordField = By.xpath("//input[@name='password' and @placeholder='Password']");
    private By loginButton = By.xpath("//button[contains(normalize-space(.),'Log in')]");
    private By profileLink = By.xpath("//a[contains(@href,'/profile') and contains(normalize-space(.),'Karthik')]");

    public RegisterPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }

    @Step("Open Design Catalogs homepage")
    public void openHomePage() {
        driver.get("https://designcatalogs.com/");
    }

    @Step("Click on Activate/Register link")
    public void clickRegisterLink() {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(registerLink));
        js.executeScript("arguments[0].click();", element);
    }

    @Step("Click on 'Login here' link")
    public void clickLoginHere() throws InterruptedException {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(loginHereLink));
        js.executeScript("arguments[0].scrollIntoView(true);", element);
        Thread.sleep(500);
        js.executeScript("arguments[0].click();", element);
    }

    @Step("Click on 'Login via email and password'")
    public void clickEmailLoginOption() {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(emailLoginOption));
        js.executeScript("arguments[0].click();", element);
    }

    @Step("Enter email: {email}")
    public void enterEmail(String email) {
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
        emailInput.clear();
        emailInput.sendKeys(email);
    }

    @Step("Enter password")
    public void enterPassword(String password) {
        WebElement passwordInput = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    @Step("Click on 'Log in' button")
    public void clickLoginButton() {
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        js.executeScript("arguments[0].click();", loginBtn);
    }



    @Step("Verify profile link with 'Karthik' is visible")
    public boolean isProfileVisible() {
        WebElement profile = wait.until(ExpectedConditions.visibilityOfElementLocated(profileLink));
        return profile.isDisplayed() && profile.getText().contains("Karthik");
    }
}
