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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

public class FilterTest {

    public void pause() {
        try { Thread.sleep(800); } catch (Exception e) {}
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


    @Test (priority = 1)
    public void openAndClickFilters() {

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        Actions actions = new Actions(driver);

        driver.manage().window().maximize();
        driver.get("https://cms-new.designcatalogs.com/admin/content/catalogs");

        // LOGIN
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Email']"))).sendKeys("Karthik.dhanya@designstandard.ch");
        driver.findElement(By.cssSelector("input[placeholder='Password']")).sendKeys("Aritha@123");

        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button//span[text()='Sign In']"))).click();
        wait.until(ExpectedConditions.urlContains("/admin/content/catalogs"));

        // CLICK FILTER ICON
        WebElement filterIcon = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("i[data-icon='filter_list']")));
        filterIcon.click();
        pause();

        // CLEAR ALL EXISTING FILTERS IF AVAILABLE
        clearAllFilters(driver, wait, actions);

        // CLICK "ADD FILTER"
        WebElement addFilter = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class,'add-filter')]")));
        addFilter.click();
        pause();

        // TYPE "Date Created"
        WebElement searchFilter = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Search']")));
        searchFilter.sendKeys("Date Updated");
        pause();

        // SELECT DATE CREATED
        WebElement dateCreatedOption = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//mark[text()='Date Updated']")));
        dateCreatedOption.click();
        pause();

        // CLICK CONDITION DROPDOWN (Contains)
        WebElement conditionDropdown = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(@class,'inline-display')]")));
        conditionDropdown.click();
        pause();

        // SELECT "Is between"
        WebElement isBetweenOption = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//span[@class='item-text' and text()='Is between']")));
        isBetweenOption.click();
        pause();
        // -----------------------------
/// -----------------------------
// PICK FIRST DATE → YESTERDAY
// -----------------------------

// Click first event icon
        WebElement firstEventIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//i[@data-icon='event'])[1]")));
        firstEventIcon.click();
        pause();

// Compute yesterday’s date
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        int dayYesterday = yesterday.getDayOfMonth();

// Choose yesterday in calendar
        WebElement selectYesterday = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@class='flatpickr-day' and text()='" + dayYesterday + "']")));
        selectYesterday.click();
        pause();


// ---------------------------------------------------
// PICK SECOND DATE → TODAY  (using Set to Now button)
// ---------------------------------------------------

        Logger log = Logger.getLogger("FilterDebug");

        log.info("Step: Clicking second event icon...");
        WebElement secondEventIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//i[@data-icon='event'])[2]")));
        secondEventIcon.click();
        pause();

// --- Click the "Set to Now" button instead of selecting the date ---
        log.info("Step: Clicking 'Set to Now' button...");
        WebElement setToNowBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'set-to-now-button')]")
        ));

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", setToNowBtn);
        pause();


// APPLY SECOND FILTER → STATUS = PUBLISHED
// ---------------------------------------------------

// --- 1. Click Add Filter ---
        log.info("Step 1: Clicking Add Filter...");
        WebElement addFilter2 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'add-filter')]")));
        addFilter2.click();
        pause();

// --- 2. Search for Status field ---
        log.info("Step 2: Typing 'Status' in search box...");
        WebElement search2 = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search']")));
        search2.sendKeys("Status");
        pause();

// --- 3. Select Status from dropdown ---
        log.info("Step 3: Selecting 'Status' from options...");
        WebElement statusOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//mark[text()='Status']")));
        statusOption.click();
        pause();

// --- 4. SKIP EQUALS, directly click placeholder ---
        log.info("Step 4: Clicking 'Select...' placeholder using flexible XPath...");

        WebElement placeholder = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'placeholder') and contains(.,'Select')]")
                )
        );

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", placeholder);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", placeholder);
        pause();


// --- 5. Select Published ---
        log.info("Step 5: Selecting 'Published'...");
        WebElement publishedOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@class='item-text' and text()='Published']")));
        publishedOption.click();
        pause();

        log.info("Status filter applied successfully!");
        System.out.println("Status filter applied successfully!");

        // Applying third filter Page creation Status
        log.info("Applying 3rd filter: Page Creation Status = Done");
// --- 1. Click Add Filter ---
        log.info("Step 1: Clicking Add Filter for Page Creation Status...");
        WebElement addFilter3 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'add-filter')]")
        ));
        addFilter3.click();
        pause();

// --- 2. Search for Page Creation Status field ---
        log.info("Step 2: Typing 'Page Creation Status' in search box...");
        WebElement search3 = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search']")));
        search3.sendKeys("Page Creation Status");
        pause();

// --- 3. Select Page Creation Status from dropdown ---
        log.info("Step 3: Selecting 'Page Creation Status' option...");
        WebElement pcsOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//mark[text()='Page Creation Status']")));
        pcsOption.click();
        pause();

// --- 4. Click placeholder ‘Select…’ ---
        log.info("Step 4: Clicking Select placeholder...");
        WebElement placeholder3 = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'placeholder') and contains(.,'Select')]")
        ));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", placeholder3);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", placeholder3);
        pause();

// --- 5. Select DONE ---
        log.info("Step 5: Selecting 'Done'...");
        WebElement doneOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[@class='item-text' and text()='Done']")));
        doneOption.click();
        pause();

        log.info("🎉 Page Creation Status filter applied successfully!");
        System.out.println("Page Creation Status filter applied successfully!");
        driver.quit();
    }




    // ---------------------------
    // METHOD TO CLEAR ALL FILTERS
    // ---------------------------
    private void clearAllFilters(WebDriver driver, WebDriverWait wait, Actions actions) {

        while (true) {
            try {
                // Find ANY close icon inside filter rows
                List<WebElement> closeButtons = driver.findElements(By.xpath("//span[contains(@class,'delete')]//i[@data-icon='close']"));

                if (closeButtons.isEmpty()) {
                    System.out.println("No more filters to clear.");
                    break;
                }

                WebElement closeBtn = closeButtons.get(0);

                // Hover if needed (UI only shows close on hover)
                actions.moveToElement(closeBtn).perform();
                Thread.sleep(300);

                wait.until(ExpectedConditions.elementToBeClickable(closeBtn)).click();
                Thread.sleep(500);

            } catch (Exception e) {
                System.out.println("No more filters or unable to click → stopping.");
                break;
            }
        }
    }
    @Test(priority = 2)
    public void storeFilteredCatalogsInExcel() throws Exception {

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.manage().window().maximize();
        driver.get("https://cms-new.designcatalogs.com/admin/content/catalogs");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Email']")))
                .sendKeys("Karthik.dhanya@designstandard.ch");
        driver.findElement(By.cssSelector("input[placeholder='Password']")).sendKeys("Aritha@123");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button//span[text()='Sign In']"))).click();

        wait.until(ExpectedConditions.urlContains("/admin/content/catalogs"));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));

        // ---------------------------------------
        // EXCEL FILE SETUP
        // ---------------------------------------
        String filePath = "FilteredCatalogs.xlsx";
        Workbook workbook;

        File file = new File(filePath);

        if (file.exists()) {
            workbook = new XSSFWorkbook(new FileInputStream(file));
        } else {
            workbook = new XSSFWorkbook();
        }

        String sheetName = "Run_" + LocalDate.now();
        int index = workbook.getSheetIndex(sheetName);
        if (index != -1) workbook.removeSheetAt(index);

        Sheet sheet = workbook.createSheet(sheetName);

        // HEADER
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("S.No");
        header.createCell(1).setCellValue("Title");
        header.createCell(2).setCellValue("Date Created");
        header.createCell(3).setCellValue("Page Creation Status");
        header.createCell(4).setCellValue("Status");
        header.createCell(5).setCellValue("ID");

        int excelRowIndex = 1;
        int serialNo = 1;

        // --------------------------------------
        // SCRAPE TABLE
        // --------------------------------------
        List<WebElement> rows = driver.findElements(By.xpath("//table/tbody/tr"));

        for (int r = 1; r <= rows.size(); r++) {

            List<WebElement> cols = driver.findElements(
                    By.xpath("//table/tbody/tr[" + r + "]/td")
            );

            System.out.println("Row " + r + " total cols = " + cols.size());

            if (cols.size() < 8) {  // Only 8 needed
                System.out.println("Skipping row " + r);
                continue;
            }

            // Correct column indexes based on your HTML
            String dateCreated = cols.get(4).getText().trim();
            String title = cols.get(5).getText().trim();
            String pageStatus = cols.get(6).getText().trim();
            String id = cols.get(7).getText().trim();

            System.out.println("TITLE = " + title);
            System.out.println("DATE = " + dateCreated);
            System.out.println("PAGE STATUS = " + pageStatus);
            System.out.println("ID = " + id);

            Row excelRow = sheet.createRow(excelRowIndex++);

            excelRow.createCell(0).setCellValue(serialNo++);
            excelRow.createCell(1).setCellValue(title);
            excelRow.createCell(2).setCellValue(dateCreated);
            excelRow.createCell(3).setCellValue(pageStatus);
            excelRow.createCell(4).setCellValue("Published"); // fixed
            excelRow.createCell(5).setCellValue(id);
        }

        for (int i = 0; i <= 5; i++) sheet.autoSizeColumn(i);

        FileOutputStream fos = new FileOutputStream(filePath);
        workbook.write(fos);
        fos.close();
        workbook.close();

        driver.quit();

        System.out.println("✔ Excel updated successfully: " + sheetName);
    }

}
