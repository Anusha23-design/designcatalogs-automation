package tests;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.HomePage;

public class HomePageTestsNew extends BaseTest {

    private HomePage homePage;

    @BeforeClass
    public void initPage() {
        homePage = new HomePage(driver);
        homePage.openHomePage();
    }

    @Test(priority = 1, description = "Verify the homepage title is correct")
    @Description("Checks if DesignCatalogs homepage title matches expected text")
    @Severity(SeverityLevel.MINOR)
    public void verifyHomePageTitle() {
        String actualTitle = homePage.getPageTitle();
        String expectedTitle = "Designcatalogs"; // Adjust if necessary
        Allure.step("Page title: " + actualTitle);
        Assert.assertEquals(actualTitle, expectedTitle, "❌ Homepage title not as expected!");
    }

    @Test(priority = 2, description = "Verify 'Activate your designfinder' button is visible")
    @Description("Ensures the 'Activate your designfinder' button is displayed on homepage")
    @Severity(SeverityLevel.NORMAL)
    public void verifyActivateDesignfinderButtonPresence() {
        Assert.assertTrue(homePage.isActivateDesignfinderButtonVisible(),
                "'Activate your designfinder' button not visible!");
        Allure.step("✅ 'Activate your designfinder' button is displayed.");
    }

    @Test(priority = 3, description = "Verify hamburger icon is visible in mobile view")
    @Description("Ensures hamburger icon is present when screen is resized to mobile dimensions")
    @Severity(SeverityLevel.NORMAL)
    public void verifyHamburgerIconPresence() {
        Assert.assertTrue(homePage.isHamburgerIconVisible(), "❌ Hamburger icon not visible!");
        Allure.step("✅ Hamburger icon is present and visible on homepage.");
    }

    @Test(priority = 4, description = "Verify 'The most complete resource' section is visible")
    @Description("Scrolls through homepage to confirm 'The most complete resource' heading, paragraph, and 'Apply here' button are displayed")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyCompleteResourceSection() throws InterruptedException {
        Assert.assertTrue(homePage.isCompleteResourceSectionVisible(),
                "❌ 'The most complete resource' section not visible!");
        Allure.step("✅ 'The most complete resource' section verified successfully.");
    }
}
