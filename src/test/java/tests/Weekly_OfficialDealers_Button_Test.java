package tests;

import io.qameta.allure.Allure;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Weekly_OfficialDealers_Button_Test extends BaseTest {
    List<DealerResult> dealerResults = new ArrayList<>();
    public void log(String message) {
        System.out.println(message);
        Allure.step(message);
    }

    @Test
    public void testBrandDirectURLFlow() throws Exception {

        // -------------------------------
        // READ NAME + ID FROM EXCEL (do NOT change file name)
        // -------------------------------
        String excelPath = "Weekly_FilteredBrands_January.xlsx";
        FileInputStream fis = new FileInputStream(new File(excelPath));
        Workbook wb = new XSSFWorkbook(fis);
        Sheet sheet = wb.getSheetAt(wb.getNumberOfSheets() - 1);

        List<String> brandNames = new ArrayList<>();
        List<String> brandIds = new ArrayList<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row r = sheet.getRow(i);
            if (r == null) continue;

            Cell nameCell = r.getCell(2); // Column C
            Cell idCell = r.getCell(5);   // Column F

            if (nameCell == null || idCell == null) continue;

            // name cell -> string
            String name = "";
            if (nameCell.getCellType() == CellType.STRING) {
                name = nameCell.getStringCellValue().trim();
            } else {
                name = nameCell.toString().trim();
            }

            // id cell -> might be numeric or string; handle both
            String id = "";
            if (idCell.getCellType() == CellType.STRING) {
                id = idCell.getStringCellValue().trim();
            } else if (idCell.getCellType() == CellType.NUMERIC) {
                // remove decimal if whole number
                double d = idCell.getNumericCellValue();
                long asLong = (long) d;
                if (asLong == d) id = String.valueOf(asLong);
                else id = String.valueOf(d);
            } else {
                id = idCell.toString().trim();
            }

            if (name.isEmpty() || id.isEmpty()) continue;

            brandNames.add(name);
            brandIds.add(id);
        }

        wb.close();
        fis.close();

        log("Total Brands Loaded = " + brandNames.size());

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        // --------------------------------
        // Go to catalogs page AFTER LOGIN
        // --------------------------------
        driver.navigate().to("https://designcatalogs.com/catalogs");
        Thread.sleep(3000);

        // --------------------------------
        // ACCEPT COOKIES
        // --------------------------------
        try {
            WebElement accept = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Accept')]"))
            );
            js.executeScript("arguments[0].click();", accept);
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("Cookie banner not shown.");
        }


        // --------------------------------
        // LOOP THROUGH EACH BRAND VIA DIRECT URL
        // --------------------------------
        for (int i = 0; i < brandNames.size(); i++) {

            String brand = brandNames.get(i);
            String id = brandIds.get(i);

            log("\n=====================================================================");
            log("🔍 Testing brand: " + brand + " (ID: " + id + ")");
            log("==================================================================\n");

            try {
                // BUILD DIRECT URL
                String targetUrl = "https://designcatalogs.com/brands/" + brand + "/" + id;
                driver.navigate().to(targetUrl);
                Thread.sleep(2200);

                // Accept cookies if present
                try {
                    WebElement accept = wait.until(
                            ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Accept')]"))
                    );
                    js.executeScript("arguments[0].click();", accept);
                    Thread.sleep(800);
                } catch (Exception ignore) {}

                // ----------------------------------------------------
/// ----------------------------------------------------
// SCROLL UNTIL CATALOGS LOAD (CHECK <a> TAGS)
// ----------------------------------------------------
                boolean catalogsLoaded = false;

                for (int scroll = 0; scroll < 20; scroll++) {

                    List<WebElement> temp = driver.findElements(
                            By.cssSelector("a.catalog-image-wrapper")
                    );

                    if (!temp.isEmpty()) {
                        catalogsLoaded = true;
                        break;   // catalogs visible → stop scrolling
                    }

                    js.executeScript("window.scrollBy(0, 400);");
                    Thread.sleep(500);
                }

                if (!catalogsLoaded) {
                    System.out.println("❌ No catalogs found for brand: " + brand);
                    continue;
                }

// ----------------------------------------------------
// CLICK FIRST CATALOG (the <a> element)
// ----------------------------------------------------
                List<WebElement> catalogs = driver.findElements(
                        By.cssSelector("a.catalog-image-wrapper")
                );

                if (catalogs.isEmpty()) {
                    System.out.println("❌ Catalogs appear empty even after scroll: " + brand);
                    continue;
                }

                WebElement firstCatalog = catalogs.get(0);
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", firstCatalog);
                Thread.sleep(400);
                js.executeScript("arguments[0].click();", firstCatalog);

                log("📘 First catalog opened.");
                Thread.sleep(1500);




                // ------------------------------------------
                // SWITCH TO CATALOG IFRAME (if present)
                // ------------------------------------------
                try {
                    WebElement iframe = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("iframe")));
                    driver.switchTo().frame(iframe);
                    System.out.println("✔ Switched to catalog iframe.");
                } catch (Exception e) {
                    System.out.println("⚠ No iframe present or couldn't switch for brand: " + brand + " → " + e.getMessage());
                    // try to continue searching in current DOM, but safer to go next brand
                    driver.switchTo().defaultContent();
                    continue;
                }

                // --------------------------------------
                // SEARCH FIRST 3 PAGES FOR OFFICIAL DEALERS BUTTON
                // --------------------------------------
                boolean foundDealers = false;

                for (int page = 1; page <= 3; page++) {

                    log("🔎 Checking pages inside catalog for Official Dealers...");

                    // Try to find button directly in DOM inside iframe
                    List<WebElement> btns = driver.findElements(By.xpath("//button[contains(normalize-space(.),'Official Dealers') or contains(normalize-space(.),'Official Dealer')]"));

                    if (!btns.isEmpty()) {
                        WebElement dealersBtn = btns.get(0);
                        js.executeScript("arguments[0].scrollIntoView({block:'center'});", dealersBtn);
                        Thread.sleep(300);
                        js.executeScript("arguments[0].click();", dealersBtn);
                        log("✔ Official Dealers button clicked!");
                        foundDealers = true;
                        break;
                    }

                    // otherwise click next page (if available)
                    if (page < 3) {
                        try {
                            // There are different selectors used — attempt a robust approach:
                            WebElement nextBtn = null;
                            try {
                                // try id-based first (your previous variations)
                                nextBtn = driver.findElement(By.cssSelector(".catalog-pagination-next:not(.hidden), #catalog-pagination-next"));
                            } catch (Exception ex) {
                                // fallback: find any next arrow button visible
                                List<WebElement> possibleNext = driver.findElements(By.xpath("//*[contains(@class,'catalog-pagination-next') and not(contains(@class,'hidden'))]"));
                                if (!possibleNext.isEmpty()) nextBtn = possibleNext.get(0);
                            }

                            if (nextBtn != null && nextBtn.isDisplayed()) {
                                js.executeScript("arguments[0].scrollIntoView({block:'center'});", nextBtn);
                                Thread.sleep(250);
                                js.executeScript("arguments[0].click();", nextBtn);
                                Thread.sleep(1200);
                                continue;
                            } else {
                                System.out.println("⚠ Next page control not found or not clickable — stop checking further pages.");
                                break;
                            }

                        } catch (Exception nex) {
                            System.out.println("⚠ Next button click failed: " + nex.getMessage());
                            break;
                        }
                    }
                } // end pages loop

                // If not found — go to next brand
                if (!foundDealers) {
                    log("❌ Official Dealers button NOT FOUND for brand: " + brand);
                    driver.switchTo().defaultContent();
                    continue;
                }

                // --------------------------------------
                // After clicking dealers (inside iframe) — popup usually appears in top-level DOM
                // Switch to default content and attempt to click Continue (pop-up)
                // --------------------------------------
                driver.switchTo().defaultContent();
                Thread.sleep(400);

                // CLICK CONTINUE POPUP (robust, tries current context → all iframes → default content)
                boolean continueClicked = false;
                String[] continueXPaths = new String[] {
                        "//button[@id='pop-up-approve' or contains(normalize-space(.),'Continue')]",
                        "//*[@id='pop-up-approve']",
                        "//button[contains(normalize-space(.),'Continue')]"
                };

                try {
                    // 1) Try in current context first
                    for (String xp : continueXPaths) {
                        try {
                            WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(2))
                                    .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xp)));
                            ((JavascriptExecutor) js).executeScript("arguments[0].scrollIntoView({block:'center'});", continueBtn);
                            Thread.sleep(200);
                            try {
                                continueBtn.click();
                                System.out.println("✔ Continue clicked in current context (normal click).");
                            } catch (Exception clickEx) {
                                ((JavascriptExecutor) js).executeScript("arguments[0].click();", continueBtn);
                                System.out.println("✔ Continue clicked in current context (JS click).");
                            }
                            continueClicked = true;
                            break;
                        } catch (Exception ignored) { }
                    }

                    // 2) If not found, try all iframes one-by-one
                    if (!continueClicked) {
                        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
                        for (int f = 0; f < iframes.size(); f++) {
                            try {
                                driver.switchTo().frame(iframes.get(f));
                                for (String xp : continueXPaths) {
                                    try {
                                        WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(2))
                                                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xp)));
                                        ((JavascriptExecutor) js).executeScript("arguments[0].scrollIntoView({block:'center'});", continueBtn);
                                        Thread.sleep(200);
                                        try {
                                            continueBtn.click();
                                            System.out.println("✔ Continue button clicked!");
                                        } catch (Exception clickEx) {
                                            ((JavascriptExecutor) js).executeScript("arguments[0].click();", continueBtn);
                                            System.out.println("✔ Continue clicked inside iframe index " + f + " (JS click).");
                                        }
                                        continueClicked = true;
                                        break;
                                    } catch (Exception ignored2) { }
                                }
                                // if found → break out of iframe loop
                                if (continueClicked) {
                                    driver.switchTo().defaultContent();
                                    break;
                                }
                                // not found in this frame → switch back and try next
                                driver.switchTo().defaultContent();
                            } catch (Exception frameEx) {
                                // ensure back to default content and continue
                                try { driver.switchTo().defaultContent(); } catch (Exception ignored3) {}
                            }
                        }
                    }

                    // 3) If still not found, try top-level DOM (default content)
                    if (!continueClicked) {
                        try {
                            driver.switchTo().defaultContent();
                        } catch (Exception ignored) { }
                        for (String xp : continueXPaths) {
                            try {
                                WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                                        .until(ExpectedConditions.elementToBeClickable(By.xpath(xp)));
                                ((JavascriptExecutor) js).executeScript("arguments[0].scrollIntoView({block:'center'});", continueBtn);
                                Thread.sleep(200);
                                try {
                                    continueBtn.click();
                                    System.out.println("✔ Continue clicked in default content (normal click).");
                                } catch (Exception clickEx) {
                                    ((JavascriptExecutor) js).executeScript("arguments[0].click();", continueBtn);
                                    System.out.println("✔ Continue clicked in default content (JS click).");
                                }
                                continueClicked = true;
                                break;
                            } catch (Exception ignored) { }
                        }
                    }

                    if (!continueClicked) {
                        System.out.println("❌ Failed to click Continue: popup not found in current context, iframes, or default content.");
                    }
                } catch (Exception e) {
                    System.out.println("❌ Failed to click Continue: " + e.getMessage());
                    try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
                }




                // --------------------------------------
                // SWITCH TO NEW TAB (if opened) and run error checks
                // --------------------------------------
                try {
                    List<String> tabs = new ArrayList<>(driver.getWindowHandles());
                    if (tabs.size() < 2) {
                        System.out.println("❌ New tab did NOT open for brand: " + brand);
                        // continue (dealer link might open in same tab sometimes) — try to check current URL
                        String currentUrl = driver.getCurrentUrl();
                        System.out.println("➡ Current URL after Continue attempt: " + currentUrl);
                    } else {
                        // switch to dealer tab (last)
                        driver.switchTo().window(tabs.get(tabs.size() - 1));
                        Thread.sleep(1200);

                        String dealerUrl = driver.getCurrentUrl().toLowerCase();
                        String pageTitle = driver.getTitle().trim();  // keep original case

                        boolean isError = false;
                        String detectedError = "";

// Selectors to catch error text from screen
                        List<By> errorSelectors = List.of(
                                By.xpath("//*[contains(text(),'404')]"),
                                By.xpath("//*[contains(text(),'Page Not Found')]"),
                                By.xpath("//*[contains(text(),'Not Found')]"),
                                By.xpath("//*[contains(text(),'Error')]"),
                                By.cssSelector(".error, .not-found, .error-page")
                        );

// Try reading visible screen error message
                        for (By sel : errorSelectors) {
                            try {
                                List<WebElement> errs = driver.findElements(sel);
                                if (!errs.isEmpty()) {
                                    String txt = errs.get(0).getText().trim();
                                    if (!txt.isEmpty()) {        // only count if text exists
                                        detectedError = txt;
                                        isError = true;
                                        break;
                                    }
                                }

                            } catch (Exception ignored) {}
                        }

// Detect from URL or title
                        if (dealerUrl.contains("404") || dealerUrl.contains("error") ||
                                pageTitle.toLowerCase().contains("404") || pageTitle.toLowerCase().contains("error")) {

                            isError = true;

                            // If no screen message found, use title
                            if (detectedError.isEmpty()) {
                                detectedError = pageTitle;
                            }
                        }
                        if (isError) {
                            log("❌ OFFICIAL DEALERS ERROR for brand: " + brand);
                            dealerResults.add(new DealerResult(brand, "ERROR", detectedError, dealerUrl));
                            log("   → Error Message: " + detectedError);
                            log("   → Tab Title: " + pageTitle);
                            log("   → URL: " + dealerUrl);
                        } else {

                            // -------------------------------------------
                            // SUCCESS CHECKS (MAP + GOOD KEYWORDS)
                            // -------------------------------------------

                            boolean mapFound = false;
                            boolean keywordFound = false;

                            // 1️⃣ MAP DETECTION
                            List<By> mapSelectors = List.of(
                                    By.cssSelector("[id*='map']"),
                                    By.cssSelector("[class*='map']"),
                                    By.cssSelector("[class*='geo']"),
                                    By.cssSelector("[data-map-type]"),
                                    By.cssSelector("iframe[src*='google'], iframe[src*='maps']")
                            );

                            for (By sel : mapSelectors) {
                                try {
                                    if (!driver.findElements(sel).isEmpty()) {
                                        mapFound = true;
                                        break;
                                    }
                                } catch (Exception ignored) {}
                            }

                            // 2️⃣ KEYWORD CHECK
                            String fullPageSource = driver.getPageSource().toLowerCase();
                            List<String> goodKeywords = List.of(
                                    "dealer", "dealers", "store locator", "find a dealer", "locator",
                                    "location", "showroom", "retailers","where to buy" ,"showrooms", "stores", "retailer"
                            );

                            for (String key : goodKeywords) {
                                if (pageTitle.toLowerCase().contains(key) || fullPageSource.contains(key)) {
                                    keywordFound = true;
                                    break;
                                }
                            }
                            // -------------------------------------------
                            // FINAL SUCCESS DECISION
                            // -------------------------------------------
                            if (mapFound || keywordFound) {
                                log("✅ Official Dealers link WORKING for: " + brand);
                                dealerResults.add(new DealerResult(brand, "SUCCESS", "Dealer page working", dealerUrl));
                                log("   → URL: " + dealerUrl);
                                log("   → Title: " + pageTitle);
                                if (mapFound) log("   ✔ Map detected on page");
                                if (keywordFound) log("   ✔ Dealer-related keywords detected");
                            } else {
                                log("❌ OFFICIAL DEALERS ERROR (NO MAP/KEYWORDS) for: " + brand);
                                log("   → Title: " + pageTitle);
                                log("   → URL: " + dealerUrl);
                            }
                        }
                        // close dealer tab and return
                        driver.close();
                        driver.switchTo().window(tabs.get(0));
                    }
                } catch (Exception e) {
                    System.out.println("⚠ Error while handling dealer tab: " + e.getMessage());
                    // attempt to go back to main
                    List<String> handles = new ArrayList<>(driver.getWindowHandles());
                    if (!handles.isEmpty()) driver.switchTo().window(handles.get(0));
                }

                // ensure we are out of any iframe
                driver.switchTo().defaultContent();
                Thread.sleep(600);


            } catch (Exception e) {
                System.out.println("❌ Unexpected exception for brand: " + brand + " → " + e.getMessage());
                // ensure we are back to top-level DOM before next iteration
                try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
            }

            System.out.println("➡ Moving to next brand...\n");


        } // end brand loop


        System.out.println("✅ All done.");
        System.out.println("Generating Excel report...");
        generateExcelReport(dealerResults);
        // ================= SEND TEAMS SUMMARY (WEEKLY) =================
        int total = dealerResults.size();

        long success = dealerResults.stream()
                .filter(r -> r.status.equals("SUCCESS"))
                .count();

        long failed = dealerResults.stream()
                .filter(r -> r.status.equals("ERROR"))
                .count();

        String reportName = "Weekly_OfficialDealersResults_January.xlsx";

// 🔗 SharePoint / OneDrive link of Weekly report
        String reportLink =
                "https://designstandard-my.sharepoint.com/:x:/g/personal/anusha_designstandard_ch/IQCLgT9gXJCYTqxQtnZITmmUAZ_NMeAJ4hNG34svEAshv0c?e=thdAti";


        TeamsNotifier.sendDealersSummary(
                "Weekly",
                total,
                (int) success,
                (int) failed,
                reportName,
                reportLink
        );


    } // end test
    public void generateExcelReport(List<DealerResult> results) {

        String fileName = "/Users/Anusha/Library/CloudStorage/OneDrive-DesignstandardAG/Weekly_OfficialDealersResults_January.xlsx";
        String sheetName = LocalDate.now().toString();

        try {
            int total = results.size();
            long successCount = results.stream().filter(r -> r.status.equals("SUCCESS")).count();
            long errorCount = results.stream().filter(r -> r.status.equals("ERROR")).count();

            Workbook wb;
            Sheet sheet;

            File file = new File(fileName);

            // ✅ Open existing workbook OR create new
            if (file.exists()) {
                FileInputStream fis = new FileInputStream(file);
                wb = new XSSFWorkbook(fis);
                fis.close();
            } else {
                wb = new XSSFWorkbook();
            }

            // ✅ If sheet already exists for today → remove it
            Sheet existingSheet = wb.getSheet(sheetName);
            if (existingSheet != null) {
                wb.removeSheetAt(wb.getSheetIndex(existingSheet));
            }

            // ✅ Create today’s sheet
            sheet = wb.createSheet(sheetName);

            int rowNum = 0;

            // ========== SUMMARY ==========
            Row r0 = sheet.createRow(rowNum++);
            r0.createCell(0).setCellValue("Report Date");
            r0.createCell(1).setCellValue(sheetName);

            Row r1 = sheet.createRow(rowNum++);
            r1.createCell(0).setCellValue("Total Brands");
            r1.createCell(1).setCellValue(total);

            Row r2 = sheet.createRow(rowNum++);
            r2.createCell(0).setCellValue("Successful Links");
            r2.createCell(1).setCellValue(successCount);

            Row r3 = sheet.createRow(rowNum++);
            r3.createCell(0).setCellValue("Failed Links");
            r3.createCell(1).setCellValue(errorCount);

            rowNum++; // blank row

            // ========== TABLE HEADER ==========
            Row header = sheet.createRow(rowNum++);
            header.createCell(0).setCellValue("Brand");
            header.createCell(1).setCellValue("Status");
            header.createCell(2).setCellValue("Message");

            // ========== DATA ==========
            for (DealerResult r : results) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(r.brandName);
                row.createCell(1).setCellValue(r.status);
                row.createCell(2).setCellValue(r.message);
            }

            // Auto-size
            for (int i = 0; i < 3; i++) {
                sheet.autoSizeColumn(i);
            }

            // ✅ Save workbook
            FileOutputStream fos = new FileOutputStream(fileName);
            wb.write(fos);
            fos.close();
            wb.close();

            System.out.println("📁 Excel updated → " + fileName + " | Sheet → " + sheetName);
            System.out.println("Writing report to: " + fileName);
            System.out.println(fileName);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}


