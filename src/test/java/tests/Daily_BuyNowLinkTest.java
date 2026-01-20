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

public class Daily_BuyNowLinkTest extends BaseTestPreview {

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



    @Test
    public void verifyBuyNowLinkFromExcelData() throws Exception {

        // ---------- INPUT EXCEL ----------
        Workbook inputWb = WorkbookFactory.create(new FileInputStream("Daily_FilteredBuyNowData.xlsx"));
        Sheet inputSheet = inputWb.getSheetAt(0);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // ---------- REPORT EXCEL ----------
        String reportPath = "Daily_BuyNowReport.xlsx";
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
                WebElement buyNow;

                try {
                    buyNow = wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[normalize-space()='Buy Now']")));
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

                    continue; // ⬅⬅ skip everything else
                }
                // ---------- READ PAGE IDS (LEFT / RIGHT) ----------
                String leftPageId = "";
                String rightPageId = "";

                try {
                    WebElement pageIdBlock = driver.findElement(
                            By.cssSelector(".catalog-page-id")
                    );

                    String pageIdText = pageIdBlock.getText().trim();
                    // Example: "ID 25521 | ID 25522"

                    String[] parts = pageIdText.replace("ID", "").split("\\|");

                    if (parts.length == 2) {
                        leftPageId = parts[0].trim();
                        rightPageId = parts[1].trim();
                    } else if (parts.length == 1) {
                        leftPageId = parts[0].trim(); // single page
                    }

                    System.out.println("📄 LEFT Page ID  : " + leftPageId);
                    System.out.println("📄 RIGHT Page ID : " + rightPageId);

                } catch (Exception e) {
                    System.out.println("ℹ️ No page split detected");
                }


                // ---------- BUY NOW ----------
                buyNow = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Buy Now']")));
                js.executeScript("arguments[0].click();", buyNow);
                // ---------- HANDLE SPLIT BUY NOW POPUP ----------
                try {
                    WebElement popup = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(
                                    By.cssSelector(".img-popup-container")
                            )
                    );

                    boolean isSplit = !leftPageId.isEmpty() && !rightPageId.isEmpty();

                    if (isSplit) {
                        Actions actions = new Actions(driver);

                        if (pageId.equals(leftPageId)) {
                            WebElement leftPane = driver.findElement(By.id("split-left"));
                            actions.moveToElement(leftPane).perform();
                            leftPane.click();
                            System.out.println("➡ Clicking LEFT page based on pageId");

                        } else if (pageId.equals(rightPageId)) {
                            WebElement rightPane = driver.findElement(By.id("split-right"));
                            actions.moveToElement(rightPane).perform();
                            rightPane.click();
                            System.out.println("➡ Clicking RIGHT page based on pageId");

                        } else {
                            throw new RuntimeException("PageId does not match left/right IDs");
                        }

                    } else {
                        // ---------- SINGLE PAGE FLOW ----------
                        WebElement cont = wait.until(
                                ExpectedConditions.elementToBeClickable(By.id("pop-up-approve"))
                        );
                        cont.click();
                        System.out.println("➡ Single page Buy Now");
                    }

                } catch (Exception e) {
                    System.out.println("❌ Buy Now popup handling failed: " + e.getMessage());
                    throw e;
                }

                ArrayList<String> tabs = new ArrayList<>(driver.getWindowHandles());
                driver.switchTo().window(tabs.get(1));
                handleAnyPopupIfPresent(driver);
                // ---------- PRODUCT NAME ----------
                // ---------- PRODUCT NAME (DEBUG) ----------
                String productName;
                try {
                    productName = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.tagName("h1"))).getText();
                } catch (Exception e) {
                    productName = driver.getTitle();
                }

                System.out.println("🔎 RAW productName from page >>>");
                System.out.println("[" + productName + "]");

                // ---------- NAME VALIDATION (GENERIC & SAFE) ----------

                String normalizedRawText = rawText
                        .replaceAll("[^a-zA-Z0-9 ]", " ")
                        .replaceAll("\\s+", " ")
                        .toLowerCase()
                        .trim();

                String normalizedProductName = productName
                        .replaceAll("[^a-zA-Z0-9 ]", " ")
                        .replaceAll("\\s+", " ")
                        .toLowerCase()
                        .trim();

                System.out.println("🔎 NORMALIZED RAW TEXT >>>");
                System.out.println("[" + normalizedRawText + "]");

                System.out.println("🔎 NORMALIZED PRODUCT NAME >>>");
                System.out.println("[" + normalizedProductName + "]");

                String[] productWords = normalizedProductName.split(" ");
                int matchedWords = 0;

                for (String word : productWords) {
                    if (word.length() < 3) continue;   // ignore very small words
                    if (normalizedRawText.contains(word)) {
                        matchedWords++;
                    }
                }

                double matchRatio = (double) matchedWords / productWords.length;

                System.out.println("🔎 Matched words : " + matchedWords + " / " + productWords.length);
                System.out.println("🔎 Match ratio   : " + matchRatio);

                if (matchRatio >= 0.6) {   // ✅ threshold
                    productMatchStatus = "PASS";
                    System.out.println("✅ Product name matched (fuzzy)");
                } else {
                    productMatchStatus = "FAIL";
                    reason = "Product name not sufficiently found in raw text";
                    System.out.println("❌ Product name NOT matched");
                }


                // ---------- STOP IF PRODUCT NAME NOT MATCHED ----------
                if (!productMatchStatus.equals("PASS")) {

                    System.out.println("⏭ Skipping purchase action due to name mismatch");
                    driver.close();
                    driver.switchTo().window(tabs.get(0));
                    Row reportRow = reportSheet.createRow(reportRowNum++);
                    reportRow.createCell(0).setCellValue(reportRowNum - 1);
                    reportRow.createCell(1).setCellValue(catalogId);
                    reportRow.createCell(2).setCellValue(pageId);
                    reportRow.createCell(3).setCellValue(productMatchStatus);
                    reportRow.createCell(4).setCellValue(purchaseActionStatus);
                    reportRow.createCell(5).setCellValue(reason);
                    continue;   // 🔴 THIS IS THE KEY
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
                driver.switchTo().window(tabs.get(0));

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
        System.out.println("📊 Daily Buy Now report generated successfully");
    }
}
