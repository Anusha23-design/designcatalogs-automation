package pages;

import io.qameta.allure.Allure;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CatalogSearchPage {

    WebDriver driver;
    WebDriverWait wait;

    By searchIcon = By.id("search-catalogs-button");
    By clearSearchBtn = By.cssSelector("svg.ais-SearchBox-resetIcon");
    By searchInput = By.cssSelector("input.ais-SearchBox-input");
    By searchCloseBtn = By.id("classics-search-button-close");
    By firstCatalogTitle = By.cssSelector("div.catalog-content p.font-pos_3");

    public CatalogSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
    }

    public void pause() {
        try { Thread.sleep(800); } catch (Exception ignored) {}
    }

    public void clickSearchIcon() {
        wait.until(ExpectedConditions.elementToBeClickable(searchIcon)).click();
        log("Clicked on search icon");
    }

    public void clearSearchTextIfPresent() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(clearSearchBtn)).click();
            log("Cleared previous search text");
        } catch (Exception e) {
            log("Clear button not present — ignored");
        }
    }

    public void enterSearchText(String text) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(text);
        log("Entered search text: " + text);
        pause();
    }

    public void clickSearchAction() {
        wait.until(ExpectedConditions.elementToBeClickable(searchCloseBtn)).click();
        log("Clicked the search button");
    }

    public String getFirstDisplayedCatalogName() {
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(firstCatalogTitle));
        String catalogName = title.getText().trim();
        log("First displayed catalog name: " + catalogName);
        return catalogName;
    }

    private void log(String msg) {
        System.out.println(msg);
        Allure.step(msg);
    }
}
