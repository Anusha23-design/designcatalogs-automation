package tests;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.openqa.selenium.JavascriptExecutor;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.List;


public class WeeklyCMS_BuyNowFilterTest {

    public void pause() {
        try {
            Thread.sleep(800);
        } catch (Exception e) {
        }
    }

    private void log(WebDriver driver, WebElement element, String message) {
        try {
            System.out.println("DEBUG: " + message);

            // Highlight the element
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].style.border='3px solid red'", element);

            Thread.sleep(800);
        } catch (Exception e) {
            System.out.println("DEBUG: Unable to highlight element → " + message);
        }
    }

    public void clearAllFilters(WebDriver driver, WebDriverWait wait, Actions actions) {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            while (true) {

                // Find all filter delete buttons
                List<WebElement> clearBtns = driver.findElements(
                        By.xpath("//span[contains(@class,'delete')]/span[@role='button']")
                );

                if (clearBtns.isEmpty()) {
                    System.out.println("✔ No filters found to clear.");
                    break;
                }

                WebElement btn = clearBtns.get(0);

                try {
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
                    Thread.sleep(300);

                    try {
                        btn.click();
                    } catch (Exception e) {
                        js.executeScript("arguments[0].click();", btn);
                    }

                    Thread.sleep(600);

                } catch (StaleElementReferenceException e) {
                    System.out.println("🔄 DOM updated, retrying…");
                    continue;
                }
            }

            System.out.println("✔ All filters cleared successfully!");

        } catch (Exception e) {
            System.out.println("❌ Failed to clear filters: " + e.getMessage());
        }

    }

    @Test(priority = 1)
    public void openAndClickFilters() {

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        Actions actions = new Actions(driver);

        driver.manage().window().maximize();

        // NEW URL
        driver.get("https://cms-new.designcatalogs.com/admin/content/pages");

        // LOGIN
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[placeholder='Email']")))
                .sendKeys("Karthik.dhanya@designstandard.ch");

        driver.findElement(By.cssSelector("input[placeholder='Password']"))
                .sendKeys("Aritha@123");

        wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button//span[text()='Sign In']")))
                .click();

        wait.until(ExpectedConditions.urlContains("/admin/content/pages"));
        pause();

        // CLICK FILTER ICON
        WebElement filterIcon = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("i[data-icon='filter_list']"))
        );
        filterIcon.click();
        pause();

        // CLEAR OLD FILTERS
        clearAllFilters(driver, wait, actions);
        // APPLY BOTH FILTERS
        buynowFilter(driver, wait);
        waitForPagesTableToLoad(driver);
        System.out.println("✔ Filter applied & data fully loaded");

// WAIT for results table to load
        pause();

// NOW EXTRACT TO EXCEL
        try {
            extractFilteredPagesToExcel(driver);
        } catch (Exception e) {
            System.out.println("❌ Excel extraction failed → " + e.getMessage());
        }

    }
    public void buynowFilter(WebDriver driver, WebDriverWait wait) {
        JavascriptExecutor js = (JavascriptExecutor) driver;

// 7. Add First Filter → Original URL → Isn’t Empty
// ------------------------------

// Click "Add Filter"
        WebElement addFilterBtn2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(text(),'Add Filter')]")
        ));
        js.executeScript("arguments[0].click();", addFilterBtn2);
        pause();

// Type "Original URL" in search box
        WebElement filterSearch2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//input[@placeholder='Search'])[last()]")
        ));
        filterSearch2.sendKeys("Origin URL Is");
        pause();

// Select "Origin URL" (rendered as <mark>Origin</mark> URL)
        WebElement originalUrlIsBuyNowOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'v-list-item-content')]//div[contains(normalize-space(.),'Origin URL Is')]")
        ));
        js.executeScript("arguments[0].click();", originalUrlIsBuyNowOption);
        pause();

// Click checkbox AFTER comparator for Origin URL Is Buy Now Link
        WebElement buyNowCheckbox = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath(
                        "//div[contains(@class,'v-menu') and contains(@class,'comparator')]" +
                                "/following-sibling::span[contains(@class,'v-icon') and contains(@class,'has-click')]"
                )
        ));

        js.executeScript("arguments[0].scrollIntoView({block:'center'});", buyNowCheckbox);
        pause();
        js.executeScript("arguments[0].click();", buyNowCheckbox);
        pause();

        System.out.println("✔ Buy Now Link checkbox enabled successfully!");

    }

    public void extractFilteredPagesToExcel(WebDriver driver) throws Exception {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("table tbody tr")
        ));

        List<WebElement> rows = driver.findElements(By.cssSelector("table tbody tr"));

        if (rows.isEmpty()) {
            System.out.println("❌ No filtered BuyNow pages found !");
            return;
        }

        // ✅ Use shared weekly workbook
        WeeklyExcelManager.initWorkbook();
        XSSFWorkbook workbook = WeeklyExcelManager.workbook;
        XSSFSheet sheet = WeeklyExcelManager.sheet;
        int rowIndex = WeeklyExcelManager.rowIndex;   // ← CONTINUE from previous test
        if (rowIndex == 0) {
            Row header = sheet.createRow(rowIndex++);
            header.createCell(0).setCellValue("SL No");
            header.createCell(1).setCellValue("Page ID");
            header.createCell(2).setCellValue("Catalog ID");
            header.createCell(3).setCellValue("Title");
            header.createCell(4).setCellValue("Raw Text");
        }


        int slNo = rowIndex == 0 ? 1 : rowIndex;


        // Helper lambda (unchanged)
        java.util.function.BiFunction<WebElement, String, String> getFieldText = (rowElem, selector) -> {
            try {
                WebElement el = rowElem.findElement(By.cssSelector(selector));
                String t = el.getText();
                return t == null ? "" : t.trim();
            } catch (NoSuchElementException ex) {
                try {
                    List<WebElement> cols = rowElem.findElements(By.tagName("td"));
                    int fallbackIndex = 0;

                    if (selector.contains("pages") && selector.contains("id")) fallbackIndex = 4;
                    else if (selector.contains("catalogs") && selector.contains("id")) fallbackIndex = 5;
                    else if (selector.contains("title")) fallbackIndex = 6;
                    else if (selector.contains("raw_text")) fallbackIndex = 7;

                    if (cols.size() > fallbackIndex) {
                        return cols.get(fallbackIndex).getText().trim();
                    }
                } catch (Exception ignore) {}
                return "";
            }
        };

        // Extract rows
        for (WebElement row : rows) {

            List<WebElement> cols = row.findElements(By.tagName("td"));
            if (cols.size() < 4) continue;

            String pageId = getFieldText.apply(row,
                    "div.display-formatted[collection='pages'][field='id'] .value");
            String catalogId = getFieldText.apply(row,
                    "div.display-formatted[collection='catalogs'][field='id'] .value");
            String title = getFieldText.apply(row,
                    "div.display-formatted[collection='catalogs'][field='title'] .value");
            String rawText = getFieldText.apply(row,
                    "div.display-formatted[collection='pages'][field='raw_text'] .value");

            title = title.replaceAll("\\s+", " ").trim();
            rawText = rawText.replaceAll("\\s+", " ").trim();

            Row excelRow = sheet.createRow(rowIndex++);
            excelRow.createCell(0).setCellValue(slNo++);
            excelRow.createCell(1).setCellValue(pageId);
            excelRow.createCell(2).setCellValue(catalogId);
            excelRow.createCell(3).setCellValue(title);
            excelRow.createCell(4).setCellValue(rawText);
        }

        for (int c = 0; c < 5; c++) sheet.autoSizeColumn(c);

        // ✅ IMPORTANT: persist rowIndex for next test
        WeeklyExcelManager.rowIndex = rowIndex;

        System.out.println("✅ BuyNow data appended. Current rowIndex = " + rowIndex);
    }

    public void waitForPagesTableToLoad(WebDriver driver) {

        int oldCount = driver.findElements(By.cssSelector("table tbody tr")).size();
        long startTime = System.currentTimeMillis();

        while (true) {

            List<WebElement> rows = driver.findElements(By.cssSelector("table tbody tr"));
            int newCount = rows.size();

            // Table updated when row count changes and > 0
            if (newCount != oldCount && newCount > 0) {
                System.out.println("✔ Table refreshed → Old: " + oldCount + ", New: " + newCount);
                break;
            }

            // Timeout 35 seconds
            if (System.currentTimeMillis() - startTime > 35000) {
                System.out.println("⚠ Timeout: Table did not refresh. Using latest available data.");
                break;
            }

            try { Thread.sleep(500); } catch (Exception ignored) {}
        }

        try { Thread.sleep(1200); } catch (Exception ignored) {}
    }
    @Test(priority = 3)
    public void finalizeWeeklyExcel() {
        WeeklyExcelManager.saveAndClose();
    }

}

