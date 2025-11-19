package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.RegisterPage;

public class RegisterLinkTestsNew extends BaseTest {

    @Test(description = "Verify register link and login flow works properly and profile appears after login")
    @Description("Clicks Activate/Register, navigates to login, logs in and verifies 'designfinder x Karthik' profile link")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyRegisterAndLoginFlow() throws InterruptedException {
        RegisterPage registerPage = new RegisterPage(driver);

        registerPage.openHomePage();
        registerPage.clickRegisterLink();
        registerPage.clickLoginHere();
        registerPage.clickEmailLoginOption();
        registerPage.enterEmail("karthik.dhanya@designheroes.com");
        registerPage.enterPassword("Aritha@123");
        registerPage.clickLoginButton();

        Assert.assertTrue(registerPage.isProfileVisible(), "Profile link not visible or incorrect after login.");
    }
}
