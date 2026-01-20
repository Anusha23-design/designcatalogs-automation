package tests;

import io.qameta.allure.Allure;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class test extends BaseTest {
    // 🔥 COMMON LOGGER → Shows in both Terminal & Allure
    public void logMain(String message) {
        System.out.println(message);
        Allure.step(message);
    }

    public void step(String message) {
        String formatted = "    → " + message;
        System.out.println(formatted);
        Allure.step(formatted);
    }

    @Test
    public void verifyDealersButtonForAllCatalogs() throws Exception {

        // ---------------------------
        // STEP 1: Read Excel → last sheet
        String filePath = "FilteredCatalogs.xlsx";
        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);
        int lastSheetIndex = workbook.getNumberOfSheets() - 1;
        Sheet sheet = workbook.getSheetAt(lastSheetIndex);

        DataFormatter formatter = new DataFormatter();
        List<String> catalogIds = new ArrayList<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Cell idCell = row.getCell(5);
            if (idCell != null) {
                String id = formatter.formatCellValue(idCell).trim();
                if (!id.isEmpty() && !id.equalsIgnoreCase("null")) {
                    catalogIds.add(id);
                }
            }
        }

        workbook.close();
        fis.close();

        logMain("Total Catalog IDs Found: " + catalogIds.size());


        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // ---------- Process each catalog ----------
        for (String catalogId : catalogIds) {

            logMain("\nCatalog " + catalogId);
            step("Opening URL");

            // auto-login
            String url = "https://designcatalogs.com/en/catalog/" + catalogId;
            driver.navigate().to(url);

            // scroll full page
            long height = (long) js.executeScript("return document.body.scrollHeight");

            while (true) {
                js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                Thread.sleep(800);
                long newHeight = (long) js.executeScript("return document.body.scrollHeight");
                if (newHeight == height) break;
                height = newHeight;
            }

            // Dealers button
            List<WebElement> dealerButtonList =
                    driver.findElements(By.xpath("//button[contains(text(),'Official Dealers')]"));

            if (dealerButtonList.isEmpty()) {
                step("Dealers button NOT found");
                logMain("--------------------------------------------------------------------------------------------");
                continue;
            }

            step("Dealers button found");

            WebElement dealersButton = dealerButtonList.get(0);

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", dealersButton);
            Thread.sleep(500);

            js.executeScript("arguments[0].click();", dealersButton);
            step("Dealers button clicked");

            step("Waiting for popup");

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector(".pop-up-wrapper.is-visible")
            ));

            step("Popup visible");

            WebElement continueBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[@id='pop-up-approve' or contains(text(),'Continue')]")
            ));

            js.executeScript("arguments[0].scrollIntoView({block:'center'});", continueBtn);
            js.executeScript("arguments[0].click();", continueBtn);

            step("Continue clicked");

            // Switch new tab
            List<String> tabs = new ArrayList<>(driver.getWindowHandles());
            driver.switchTo().window(tabs.get(1));

            String openedUrl = driver.getCurrentUrl();
            step("Dealer page opened: " + openedUrl);

            // ------------------------------------------------------------------------------------
            // 🔥 ERROR PAGE DETECTION LOGIC
            // ------------------------------------------------------------------------------------

            Thread.sleep(1500);

            boolean isError = false;
            String detectedError = "";

            try {
                List<By> errorSelectors = List.of(
                        By.xpath("//*[contains(text(),'404')]"),
                        By.xpath("//*[contains(text(),'Page Not Found')]"),
                        By.xpath("//*[contains(text(),'Not Found')]"),
                        By.xpath("//*[contains(text(),'Error')]"),
                        By.cssSelector(".error, .not-found, .error-page"),
                        By.xpath("//*[contains(@class,'error')]")
                );

                for (By errSel : errorSelectors) {
                    List<WebElement> errors = driver.findElements(errSel);
                    if (!errors.isEmpty()) {
                        isError = true;
                        detectedError = errors.get(0).getText();
                        break;
                    }
                }

                String pageSource = driver.getPageSource().toLowerCase();
                if (pageSource.replace(" ", "").isEmpty() ||
                        pageSource.contains("error") ||
                        pageSource.contains("404")) {

                    if (!isError) {
                        isError = true;
                        detectedError = "Blank or broken page";
                    }
                }

            } catch (Exception ignored) {}

            // Report
            if (isError) {
                step("❌ ERROR PAGE DETECTED");
//                    step("Error Message: " + detectedError);
            } else {
                step("No explicit error detected");
            }

            // Old validation
            if (!isError && openedUrl.contains("store-locator")) {
                step("PASS — Store locator opened correctly");
            } else if (!isError) {
                step("FAIL — Wrong page opened");
            }

            // Close tab
            driver.close();
            driver.switchTo().window(tabs.get(0));

            logMain("--------------------------------------------------------------------------------------------------");
        }

        logMain("\n🎉 Dealers button test completed!");
    }
}
