package tests;

import io.qameta.allure.Description;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;

import java.util.List;

public class CatalogPageTests {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        driver.get("https://designcatalogs.com/");
        System.out.println("🌐 Website opened successfully");
    }

    @Test(priority = 1)
    public void verifyCatalogsLinkNavigation() throws InterruptedException {
        // Step 1: Wait for hamburger icon
        WebElement hamburgerIcon = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//div[contains(@class,'hamburger-button_js')]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", hamburgerIcon);
        Thread.sleep(1000);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", hamburgerIcon);
        Allure.step("✅ Clicked on Hamburger icon");

        // Step 2: Wait for either nav menu or Catalogs link
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//nav")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[@href='/en/catalogs']"))
            ));
            Allure.step("✅ Navigation menu appeared");
        } catch (TimeoutException e) {
            Assert.fail("❌ Menu did not appear after clicking hamburger icon.");
        }

        // Step 3: Wait for Catalogs link to be clickable and click via JS
        WebElement catalogsLink = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//a[@href='/en/catalogs' and normalize-space(text())='Catalogs']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", catalogsLink);
        Thread.sleep(1000);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", catalogsLink);
        Allure.step("✅ Clicked on Catalogs link via JS");

        // Step 4: Verify Catalogs page loaded
        wait.until(ExpectedConditions.urlContains("/catalogs"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/catalogs"),
                "❌ Catalogs page did not load properly.");
        Allure.step("🎯 Navigation to Catalogs page successful!");
    }

    @Test(priority = 2, dependsOnMethods = "verifyCatalogsLinkNavigation")
    public void verifyCatalogCountDisplayed() {
        WebElement countText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//span[contains(@class,'filter-stats-text')]")));

        Assert.assertTrue(countText.isDisplayed(), "❌ Catalogs count text not displayed");

        String catalogCount = countText.getText().trim();
        Allure.step("✅ Catalogs count displayed: " + catalogCount);

        // Add to Allure report
        Allure.addAttachment("📊 Catalog Count", new ByteArrayInputStream(catalogCount.getBytes()));

        // Optionally log in the test description
        Allure.step("Catalogs count found on page: " + catalogCount);
    }


    @Test(priority = 3, dependsOnMethods = "verifyCatalogsLinkNavigation")
    public void verifyCatalogsAreVisible() throws InterruptedException {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//li[contains(@class,'ais-InfiniteHits-item')]")));

        List<WebElement> catalogItems = driver.findElements(
                By.xpath("//li[contains(@class,'ais-InfiniteHits-item')]"));
        Assert.assertTrue(catalogItems.size() > 0, "❌ No catalogs displayed on page");
        Allure.step("✅ Number of catalogs displayed initially: " + catalogItems.size());

        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 1500);");
        Thread.sleep(2000);

        List<WebElement> updatedCatalogs = driver.findElements(
                By.xpath("//li[contains(@class,'ais-InfiniteHits-item')]"));
        Assert.assertTrue(updatedCatalogs.size() >= catalogItems.size(), "❌ More catalogs not loaded after scroll");
        Allure.step("📄 Catalogs after scroll: " + updatedCatalogs.size());
        Allure.step("🎯 Catalogs are visible and loading properly!");
    }
    @Test(priority = 4, description = "Verify clicking the filter button and check all filters are displayed correctly (no scrolling)")
    @Description("Clicks the filter icon in Catalogs page, captures all filter names (without scrolling), prints count and details in Allure report")
    public void verifyAllFiltersDisplayed() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(40));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Step 1: Click on the Filter button
            WebElement filterButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("open-designcatalogs-filters-container")));
            filterButton.click();
            Allure.step("✅ Clicked on Filter icon successfully.");

            // Step 2: Wait for the filters container to be visible
            WebElement filterContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("designcatalogs-filters-container")));
            Allure.step("✅ Filters container is visible on screen.");

            // Give a short pause for filter options to render
            Thread.sleep(1500);

            // Step 3: Get all filter titles inside the container (without scrolling)
            List<WebElement> filterElements = filterContainer.findElements(
                    By.xpath(".//span[contains(@class,'fitler-option') and not(contains(text(),'FILTERS APPLIED'))]"));

            List<String> filterNames = new ArrayList<>();
            for (WebElement filter : filterElements) {
                String name = filter.getText().trim();

                // Fallback to JS textContent if getText() returns empty (off-screen filters)
                if (name.isEmpty()) {
                    try {
                        Object txt = js.executeScript("return arguments[0].textContent;", filter);
                        if (txt != null) {
                            name = txt.toString().trim();
                        }
                    } catch (Exception ignored) {
                    }
                }

                if (!name.isEmpty()) {
                    filterNames.add(name.toUpperCase());
                }
            }

            // Step 4: Log filters to Allure report
            Allure.step("🔹 Total Filters Found: " + filterNames.size());
            System.out.println("\n🔹 Total Filters Found: " + filterNames.size());

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < filterNames.size(); i++) {
                sb.append(i + 1).append(". ").append(filterNames.get(i)).append("\n");
            }

            Allure.step("📋 Filters Available:\n" + sb);
            Allure.step("📋 Filters Available:\n" + sb);

            // Step 5: Validation
            Assert.assertTrue(filterNames.size() >= 10,
                    "Expected at least 10 filters, but found: " + filterNames.size());

        } catch (Exception e) {
            Allure.step("❌ Error while verifying filters: " + e.getMessage());
            System.err.println("❌ Error while verifying filters: " + e.getMessage());
            Assert.fail("Error while verifying filters: " + e.getMessage());
        }
    }

    @Test(priority = 5, description = "Verify expanding first filter and capturing its available options")
    @Description("Expands the first filter (Brand market segment) and lists all available options with counts in Allure report")
    public void verifyFirstFilterOptions() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Step 1: Ensure filters container is visible
            WebElement filterContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("designcatalogs-filters-container")));
            Allure.step("✅ Filters container is open and visible.");

            // Step 2: Scroll to top of filter side only
            js.executeScript("arguments[0].scrollTop = 0;", filterContainer);
            Allure.step("⬆️ Scrolled to top of filter panel.");

            // Step 3: Locate and click 'Brand Market Segment' filter
            WebElement firstFilterButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("button.designcatalog-filter-brand_positioning")));
            js.executeScript("arguments[0].scrollIntoView(true);", firstFilterButton);
            Thread.sleep(1000);

            String filterTitle = firstFilterButton.getText().trim().toUpperCase();
            firstFilterButton.click();
            Allure.step("✅ Expanded first filter: " + filterTitle);

            // Step 4: Wait for any UL list under the filter section to appear
            // Using contains(text(),'Design') as a reference since it's known to appear
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//ul[contains(@class,'ais-RefinementList-list')]//label[contains(.,'Design')]")));

            Thread.sleep(1500); // brief pause for full render

            // Step 5: Get all visible label elements in *any* refinement list
            List<WebElement> optionLabels = driver.findElements(
                    By.xpath("//ul[contains(@class,'ais-RefinementList-list')]//label"));

            List<String> optionTexts = new ArrayList<>();
            for (WebElement label : optionLabels) {
                try {
                    String text = label.getText().trim();
                    if (!text.isEmpty()) {
                        optionTexts.add(text);
                    }
                } catch (Exception ignored) {
                }
            }

            // Step 6: Log captured options
            Allure.step("🔹 Total Options Found under '" + filterTitle + "': " + optionTexts.size());
            System.out.println("🔹 Total Options Found under '" + filterTitle + "': " + optionTexts.size());

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < optionTexts.size(); i++) {
                sb.append(i + 1).append(". ").append(optionTexts.get(i)).append("\n");
            }

            Allure.step("📋 Filter Options Available:\n" + sb);
            System.out.println("📋 Filter Options Available:\n" + sb);

            // Step 7: Validation
            Assert.assertTrue(optionTexts.size() > 0, "No options found under the filter: " + filterTitle);

        } catch (Exception e) {
            Allure.step("❌ Error while verifying first filter options: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Error while verifying first filter options: " + e.getMessage());
        }
    }
    @Test(priority = 6, description = "Verify opening specific catalog modal and its content")
    @Description("Opens catalog modal using catalog number, and verifies brand link, title, and library button")
    public void verifyOpeningSpecificCatalog() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(90));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Step 1: Navigate to catalog page
            driver.get("https://designcatalogs.com/catalogs");
            Allure.step("🌐 Navigated to Design Catalogs page.");

            // Step 2: Wait for catalog links to load
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("a.catalog-image-wrapper[data-catalog]")));
            Allure.step("✅ Catalog links loaded.");

            // Step 3: Click specific catalog using data-catalog
            String catalogNumber = "1873";
            WebElement catalogLink = driver.findElement(By.cssSelector(
                    "a.catalog-image-wrapper[data-catalog='" + catalogNumber + "']"));
            js.executeScript("arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", catalogLink);
            wait.until(ExpectedConditions.elementToBeClickable(catalogLink));
            js.executeScript("arguments[0].click();", catalogLink);
            Allure.step("🖱️ Clicked on catalog " + catalogNumber + " to open modal.");

            // Step 4: Wait for modal to appear
            WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("div.modal-catalog")));
            Allure.step("✅ Catalog modal is displayed successfully.");

            // Step 5: Verify Brand link
            WebElement brandLink = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(@class,'modal-catalog')]//a[contains(@href,'/en/brands/')]")));
            Assert.assertTrue(brandLink.isDisplayed(), "❌ Brand link not displayed.");
            Allure.step("🔗 Brand link is present: " + brandLink.getAttribute("href"));

            // Step 6: Verify Title
            WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'modal-catalog')]//p[contains(@class,'font-h4')]")));
            Assert.assertTrue(title.isDisplayed(), "❌ Catalog title not visible.");
            Allure.step("📝 Catalog title displayed: " + title.getText().trim());

            // Step 7: Verify Library button
            WebElement libraryBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@class,'modal-catalog')]//button[contains(@onclick,'drawCatalogLibrary')]")));
            Assert.assertTrue(libraryBtn.isDisplayed(), "❌ Library button not visible.");
            Allure.step("📚 Library button is present and clickable.");

            System.out.println("✅ Successfully opened catalog modal and verified content.");

        } catch (Exception e) {
            Allure.step("❌ Error verifying catalog modal content: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Error verifying catalog modal content: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("🧹 Browser closed successfully");
        }
    }
}
