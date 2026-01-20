package tests;

import io.qameta.allure.Allure;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CatalogSearchPage;

public class CatalogSearchTest extends BaseTest {

    @Test
    public void verifyCatalogSearch() {

        // ⭐ Navigate to catalogs page AFTER login
        driver.navigate().to("https://designcatalogs.com/catalogs");
        Allure.step("Navigated to Catalogs page");

        String searchText = "Embru - Garden Furniture / Classics / Design Collection";

        CatalogSearchPage cp = new CatalogSearchPage(driver);

        cp.clickSearchIcon();
        cp.clearSearchTextIfPresent();
        cp.enterSearchText(searchText);
        cp.clickSearchAction();

        String actualCatalogName = cp.getFirstDisplayedCatalogName();

        Allure.step("Comparing expected vs actual catalog name");
        System.out.println("Expected: " + searchText);
        System.out.println("Actual: " + actualCatalogName);

        Assert.assertEquals(actualCatalogName, searchText,
                "❌ First displayed catalog name does not match searched catalog name!");

        Allure.step("✔ Verified that searched catalog matches displayed catalog");
    }
}
