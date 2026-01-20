package tests;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.openqa.selenium.JavascriptExecutor;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public class DailyCMS_BrandFilterTest {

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
        driver.get("https://cms-new.designcatalogs.com/admin/content/manufacturers");

        // LOGIN
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[placeholder='Email']")))
                .sendKeys("Karthik.dhanya@designstandard.ch");

        driver.findElement(By.cssSelector("input[placeholder='Password']"))
                .sendKeys("Aritha@123");

        wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button//span[text()='Sign In']")))
                .click();

        wait.until(ExpectedConditions.urlContains("/admin/content/manufacturers"));
        pause();

        // CLICK FILTER ICON
        WebElement filterIcon = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("i[data-icon='filter_list']"))
        );
        filterIcon.click();
        pause();

        // CLEAR OLD FILTERS
        clearAllFilters(driver, wait, actions);

        // ----------------------------------------------------
        // 1️⃣ ADD FILTER → DATE UPDATED → IS BETWEEN
        // ----------------------------------------------------
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement addFilter = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'add-filter')]")));
        addFilter.click();
        pause();

        // Search "Date Updated"
        WebElement searchFilter = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search']")));
        searchFilter.sendKeys("Date Updated");
        pause();

        // Click "Date Updated"
        WebElement dateUpdatedOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//mark[text()='Date Updated']")));
        dateUpdatedOption.click();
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

        // Pick FIRST DATE → Yesterday
        WebElement firstEventIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//i[@data-icon='event'])[1]")));
        firstEventIcon.click();
        pause();

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        int dayYesterday = yesterday.getDayOfMonth();

        WebElement selectYesterday = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@class='flatpickr-day' and text()='" + dayYesterday + "']")));
        selectYesterday.click();
        pause();

        // Pick SECOND DATE → Today using Set to Now button
        WebElement secondEventIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//i[@data-icon='event'])[2]")));
        secondEventIcon.click();
        pause();

        WebElement setToNowBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'set-to-now-button')]")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", setToNowBtn);
        pause();

        // ----------------------------------------------------
        // 2️⃣ ADD FILTER → STATUS → PUBLISHED
        // ----------------------------------------------------

        WebElement addFilter2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'add-filter')]")));
        addFilter2.click();
        pause();

        WebElement search2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search']")));
        search2.sendKeys("Status");
        pause();

        WebElement statusOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//mark[text()='Status']")));
        statusOption.click();
        pause();

        // Click Select...
        WebElement placeholder = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'placeholder') and contains(.,'Select')]")
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", placeholder);
        pause();

        // Select Published
        WebElement publishedOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@class='item-text' and text()='Published']")));
        publishedOption.click();
        pause();

        // 7. Add First Filter → Link to Dealers → Isn’t Empty
// ------------------------------

// Click "Add Filter"
        WebElement addFilterBtn2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(text(),'Add Filter')]")
        ));
        js.executeScript("arguments[0].click();", addFilterBtn2);
        pause();

// Type "Link To Dealers" in search box
        WebElement filterSearch2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//input[@placeholder='Search'])[last()]")
        ));
        filterSearch2.sendKeys("Link to Dealers");
        pause();

// Select "Link to Dealers" (rendered as <mark>Origin</mark> URL)
        WebElement LinkToDealersOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'v-list-item-content')]//div[contains(normalize-space(.),'Link to Dealers')]")
        ));
        js.executeScript("arguments[0].click();", LinkToDealersOption);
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

        System.out.println("🎉 Filters applied successfully!");

        driver.quit();
    }

    @Test(priority = 2)
    public void saveFilteredBrandData() throws Exception {

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.manage().window().maximize();

        // LOGIN
        driver.get("https://cms-new.designcatalogs.com/admin/content/manufacturers");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[placeholder='Email']")))
                .sendKeys("Karthik.dhanya@designstandard.ch");

        driver.findElement(By.cssSelector("input[placeholder='Password']"))
                .sendKeys("Aritha@123");

        wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button//span[text()='Sign In']")))
                .click();

        wait.until(ExpectedConditions.urlContains("/admin/content/manufacturers"));

        Thread.sleep(1500);

        // ----------------------------------------
        // FIND THE TABLE ROWS
        // ----------------------------------------
        List<WebElement> rows = driver.findElements(
                By.xpath("//tbody//tr[contains(@class,'table-row')]")
        );

        System.out.println("Total rows found: " + rows.size());

        // ----------------------------------------
        // ----------------------------------------
// EXCEL FILE SETUP (Same file, new sheet each run)
// ----------------------------------------
        String filePath = "Daily_FilteredBrands_January.xlsx";
        Workbook workbook;

        File file = new File(filePath);

// If file exists, open it; else create new workbook
        if (file.exists()) {
            workbook = new XSSFWorkbook(new FileInputStream(file));
        } else {
            workbook = new XSSFWorkbook();
        }

// Unique sheet name using date + time
        String sheetName = "Run_" + LocalDate.now();
        Sheet sheet = workbook.createSheet(sheetName);

// ----------------------------------------
// CREATE HEADER
// ----------------------------------------
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("S.No");
        header.createCell(1).setCellValue("Client Type");
        header.createCell(2).setCellValue("Name");
        header.createCell(3).setCellValue("Status");
        header.createCell(4).setCellValue("Date Updated");
        header.createCell(5).setCellValue("ID");


// ----------------------------------------
// WRITE SCRAPED DATA TO EXCEL
// ----------------------------------------
        int excelRow = 1;

        for (int i = 1; i <= rows.size(); i++) {

            String clientTypeXpath = "(//tbody//tr)[" + i + "]//td[2]//span";
            String nameXpath = "(//tbody//tr)[" + i + "]//td[3]//span";
            String statusXpath = "(//tbody//tr)[" + i + "]//td[4]//div[contains(@class,'color-dot')]//div";
            String dateUpdatedXpath = "(//tbody//tr)[" + i + "]//td[6]";
            String idXpath = "(//tbody//tr)[" + i + "]//td[7]";


            String clientType = driver.findElement(By.xpath(clientTypeXpath)).getText();
            String name = driver.findElement(By.xpath(nameXpath)).getText();

            WebElement statusDot = driver.findElement(By.xpath(statusXpath));
            String statusColor = statusDot.getCssValue("background-color");

            String status = statusColor.contains("0, 200, 151") ? "Published" : "Other";

            String dateUpdated = driver.findElement(By.xpath(dateUpdatedXpath)).getText();
            String id = driver.findElement(By.xpath(idXpath)).getText();

            Row row = sheet.createRow(excelRow);

            row.createCell(0).setCellValue(excelRow);
            row.createCell(1).setCellValue(clientType);
            row.createCell(2).setCellValue(name);
            row.createCell(3).setCellValue(status);
            row.createCell(4).setCellValue(dateUpdated);
            row.createCell(5).setCellValue(id);




            excelRow++;
        }

// Auto-size columns
        for (int col = 0; col <= 5; col++) {
            sheet.autoSizeColumn(col);
        }

// ----------------------------------------

// ----------------------------------------
        FileOutputStream fos = new FileOutputStream(filePath);
        workbook.write(fos);
        fos.close();
        workbook.close();

        System.out.println("✔ Excel updated: " + filePath + " | Sheet → " + sheetName);

    }
}