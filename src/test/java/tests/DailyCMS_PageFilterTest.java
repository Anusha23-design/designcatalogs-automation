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
import java.time.LocalDate;
import java.util.List;


public class DailyCMS_PageFilterTest {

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
        addDateUpdatedFilter(driver, wait);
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
    public void addDateUpdatedFilter(WebDriver driver, WebDriverWait wait) {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            try {
                // 1. Click "Add Filter"
                WebElement addFilterBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(),'Add Filter')]")
                ));
                js.executeScript("arguments[0].click();", addFilterBtn);
                pause();

                // 2. Type "Date Updated" in search box
                WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@placeholder='Search']")
                ));
                searchBox.sendKeys("Date Updated");
                pause();

                // 3. Select Date Updated from dropdown
                WebElement dateUpdatedOption = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//mark[contains(text(),'Date Updated')]")
                ));
                js.executeScript("arguments[0].click();", dateUpdatedOption);
                pause();

                // Condition dropdown
                WebElement conditionDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'inline-display')]")));
                conditionDropdown.click();
                pause();

                // Select "Is between"
                WebElement isBetweenOption = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[@class='item-text' and text()='Is between']")));
                isBetweenOption.click();
                pause();

// FIRST DATE → Yesterday @ 08:00
// ---------------------------

// Open first calendar
                WebElement firstCal = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("(//i[@data-icon='event'])[1]")
                ));
                js.executeScript("arguments[0].click();", firstCal);
                pause();

// Select yesterday
                LocalDate yest = LocalDate.now().minusDays(1);
                String yDay = String.valueOf(yest.getDayOfMonth());

                WebElement yDate = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(@class,'flatpickr-day') and text()='" + yDay + "']")
                ));
                js.executeScript("arguments[0].click();", yDate);
                pause();

// Set time → 08:00 via JS (prevents Flatpickr override)
                js.executeScript(
                        "const h=document.querySelector('input.flatpickr-hour'); h.value='08'; h.dispatchEvent(new Event('input',{bubbles:true}));"
                );
                js.executeScript(
                        "const m=document.querySelector('input.flatpickr-minute'); m.value='00'; m.dispatchEvent(new Event('input',{bubbles:true}));"
                );

// 🔒 VERY IMPORTANT → Lock the first date so it won’t change later
                js.executeScript("document.activeElement.blur();");
                pause();


                // ---------------------------
                // 6. Second Date → Today (Do NOT change time)
// ---------------------------

// Open second calendar
                WebElement secondCalendar = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("(//i[@data-icon='event'])[2]")
                ));
                js.executeScript("arguments[0].click();", secondCalendar);
                pause();

// Select today's date ONLY (no time change)
                LocalDate today = LocalDate.now();
                String todayDay = String.valueOf(today.getDayOfMonth());

                WebElement todayDayElement = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(@class,'flatpickr-day') and text()='" + todayDay + "']")
                ));
                js.executeScript("arguments[0].click();", todayDayElement);
                pause();

                System.out.println("✔ Date Updated filter applied successfully!");

            } catch (Exception e) {
                System.out.println("❌ Failed to apply Date Updated filter → " + e.getMessage());
            }
            // ------------------------------
// 7. Add First Filter → Link1 → Isn’t Empty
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
        filterSearch2.sendKeys("Link 1");
        pause();

// Select "Origin URL" (rendered as <mark>Origin</mark> URL)
        WebElement originalUrlOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'v-list-item-content')]//div[contains(normalize-space(.),'Link 1')]")
        ));
        js.executeScript("arguments[0].click();", originalUrlOption);
        pause();


// Click ONLY the last 'Contains' dropdown (belongs to current filter)
        WebElement conditionDropdown2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//div[@class='inline-display' and contains(.,'Contains')])[last()]")
        ));
        js.executeScript("arguments[0].click();", conditionDropdown2);
        pause();

// Select Isn't empty
        WebElement isntEmptyOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[text()=\"Isn't empty\"]")
        ));
        js.executeScript("arguments[0].click();", isntEmptyOption);
        pause();
        System.out.println("✔ Original URL filter applied successfully!");
    }

    public void extractFilteredPagesToExcel(WebDriver driver) throws Exception {

        // ✅ ALWAYS init workbook (even if no rows)
        DailyExcelManager.initWorkbook();

        XSSFWorkbook workbook = DailyExcelManager.workbook;
        XSSFSheet sheet = DailyExcelManager.sheet;
        int rowIndex = DailyExcelManager.rowIndex;

        // ✅ Create headers ONCE
        if (rowIndex == 0) {
            Row header = sheet.createRow(rowIndex++);
            header.createCell(0).setCellValue("SL No");
            header.createCell(1).setCellValue("Page ID");
            header.createCell(2).setCellValue("Catalog ID");
            header.createCell(3).setCellValue("Title");
            header.createCell(4).setCellValue("Raw Text");

            DailyExcelManager.rowIndex = rowIndex;
        }

        // ✅ NOW try to read table rows (NO WAIT)
        List<WebElement> rows = driver.findElements(By.cssSelector("table tbody tr"));

        if (rows.isEmpty()) {
            System.out.println("⚠ No data rows found — headers saved only");
            return; // SAFE return
        }

        int slNo = rowIndex;

        for (WebElement row : rows) {

            List<WebElement> cols = row.findElements(By.tagName("td"));
            if (cols.size() < 4) continue;

            String pageId = cols.size() > 4 ? cols.get(4).getText().trim() : "";
            String catalogId = cols.size() > 5 ? cols.get(5).getText().trim() : "";
            String title = cols.size() > 6 ? cols.get(6).getText().trim() : "";
            String rawText = cols.size() > 7 ? cols.get(7).getText().trim() : "";

            Row excelRow = sheet.createRow(rowIndex++);
            excelRow.createCell(0).setCellValue(slNo++);
            excelRow.createCell(1).setCellValue(pageId);
            excelRow.createCell(2).setCellValue(catalogId);
            excelRow.createCell(3).setCellValue(title);
            excelRow.createCell(4).setCellValue(rawText);
        }

        DailyExcelManager.rowIndex = rowIndex;
        System.out.println("✅ Data extraction completed. Rows written = " + (rowIndex - 1));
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
}
