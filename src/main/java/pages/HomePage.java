package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class HomePage extends BasePage {

    private WebDriverWait wait;
    private JavascriptExecutor js;

    // Locators
    private By activateDesignfinderButton = By.xpath("//a[@href='/en/register']//p[contains(text(),'Activate your')]");
    private By hamburgerIcon = By.cssSelector("div.hamburger-button_js svg.burger-button");
    private By completeResourceHeading = By.xpath("//p[contains(@class, 'font-h3') and contains(text(),'The most complete resource')]");
    private By completeResourceParagraph = By.xpath("//p[contains(@class,'font-paragraph') and contains(.,'Designcatalogs is the most')]");
    private By applyHereButton = By.xpath("//a[contains(@class,'small-btn') and contains(text(),'Apply here')]");

    public HomePage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
    }

    @Step("Open DesignCatalogs homepage")
    public void openHomePage() {
        driver.get("https://designcatalogs.com/");
    }

    @Step("Get homepage title")
    public String getPageTitle() {
        return driver.getTitle();
    }

    @Step("Verify 'Activate your designfinder' button is visible")
    public boolean isActivateDesignfinderButtonVisible() {
        WebElement button = wait.until(ExpectedConditions.visibilityOfElementLocated(activateDesignfinderButton));
        return button.isDisplayed();
    }

    @Step("Verify hamburger icon is visible")
    public boolean isHamburgerIconVisible() {

        // ❌ Remove this — it is shrinking your browser
        // driver.manage().window().setSize(new Dimension(900, 700));

        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("header")));
        WebElement icon = wait.until(ExpectedConditions.visibilityOfElementLocated(hamburgerIcon));
        return icon.isDisplayed();
    }


    @Step("Verify 'The most complete resource' section is visible")
    public boolean isCompleteResourceSectionVisible() throws InterruptedException {
        // Scroll slowly to trigger lazy loading
        for (int i = 0; i < 5; i++) {
            js.executeScript("window.scrollBy(0, 500);");
            Thread.sleep(1000);
        }

        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(completeResourceHeading));
        js.executeScript("arguments[0].scrollIntoView(true);", heading);

        WebElement paragraph = wait.until(ExpectedConditions.visibilityOfElementLocated(completeResourceParagraph));
        WebElement applyButton = wait.until(ExpectedConditions.visibilityOfElementLocated(applyHereButton));

        return heading.isDisplayed() && paragraph.isDisplayed() && applyButton.isDisplayed();
    }
}
