package tests;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.io.*;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Weekly_BuyNowLinkTest extends BaseTestPreview {

    public void handleAnyPopupIfPresent(WebDriver driver) {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        String[] closeXpaths = {
                "//button[@aria-label='Close']",
                "//button[contains(@class,'close')]",
                "//button//*[name()='svg']/ancestor::button",
                "//button[text()='×']",
                "//*[@role='dialog']//button"
        };

        for (String xp : closeXpaths) {
            try {
                WebElement el = shortWait.until(ExpectedConditions.elementToBeClickable(By.xpath(xp)));
                el.click();
                System.out.println("🟢 Popup closed");
                return;
            } catch (Exception ignore) {}
        }

        try {
            js.executeScript(
                    "document.querySelectorAll('[role=\"dialog\"], .modal, .overlay').forEach(e => e.remove());");
        } catch (Exception ignore) {}
    }
    private boolean isPricePresent(WebDriver driver) {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        // 1️⃣ Ensure lazy-loaded prices appear
        js.executeScript("window.scrollBy(0, document.body.scrollHeight / 2);");

        // 2️⃣ Visible price text (€, $, £, etc.)
        List<WebElement> visiblePrices = driver.findElements(By.xpath(
                "//*[contains(text(),'€') or contains(text(),'$') or contains(text(),'£') or contains(text(),'CHF') or contains(text(),'₹')]"
        ));

        for (WebElement el : visiblePrices) {
            String txt = el.getText().replaceAll("\\s+", " ").trim();
            if (txt.matches(".*\\d+.*")) {
                System.out.println("💰 Visible price detected: " + txt);
                return true;
            }
        }

        // 3️⃣ Schema.org hidden price (BEST & MOST RELIABLE)
        List<WebElement> schemaPrices = driver.findElements(By.xpath(
                "//*[@itemprop='price' and @content]"
        ));

        if (!schemaPrices.isEmpty()) {
            System.out.println("💰 Schema price detected (hidden)");
            return true;
        }

        // 4️⃣ Price embedded in onclick JS
        List<WebElement> jsPrices = driver.findElements(By.xpath(
                "//*[contains(@onclick,'EUR') or contains(@onclick,'USD') or contains(@onclick,'price')]"
        ));

        if (!jsPrices.isEmpty()) {
            System.out.println("💰 Price detected inside JS onclick");
            return true;
        }

        return false;
    }

    private void waitUntilCorrectPageLoaded(WebDriver driver, WebDriverWait wait, String pageId) {

        wait.until(d -> {
            List<WebElement> blocks = d.findElements(
                    By.cssSelector("div.font-smaller.catalog-page-id")
            );

            for (WebElement el : blocks) {
                if (el.isDisplayed()) {
                    String txt = el.getText();
                    if (txt != null && txt.contains(pageId)) {
                        return true;
                    }
                }
            }
            return false;
        });
    }





    @Test
    public void verifyBuyNowLinkFromExcelData() throws Exception {

        // ---------- INPUT EXCEL ----------
        Workbook inputWb = WorkbookFactory.create(new FileInputStream("Weekly_FilteredBuyNowData.xlsx"));
        Sheet inputSheet = inputWb.getSheetAt(0);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // ---------- REPORT EXCEL ----------
        String reportPath = "Weekly_BuyNowReport.xlsx";
        String today = LocalDate.now().toString();

        Workbook reportWb = new File(reportPath).exists()
                ? WorkbookFactory.create(new FileInputStream(reportPath))
                : new XSSFWorkbook();

        Sheet reportSheet = reportWb.getSheet(today);
        if (reportSheet != null) {
            for (int r = reportSheet.getLastRowNum(); r > 0; r--) {
                Row row = reportSheet.getRow(r);
                if (row != null) reportSheet.removeRow(row);
            }
        } else {
            reportSheet = reportWb.createSheet(today);
        }
        // ---------- HEADER ----------
        Row header = reportSheet.createRow(0);
        header.createCell(0).setCellValue("Sl No");
        header.createCell(1).setCellValue("Catalog ID");
        header.createCell(2).setCellValue("Page ID");
        header.createCell(3).setCellValue("Product Name Match");
        header.createCell(4).setCellValue("Purchase Action");
        header.createCell(5).setCellValue("Reason");
        int reportRowNum = 1;

        // ================= LOOP =================
        for (int i = 1; i <= inputSheet.getLastRowNum(); i++) {

            String productMatchStatus = "FAIL";
            String purchaseActionStatus = "SKIPPED";
            String reason = "";
            Row dataRow = inputSheet.getRow(i);
            if (dataRow == null) continue;

            String catalogId = dataRow.getCell(2).toString().split("\\.")[0];
            String pageId = dataRow.getCell(1).toString().split("\\.")[0];
            String rawText = dataRow.getCell(4) != null ? dataRow.getCell(4).toString().trim() : "";
            if (rawText.isEmpty()
                    || rawText.equalsIgnoreCase("raw text not found")
                    || rawText.equalsIgnoreCase("n/a")
                    || rawText.equalsIgnoreCase("--")) {

                System.out.println("❌ Raw text not found in Excel");
                System.out.println("➡ Skipping product name & purchase validation");
                productMatchStatus = "SKIPPED";
                purchaseActionStatus = "SKIPPED";
                reason = "Raw text not found in Excel";

                // ---------- WRITE REPORT ----------
                Row reportRow = reportSheet.createRow(reportRowNum++);
                reportRow.createCell(0).setCellValue(reportRowNum - 1);
                reportRow.createCell(1).setCellValue(catalogId);
                reportRow.createCell(2).setCellValue(pageId);
                reportRow.createCell(3).setCellValue(productMatchStatus);
                reportRow.createCell(4).setCellValue(purchaseActionStatus);
                reportRow.createCell(5).setCellValue(reason);
                continue; // ⬅⬅ CRITICAL: skip everything for this product
            }

            System.out.println("\nRow " + i + " | Catalog " + catalogId + " | Page " + pageId);
            try {
                // ---------- NAVIGATE ----------
                driver.get("https://preview.designcatalogs.com/en/catalog/" + catalogId + "?scrollTo=" + pageId);

// wait until UI footer really shows THIS page
                waitUntilCorrectPageLoaded(driver, wait, pageId);

// small scroll to stabilize layout
                js.executeScript("window.scrollBy(0, 200);");


                WebElement buyNow;

                // ---------- CHECK BUY NOW BUTTON ----------
                try {
                    String buyNowXpath =
                            "//div[contains(@class,'catalog-page-id') and contains(.,'ID " + pageId + "')]" +
                                    "/ancestor::div[contains(@class,'single-catalog-actions-container')]" +
                                    "//button[normalize-space()='Buy Now']";

                    buyNow = wait.until(
                            ExpectedConditions.elementToBeClickable(By.xpath(buyNowXpath))
                    );


                    System.out.println("✅ Buy Now found for Page ID: " + pageId);

                } catch (Exception e) {

                    System.out.println("❌ Buy Now button NOT found");

                    productMatchStatus = "SKIPPED";
                    purchaseActionStatus = "SKIPPED";
                    reason = "Buy Now button not found";

                    Row reportRow = reportSheet.createRow(reportRowNum++);
                    reportRow.createCell(0).setCellValue(reportRowNum - 1);
                    reportRow.createCell(1).setCellValue(catalogId);
                    reportRow.createCell(2).setCellValue(pageId);
                    reportRow.createCell(3).setCellValue(productMatchStatus);
                    reportRow.createCell(4).setCellValue(purchaseActionStatus);
                    reportRow.createCell(5).setCellValue(reason);

                    continue;
                }



                // ---------- CLICK BUY NOW (ROBUST) ----------
                try {
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});", buyNow);
                    Thread.sleep(500);
                    buyNow.click();
                } catch (Exception e) {
                    js.executeScript("arguments[0].click();", buyNow);
                }

                System.out.println("🟡 Buy Now clicked");

                // ---------- WAIT FOR ANY BUY NOW POPUP ----------
                wait.until(d ->
                        d.findElements(By.cssSelector(".img-popup-container")).size() > 0
                                || d.findElements(By.id("pop-up-approve")).size() > 0
                );

                System.out.println("🟢 Buy Now popup detected");
                // ===== STEP 1: CAPTURE WINDOW STATE BEFORE CLICK =====
                String parentWindow = driver.getWindowHandle();
                int windowCountBefore = driver.getWindowHandles().size();

                // ---------- HANDLE SPLIT / SINGLE POPUP ----------
                if (driver.findElements(By.id("split-left")).size() > 0 &&
                        driver.findElements(By.id("split-right")).size() > 0) {

                    // 🔢 DERIVE PAGE IDS
                    int excelPage = Integer.parseInt(pageId);
                    int leftPageId = excelPage;
                    int rightPageId = excelPage + 1;

                    System.out.println("🔀 Two-page popup detected");
                    System.out.println("📄 LEFT Page ID   : " + leftPageId);
                    System.out.println("📄 RIGHT Page ID  : " + rightPageId);
                    System.out.println("✅ SELECTED Page  : " + leftPageId + " (from Excel)");

                    WebElement leftPane = wait.until(
                            ExpectedConditions.elementToBeClickable(By.id("split-left"))
                    );

                    new Actions(driver)
                            .moveToElement(leftPane)
                            .pause(Duration.ofMillis(200))
                            .click()
                            .perform();

                } else {

                    System.out.println("➡ Single page popup → Page ID : " + pageId);

                    WebElement cont = wait.until(
                            ExpectedConditions.elementToBeClickable(By.id("pop-up-approve"))
                    );
                    cont.click();
                }


                int splitCount = driver.findElements(By.id("split-left")).size();
                int approveCount = driver.findElements(By.id("pop-up-approve")).size();

                System.out.println("🧪 split-left count  : " + splitCount);
                System.out.println("🧪 approve btn count: " + approveCount);





                Actions actions = new Actions(driver);

// ---------- CLICK CORRECT SIDE ----------




                wait.until(d -> d.getWindowHandles().size() >= windowCountBefore);

                ArrayList<String> windows = new ArrayList<>(driver.getWindowHandles());

                if (windows.size() > windowCountBefore) {
                    for (String win : windows) {
                        if (!win.equals(parentWindow)) {
                            driver.switchTo().window(win);
                            System.out.println("🆕 Switched to NEW tab");
                            break;
                        }
                    }
                } else {
                    driver.switchTo().window(parentWindow);
                    System.out.println("🧭 Opened in SAME tab");
                }


                handleAnyPopupIfPresent(driver);

                // ---------- PRODUCT NAME ----------
                String productName;
                try {
                    productName = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.tagName("h1"))
                    ).getText();
                } catch (Exception e) {
                    productName = driver.getTitle();
                }

                System.out.println("🔎 RAW productName >>> " + productName);

                String normalizedRawText = rawText.replaceAll("[^a-zA-Z0-9 ]", " ")
                        .replaceAll("\\s+", " ").toLowerCase().trim();

                String normalizedProductName = productName.replaceAll("[^a-zA-Z0-9 ]", " ")
                        .replaceAll("\\s+", " ").toLowerCase().trim();

                String[] productWords = normalizedProductName.split(" ");
                int matchedWords = 0;

                for (String word : productWords) {
                    if (word.length() >= 3 && normalizedRawText.contains(word)) {
                        matchedWords++;
                    }
                }

                double matchRatio = (double) matchedWords / productWords.length;

                if (matchRatio >= 0.6) {
                    productMatchStatus = "PASS";
                } else {
                    productMatchStatus = "FAIL";
                    reason = "Product name not sufficiently found in raw text";
                }

                // ---------- STOP IF NAME FAIL ----------
                if (!productMatchStatus.equals("PASS")) {
                    driver.close();
                    driver.switchTo().window(parentWindow);

                    Row reportRow = reportSheet.createRow(reportRowNum++);
                    reportRow.createCell(0).setCellValue(reportRowNum - 1);
                    reportRow.createCell(1).setCellValue(catalogId);
                    reportRow.createCell(2).setCellValue(pageId);
                    reportRow.createCell(3).setCellValue(productMatchStatus);
                    reportRow.createCell(4).setCellValue(purchaseActionStatus);
                    reportRow.createCell(5).setCellValue(reason);
                    continue;
                }

                // ---------- PURCHASE ACTION OR PRICE ----------
                purchaseActionStatus = "FAIL";

                js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                Thread.sleep(1200);

                List<WebElement> elements = driver.findElements(
                        By.xpath("//button | //a | //input[@type='submit' or @type='button']"));

                String matchedKeyword = "";
                String detectedText = "";

// ===== STEP 1: CHECK ADD TO CART / BUY ACTION =====
                for (WebElement el : elements) {

                    String normalizedText = (el.getText() + " " +
                            el.getAttribute("value") + " " +
                            el.getAttribute("title") + " " +
                            el.getAttribute("aria-label"))
                            .replaceAll("\\s+", " ")
                            .toLowerCase()
                            .trim();

                    if (normalizedText.isEmpty()) continue;

                    if (normalizedText.contains("add to cart")) {
                        matchedKeyword = "add to cart";
                    } else if (normalizedText.contains("shopping bag")) {
                        matchedKeyword = "shopping bag";
                    } else if (normalizedText.contains("add to bag")) {
                        matchedKeyword = "add to bag";
                    } else if (normalizedText.contains("buy now")) {
                        matchedKeyword = "buy now";
                    } else if (normalizedText.contains("checkout")) {
                        matchedKeyword = "checkout";
                    } else if (normalizedText.contains("warenkorb")) {
                        matchedKeyword = "warenkorb";
                    }

                    if (!matchedKeyword.isEmpty()) {
                        purchaseActionStatus = "PASS";
                        detectedText = normalizedText;
                        reason = "Purchase action found ";

                        System.out.println("✅ Purchase action verified");
                        System.out.println("Matched keyword : " + matchedKeyword);
                        System.out.println("Detected text   : " + detectedText);
                        break;
                    }
                }

// ===== STEP 2: CHECK PRICE ONLY IF ACTION NOT FOUND =====
                if (purchaseActionStatus.equals("FAIL")) {

                    System.out.println("🔍 No purchase action found, checking price...");

                    if (isPricePresent(driver)) {
                        purchaseActionStatus = "PASS";
                        reason = "Price found on product page";
                        System.out.println("✅ Purchase validated via price presence");
                    } else {
                        reason = "No purchase action or price found";
                        System.out.println("❌ Neither purchase action nor price found");
                    }
                }

                driver.close();
                driver.switchTo().window(windows.get(0));

            } catch (Exception e) {
                reason = "Exception: " + e.getMessage();
            }

// ---------- WRITE REPORT ----------
            Row reportRow = reportSheet.createRow(reportRowNum++);
            reportRow.createCell(0).setCellValue(reportRowNum - 1);
            reportRow.createCell(1).setCellValue(catalogId);
            reportRow.createCell(2).setCellValue(pageId);
            reportRow.createCell(3).setCellValue(productMatchStatus);
            reportRow.createCell(4).setCellValue(purchaseActionStatus);
            reportRow.createCell(5).setCellValue(reason);

        }
        // ---------- SAVE ----------
        FileOutputStream fos = new FileOutputStream(reportPath);
        reportWb.write(fos);
        fos.close();
        inputWb.close();
        reportWb.close();
        System.out.println("📊 Weekly Buy Now report generated successfully");
    }
}

