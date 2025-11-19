package tests;

import io.qameta.allure.Allure;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

public class HomePageTests {

    WebDriver driver;

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://designcatalogs.com/");
    }

    @Test
    public void verifyHomePageTitle() {
        String actualTitle = driver.getTitle();
        String expectedTitle = "Designcatalogs"; // Adjust if needed
        Allure.step("Page title: " + actualTitle);
        Assert.assertEquals(actualTitle, expectedTitle, "Homepage title not as expected!");
    }

    @Test
    public void verifyActivateDesignfinderButtonPresence() {
        WebElement activateButton = driver.findElement(
                By.xpath("//a[@href='/en/register']//p[contains(text(),'Activate your')]")
        );
        Assert.assertTrue(activateButton.isDisplayed(),
                "'Activate your designfinder' button is not visible on the homepage!");
        Allure.step("✅ 'Activate your designfinder' button is displayed.");
    }
    @Test

    public void verifyHamburgerIconPresence() {
        // Resize window to ensure responsive mode (mobile view)
        driver.manage().window().setSize(new Dimension(900, 700));

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Wait for header to be loaded first
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("header")));

        // Now locate the hamburger icon using CSS
        By hamburgerLocator = By.cssSelector("div.hamburger-button_js svg.burger-button");

        WebElement hamburgerIcon = wait.until(ExpectedConditions.presenceOfElementLocated(hamburgerLocator));

        Assert.assertTrue(hamburgerIcon.isDisplayed(), "❌ Hamburger icon is not visible on the homepage!");
        Allure.step("✅ Hamburger icon is present and visible on the homepage.");
    }
    @Test
    public void verifyCompleteResourceSection() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Scroll slowly to ensure lazy load happens
        for (int i = 0; i < 5; i++) {
            js.executeScript("window.scrollBy(0, 500);");
            try {
                Thread.sleep(1000); // small pause to let content load
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Wait for the heading
        By headingLocator = By.xpath("//p[contains(@class, 'font-h3') and contains(text(),'The most complete resource')]");
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(headingLocator));
        Assert.assertTrue(heading.isDisplayed(), "❌ Heading 'The most complete resource:' not found!");

        // Now scroll the heading into exact view
        js.executeScript("arguments[0].scrollIntoView(true);", heading);

        // Locate paragraph using class and partial text
        By paragraphLocator = By.xpath("//p[contains(@class,'font-paragraph') and contains(.,'Designcatalogs is the most')]");
        WebElement paragraph = wait.until(ExpectedConditions.visibilityOfElementLocated(paragraphLocator));
        Assert.assertTrue(paragraph.isDisplayed(), "❌ Paragraph text not found below heading!");

        // Verify 'Apply here' button presence
        By applyButtonLocator = By.xpath("//a[contains(@class,'small-btn') and contains(text(),'Apply here')]");
        WebElement applyButton = wait.until(ExpectedConditions.visibilityOfElementLocated(applyButtonLocator));
        Assert.assertTrue(applyButton.isDisplayed(), "❌ 'Apply here' button not visible!");

        Allure.step("✅ 'The most complete resource' section with paragraph and Apply button is visible on the homepage.");
    }






    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
