package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CatalogPage extends BasePage {

    private WebDriverWait wait;
    private JavascriptExecutor js;

    // Locators
    private By hamburgerIcon = By.xpath("//div[contains(@class,'hamburger-button_js')]");
    private By catalogsLink = By.xpath("//a[@href='/en/catalogs' and normalize-space(text())='Catalogs']");
    private By catalogCountText = By.xpath("//span[contains(@class,'filter-stats-text')]");
    private By catalogItems = By.xpath("//li[contains(@class,'ais-InfiniteHits-item')]");
    private By filterButton = By.id("open-designcatalogs-filters-container");
    private By filterContainer = By.id("designcatalogs-filters-container");
    private By firstFilterButton = By.cssSelector("button.designcatalog-filter-brand_positioning");

    public CatalogPage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        this.js = (JavascriptExecutor) driver;
    }

    @Step("Open Design Catalogs homepage")
    public void openHomePage() {
        driver.get("https://designcatalogs.com/");
    }

    @Step("Click hamburger icon to open navigation menu")
    public void clickHamburgerMenu() throws InterruptedException {
        WebElement icon = wait.until(ExpectedConditions.presenceOfElementLocated(hamburgerIcon));
        js.executeScript("arguments[0].scrollIntoView(true);", icon);
        Thread.sleep(1000);
        js.executeScript("arguments[0].click();", icon);
    }

    @Step("Click on 'Catalogs' link from navigation")
    public void clickCatalogsLink() throws InterruptedException {
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(catalogsLink));
        js.executeScript("arguments[0].scrollIntoView(true);", link);
        Thread.sleep(1000);
        js.executeScript("arguments[0].click();", link);
        wait.until(ExpectedConditions.urlContains("/catalogs"));
    }

    @Step("Get catalog count text displayed on the page")
    public String getCatalogCount() {
        WebElement countText = wait.until(ExpectedConditions.visibilityOfElementLocated(catalogCountText));
        return countText.getText().trim();
    }

    @Step("Get visible catalog count before scrolling")
    public int getInitialCatalogCount() {
        wait.until(ExpectedConditions.presenceOfElementLocated(catalogItems));
        return driver.findElements(catalogItems).size();
    }

    @Step("Scroll down to load more catalogs")
    public int scrollAndGetUpdatedCatalogCount() throws InterruptedException {
        js.executeScript("window.scrollBy(0, 1500);");
        Thread.sleep(2000);
        return driver.findElements(catalogItems).size();
    }

    @Step("Click on Filter button to open filters panel")
    public void openFiltersPanel() {
        WebElement filterBtn = wait.until(ExpectedConditions.elementToBeClickable(filterButton));
        filterBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(filterContainer));
    }

    @Step("Get list of filter names visible (no scrolling)")
    public List<String> getFilterNames() throws InterruptedException {
        Thread.sleep(1500);
        WebElement container = wait.until(ExpectedConditions.visibilityOfElementLocated(filterContainer));
        List<WebElement> filters = container.findElements(
                By.xpath(".//span[contains(@class,'fitler-option') and not(contains(text(),'FILTERS APPLIED'))]"));

        List<String> filterNames = new ArrayList<>();
        for (WebElement el : filters) {
            String name = el.getText().trim();
            if (name.isEmpty()) {
                try {
                    Object txt = js.executeScript("return arguments[0].textContent;", el);
                    if (txt != null) name = txt.toString().trim();
                } catch (Exception ignored) {
                }
            }
            if (!name.isEmpty()) filterNames.add(name.toUpperCase());
        }
        return filterNames;
    }

    @Step("Expand first filter and capture all available options")
    public List<String> getFirstFilterOptions() throws InterruptedException {
        WebElement container = wait.until(ExpectedConditions.visibilityOfElementLocated(filterContainer));
        js.executeScript("arguments[0].scrollTop = 0;", container);

        WebElement firstFilter = wait.until(ExpectedConditions.elementToBeClickable(firstFilterButton));
        js.executeScript("arguments[0].scrollIntoView(true);", firstFilter);
        Thread.sleep(1000);
        firstFilter.click();

        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//ul[contains(@class,'ais-RefinementList-list')]")));

        List<WebElement> optionLabels = driver.findElements(
                By.xpath("//ul[contains(@class,'ais-RefinementList-list')]//label"));
        List<String> optionTexts = new ArrayList<>();

        for (WebElement label : optionLabels) {
            String text = label.getText().trim();
            if (!text.isEmpty()) optionTexts.add(text);
        }
        return optionTexts;
    }

//    @Step("Open specific catalog page by data-source: {targetDataSource}")
//    public void openSpecificCatalog(String targetDataSource) throws InterruptedException {
//
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
//        JavascriptExecutor js = (JavascriptExecutor) driver;
//
//        // Step 1: Go to catalogs page
//        driver.get("https://designcatalogs.com/catalogs");
//        System.out.println("DEBUG: Navigated to catalogs listing page.");
//
//        wait.until(ExpectedConditions.visibilityOfElementLocated(
//                By.cssSelector("img.catalog-image-source")
//        ));
//
//        // Step 2: Scroll and find target item
//        WebElement targetImage = null;
//        int scrolls = 0;
//
//        while (scrolls < 20) {
//            try {
//                targetImage = driver.findElement(By.xpath(
//                        "//img[@class='catalog-image-source' and @data-source='" + targetDataSource + "']"
//                ));
//
//                if (targetImage.isDisplayed()) {
//                    System.out.println("DEBUG: Target catalog FOUND on scroll #" + scrolls);
//                    break;
//                }
//
//            } catch (Exception ignored) {}
//
//            js.executeScript("window.scrollBy(0, 900);");
//            Thread.sleep(600);
//            scrolls++;
//        }
//
//        if (targetImage == null) {
//            throw new RuntimeException("ERROR: Target catalog image NOT FOUND!");
//        }
//
//        js.executeScript("arguments[0].scrollIntoView({block:'center'});", targetImage);
//        Thread.sleep(600);
//
//        // FIXED CLICK LOGIC (new DOM uses <a> parent wrapper)
//        WebElement parentLink = targetImage.findElement(
//                By.xpath("./ancestor::div[contains(@class,'catalog-card')]//a[contains(@href,'/catalog/')]")
//        );
//
//        wait.until(ExpectedConditions.elementToBeClickable(parentLink));
//        js.executeScript("arguments[0].click();", parentLink);
//
//        System.out.println("DEBUG: Clicked catalog. URL now: " + driver.getCurrentUrl());
//
//        // New design = DIRECT PAGE, NOT MODAL!
//        By catalogDescription = By.xpath("//div[contains(@class,'catalog-description')]");
//
//        System.out.println("DEBUG: Waiting for catalog description...");
//        wait.until(ExpectedConditions.visibilityOfElementLocated(catalogDescription));
//
//        System.out.println("DEBUG: Catalog page loaded successfully.");
//    }

}