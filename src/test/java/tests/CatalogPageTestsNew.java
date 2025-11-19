package tests;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.CatalogPage;
import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.List;

public class CatalogPageTestsNew extends BaseTest {

    private CatalogPage catalogPage;

    @BeforeClass
    public void initPage() {
        catalogPage = new CatalogPage(driver);
        catalogPage.openHomePage();
    }

    @Test(priority = 1)
    @Description("Verify navigation to Catalogs page from hamburger menu")
    @Severity(SeverityLevel.CRITICAL)
    public void verifyCatalogNavigation() throws InterruptedException {
        catalogPage.clickHamburgerMenu();
        catalogPage.clickCatalogsLink();
        Assert.assertTrue(driver.getCurrentUrl().contains("/catalogs"),
                "❌ Catalogs page did not load properly.");
        Allure.step("🎯 Navigation to Catalogs page successful!");
    }

    @Test(priority = 2, dependsOnMethods = "verifyCatalogNavigation")
    @Description("Verify catalog count is displayed")
    @Severity(SeverityLevel.NORMAL)
    public void verifyCatalogCountDisplayed() {
        String count = catalogPage.getCatalogCount();
        Assert.assertFalse(count.isEmpty(), "❌ Catalog count not visible!");
        Allure.step("📊 Catalog count: " + count);
        Allure.addAttachment("Catalog Count", new ByteArrayInputStream(count.getBytes()));
    }

    @Test(priority = 3, dependsOnMethods = "verifyCatalogNavigation")
    @Description("Verify that catalogs load and more appear after scroll")
    @Severity(SeverityLevel.NORMAL)
    public void verifyCatalogVisibility() throws InterruptedException {
        int initial = catalogPage.getInitialCatalogCount();
        int afterScroll = catalogPage.scrollAndGetUpdatedCatalogCount();
        Assert.assertTrue(afterScroll >= initial, "❌ More catalogs not loaded after scroll!");
        Allure.step("✅ Initial: " + initial + ", After scroll: " + afterScroll);
    }

    @Test(priority = 4)
    @Description("Verify all filters are displayed after clicking filter button")
    @Severity(SeverityLevel.NORMAL)
    public void verifyAllFiltersDisplayed() throws InterruptedException {
        catalogPage.openFiltersPanel();
        List<String> filters = catalogPage.getFilterNames();
        Allure.step("🔹 Filters found: " + filters.size());
        filters.forEach(f -> Allure.step("• " + f));
        Assert.assertTrue(filters.size() >= 10, "❌ Expected at least 10 filters!");
    }

    @Test(priority = 5)
    @Description("Verify expanding first filter and listing available options")
    @Severity(SeverityLevel.NORMAL)
    public void verifyFirstFilterOptions() throws InterruptedException {
        List<String> options = catalogPage.getFirstFilterOptions();
        Allure.step("🔹 Options found: " + options.size());
        options.forEach(o -> Allure.step("• " + o));
        Assert.assertTrue(options.size() > 0, "❌ No options found under first filter!");
    }

//    @Test
//    public void verifyOpeningSpecificCatalog() {
//        try {
//            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));
//
//            // Step 1: Open homepage + cookies
//            driver.get("https://designcatalogs.com/");
//            try {
//                WebElement acceptBtn = wait.until(ExpectedConditions.elementToBeClickable(
//                        By.cssSelector("button#rcc-confirm-button")));
//                acceptBtn.click();
//                Allure.step("Cookies accepted.");
//            } catch (Exception e) {
//                Allure.step("Cookie popup not displayed.");
//            }
//
//            // Step 2: Navigate to catalogs page
//            driver.get("https://designcatalogs.com/catalogs");
//            Allure.step("Navigated to catalogs page.");
//
//            CatalogPage catalogPage = new CatalogPage(driver);
//            String target = "Ambiorix";
//
//            // Step 3: Open specific catalog
//            catalogPage.openSpecificCatalog(target);
//            Allure.step("Catalog opened: " + target);
//
//            // Step 4: NO MODAL — VERIFY REAL PAGE
//            WebElement description = wait.until(ExpectedConditions.visibilityOfElementLocated(
//                    By.xpath("//div[contains(@class,'catalog-description')]")
//            ));
//            Allure.step("Catalog description section loaded.");
//
//            // Step 5: Ensure text exists
//            boolean hasText = description.getText().trim().length() > 0;
//            Assert.assertTrue(hasText, "Catalog description is empty!");
//
//            Allure.step("Catalog description validated successfully.");
//
//        } catch (Exception e) {
//            Assert.fail("Error verifying catalog page content: " + e.getMessage());
//        }
//    }


}
