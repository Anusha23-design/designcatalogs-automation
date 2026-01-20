package tests;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.Test;

import java.io.*;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

public class Daily_Combined_Brandsite_Buynow_Test extends BaseTestPreview {

    WebDriverWait wait;
    JavascriptExecutor js;

    // ===================== SUMMARY COUNTERS =====================
    int brandsitePass = 0;
    int brandsitePartial = 0;
    int brandsiteFail = 0;

    int buyNowPass = 0;
    int buyNowFail = 0;
    int buyNowSkipped = 0;

    // ===================== HELPERS =====================

    private void closePopupIfAny() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(By.id("pop-up-approve"))).click();
        } catch (Exception ignored) {}
    }

    private boolean isPriceVisible() {
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        return driver.findElements(By.xpath(
                "//*[contains(text(),'€') or contains(text(),'$') or contains(text(),'₹')]"
        )).size() > 0;
    }

    private void removeBlockingOverlays() {
        try {
            js.executeScript(
                    "document.querySelectorAll(" +
                            "'#cm, [role=\"dialog\"], .cloud, .overlay, .modal'" +
                            ").forEach(e => e.remove());"
            );
        } catch (Exception ignored) {}
    }

    private void waitUntilCorrectPageLoaded(WebDriverWait wait, String pageId) {
        wait.until(d -> {
            for (WebElement el : d.findElements(By.cssSelector("div.font-smaller.catalog-page-id"))) {
                if (el.isDisplayed() && el.getText().contains(pageId)) {
                    return true;
                }
            }
            return false;
        });
    }
    private boolean isPricePresent(WebDriver driver) {

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollBy(0, document.body.scrollHeight / 2);");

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

        List<WebElement> schemaPrices = driver.findElements(By.xpath(
                "//*[@itemprop='price' and @content]"
        ));

        if (!schemaPrices.isEmpty()) {
            System.out.println("💰 Schema price detected");
            return true;
        }

        return false;
    }


    // ===================== TEST =====================

    @Test
    public void dailyCombinedValidation() throws Exception {
        ArrayList<String> tabs = new ArrayList<>();

        Workbook inputWb = WorkbookFactory.create(new FileInputStream("Daily_Brandsite_Buynow_Data.xlsx"));
        Sheet sheet = inputWb.getSheetAt(0);

        String reportFile = "/Users/Anusha/Library/CloudStorage/OneDrive-DesignstandardAG/Daily_Brandsite_Buynow_Report_January.xlsx";
        Workbook reportWb;

        File report = new File(reportFile);
        if (report.exists()) {
            reportWb = WorkbookFactory.create(new FileInputStream(report));
        } else {
            reportWb = new XSSFWorkbook();
        }

        Sheet reportSheet = reportWb.createSheet(LocalDate.now().toString());

        // ===================== STYLES =====================
        CellStyle passStyle = reportWb.createCellStyle();
        passStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle failStyle = reportWb.createCellStyle();
        failStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle skippedStyle = reportWb.createCellStyle();
        skippedStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        skippedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // ===================== HEADER =====================
        int SUMMARY_ROWS = 12;
        Row header = reportSheet.createRow(SUMMARY_ROWS);

        String[] headers = {
                "Sl",
                "Catalog",
                "Page",
                "Action",
                "Status",
                "Title",
                "Buyable",
                "Remarks",
                "Page on DC",
                "Link to Product"
        };

        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }

        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        js = (JavascriptExecutor) driver;

        int slNo = 1;
        int outRow = SUMMARY_ROWS + 1;

        // ===================== LOOP =====================
        for (int i = 1; i <= sheet.getPhysicalNumberOfRows() - 1; i++) {

            Row r = sheet.getRow(i);
            if (r == null) continue;

            String pageId = r.getCell(1) != null
                    ? r.getCell(1).toString().split("\\.")[0]
                    : "";

            String catalogId = r.getCell(2) != null
                    ? r.getCell(2).toString().split("\\.")[0]
                    : "";

            String rawText = r.getCell(4) != null
                    ? r.getCell(4).toString().toLowerCase()
                    : "";

            // ⛔ SKIP EMPTY ROWS
            if (catalogId.isEmpty() || pageId.isEmpty()) {
                continue;
            }

            String action = "—";
            String status = "—";
            String title = "—";
            String buyable = "—";
            String remarks = "—";
            String dcPageLink = "—";
            String productLink = "—";
            String validationTitle = "";
            dcPageLink = "https://designcatalogs.com/en/catalog/"
                    + catalogId + "?scrollTo=" + pageId;


            // ================= RAW TEXT GATE =================
            if (rawText.isEmpty()
                    || rawText.equalsIgnoreCase("raw text not found")
                    || rawText.equalsIgnoreCase("n/a")
                    || rawText.equalsIgnoreCase("--")) {

                remarks = "Raw text missing in input Excel";
// do NOT touch Buy Now counters


                Row out = reportSheet.createRow(outRow++);
                out.createCell(0).setCellValue(slNo++);
                out.createCell(1).setCellValue(catalogId);
                out.createCell(2).setCellValue(pageId);
                out.createCell(3).setCellValue(action);
                out.createCell(4).setCellValue(status);
                out.createCell(5).setCellValue(title);
                out.createCell(6).setCellValue(buyable);
                out.createCell(7).setCellValue(remarks);
                out.createCell(8).setCellValue("—");
                out.createCell(9).setCellValue("—");
                continue;
            }

            // ================= OPEN DC PAGE =================
            driver.get("https://preview.designcatalogs.com/en/catalog/" + catalogId + "?scrollTo=" + pageId);
            waitUntilCorrectPageLoaded(wait, pageId);

            WebElement pageBlock = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("catalog-page-" + pageId))
            );

            // ================= BRAND SITE =================
            List<WebElement> brandBtns = pageBlock.findElements(
                    By.xpath(".//button[contains(text(),'View on Brand')]")
            );

            if (!brandBtns.isEmpty()) {
                action = "Brandsite";
                brandBtns.get(0).click();
                closePopupIfAny();

                tabs.clear();
                tabs.addAll(driver.getWindowHandles());

                driver.switchTo().window(tabs.get(1));

                title = driver.getTitle();
                validationTitle = title.toLowerCase();
                productLink = driver.getCurrentUrl();


            }

            // ================= BUY NOW (ONLY IF NO BRAND SITE) =================
            if (!action.equals("Brandsite")) {

                WebElement buyNow;
                try {
                    buyNow = pageBlock.findElement(
                            By.xpath(".//button[normalize-space()='Buy Now']")
                    );
                } catch (Exception e) {
                    System.out.println("❌ Buy Now button not found");
                    continue;
                }

                action = "Buy Now";
                System.out.println("👉 Buy Now button found");

                // ---------- READ LEFT / RIGHT PAGE IDS ----------
                String leftPageId = "";
                String rightPageId = "";

                try {
                    WebElement pageIdBlock = pageBlock.findElement(
                            By.cssSelector(".catalog-page-id")
                    );

                    String pageIdText = pageIdBlock.getText().replace("ID", "").trim();
                    String[] parts = pageIdText.split("\\|");

                    if (parts.length == 2) {
                        leftPageId = parts[0].trim();
                        rightPageId = parts[1].trim();
                    } else if (parts.length == 1) {
                        leftPageId = parts[0].trim();
                    }

                    System.out.println("📄 LEFT Page ID  : " + leftPageId);
                    System.out.println("📄 RIGHT Page ID : " + rightPageId);

                } catch (Exception e) {
                    System.out.println("ℹ️ No page split detected");
                }

                // ---------- CLICK BUY NOW ----------
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", buyNow);
                Thread.sleep(500);
                js.executeScript("arguments[0].click();", buyNow);
                System.out.println("🖱 Buy Now clicked");

                // ---------- HANDLE BUY NOW OVERLAY ----------
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".img-popup-container")
                ));
                System.out.println("✅ Buy Now overlay visible");

                boolean isSplit = !leftPageId.isEmpty() && !rightPageId.isEmpty();

                if (isSplit) {

                    if (pageId.equals(leftPageId)) {
                        WebElement leftPane = wait.until(
                                ExpectedConditions.elementToBeClickable(By.id("split-left"))
                        );
                        js.executeScript("arguments[0].click();", leftPane);
                        System.out.println("➡ Clicked LEFT split pane");

                    } else if (pageId.equals(rightPageId)) {
                        WebElement rightPane = wait.until(
                                ExpectedConditions.elementToBeClickable(By.id("split-right"))
                        );
                        js.executeScript("arguments[0].click();", rightPane);
                        System.out.println("➡ Clicked RIGHT split pane");

                    } else {
                        throw new RuntimeException("❌ PageId does not match left/right IDs");
                    }

                } else {
                    WebElement approve = wait.until(
                            ExpectedConditions.elementToBeClickable(By.id("pop-up-approve"))
                    );
                    js.executeScript("arguments[0].click();", approve);
                    System.out.println("➡ Single page Buy Now approved");
                }

                // ---------- WAIT FOR PRODUCT TAB ----------
                System.out.println("⏳ Waiting for product page tab...");
                wait.until(d -> d.getWindowHandles().size() > 1);

// ✅ reuse shared variable
                tabs.clear();
                tabs.addAll(driver.getWindowHandles());

// ---------- SWITCH TO PRODUCT TAB ----------
                driver.switchTo().window(tabs.get(1));

                title = driver.getTitle();
                validationTitle = title.toLowerCase();
                productLink = driver.getCurrentUrl();

                System.out.println("🌐 Product page opened: " + productLink);


            }
            // Ensure driver is on product tab
            tabs.clear();
            tabs.addAll(driver.getWindowHandles());

            if (tabs.size() > 1) {
                driver.switchTo().window(tabs.get(1));
            }



            // ================= FINAL VALIDATION =================
            if (!productLink.isEmpty()) {

                // ---------- PRODUCT NAME ----------
                String productName;
                try {
                    productName = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.tagName("h1"))
                    ).getText();
                } catch (Exception e) {
                    productName = title;
                }

                System.out.println("🧾 Product name: " + productName);

                String normRaw = rawText.replaceAll("[^a-zA-Z0-9 ]", " ")
                        .replaceAll("\\s+", " ")
                        .toLowerCase()
                        .trim();

                String normProduct = productName.replaceAll("[^a-zA-Z0-9 ]", " ")
                        .replaceAll("\\s+", " ")
                        .toLowerCase()
                        .trim();

                String[] words = normProduct.split(" ");
                int matched = 0;

                for (String w : words) {
                    if (w.length() < 3) continue;
                    if (normRaw.contains(w)) matched++;
                }

                double matchRatio = (double) matched / words.length;
                System.out.println("📊 Name match ratio: " + matchRatio);

                if (matchRatio < 0.6) {

                    if (action.equals("Brandsite")) {
                        status = "PARTIAL";
                        remarks = "Product name partially matched";
                        brandsitePartial++;
                    } else {
                        status = "FAIL";
                        remarks = "Product name not sufficiently matched";
                        buyNowFail++;
                    }

                }


                else {

                    // ================= BRAND SITE =================
                    if (action.equals("Brandsite")) {

                        status = "PASS";
                        remarks = "Product name matched";
                        brandsitePass++;

                    }

                    // ================= BUY NOW =================
                    else {

                        System.out.println("🔍 Checking purchase action / price");

                        boolean purchaseFound = false;
                        String buyableEvidence = "—";

                        List<WebElement> elements = driver.findElements(
                                By.xpath("//button | //a | //input[@type='submit' or @type='button']")
                        );

                        for (WebElement el : elements) {

                            String text = (el.getText() + " " +
                                    el.getAttribute("value") + " " +
                                    el.getAttribute("title") + " " +
                                    el.getAttribute("aria-label"))
                                    .replaceAll("\\s+", " ")
                                    .toLowerCase()
                                    .trim();

                            if (text.contains("add to cart")
                                    || text.contains("add to bag")
                                    || text.contains("buy now")
                                    || text.contains("checkout")
                                    || text.contains("shopping bag")
                                    || text.contains("warenkorb")) {

                                System.out.println("✅ Purchase action found: " + text);
                                purchaseFound = true;
                                buyableEvidence = "Purchase action";
                                break;
                            }
                        }

                        if (!purchaseFound && isPricePresent(driver)) {
                            System.out.println("✅ Price detected instead of action");
                            purchaseFound = true;
                            buyableEvidence = "Price";
                        }

                        if (purchaseFound) {
                            status = "PASS";
                            remarks = "Buyable product verified";
                            buyable = buyableEvidence;
                            buyNowPass++;
                        } else {
                            status = "FAIL";
                            remarks = "No purchase action or price found";
                            buyNowFail++;
                        }

                    }

                }

                // ---------- CLOSE PRODUCT TAB ----------
                driver.close();
                driver.switchTo().window(tabs.get(0));

            } else {

                status = "FAIL";
                remarks = "Buy Now did not navigate to product page";
                buyNowSkipped++;
            }


            // ================= WRITE REPORT =================
            Row out = reportSheet.createRow(outRow++);
            out.createCell(0).setCellValue(slNo++);
            out.createCell(1).setCellValue(catalogId);
            out.createCell(2).setCellValue(pageId);
            out.createCell(3).setCellValue(action);

            Cell statusCell = out.createCell(4);
            statusCell.setCellValue(status);
            statusCell.setCellStyle(
                    status.equals("PASS") ? passStyle :
                            status.equals("FAIL") ? failStyle : skippedStyle
            );

            out.createCell(5).setCellValue(title);
            out.createCell(6).setCellValue(buyable);
            out.createCell(7).setCellValue(remarks);
            out.createCell(8).setCellValue(
                    (status.equals("FAIL") || status.equals("PARTIAL")) ? dcPageLink : "—"
            );

            out.createCell(9).setCellValue(status.equals("FAIL") ? productLink : "—");
        }

        writeSummary(reportSheet);

        FileOutputStream fos = new FileOutputStream(reportFile);
        reportWb.write(fos);
        fos.close();

        reportWb.close();
        inputWb.close();
//        String sharePointLink = "https://designstandard-my.sharepoint.com/:x:/g/personal/anusha_designstandard_ch/IQAXtNd5yPmQTL4hT_VJYyW8AdKdw_2RuMRGvI4bT4lvNyU?e=yIdnnF";

        TeamsNotifier.sendSummary(
                brandsitePass,
                brandsitePartial,
                brandsiteFail,
                buyNowPass,
                buyNowFail,
                buyNowSkipped,
                "Daily_Brandsite_Buynow_Report_January.xlsx",
                "https://designstandard-my.sharepoint.com/:x:/g/personal/anusha_designstandard_ch/IQAXtNd5yPmQTL4hT_VJYyW8AdKdw_2RuMRGvI4bT4lvNyU?e=yIdnnF"
        );
    }

    private void writeSummary(Sheet sheet) {
        int row = 0;

        sheet.createRow(row++).createCell(0)
                .setCellValue("Daily Brandsite and Buynow button  Validation Summary");

        row++;
        sheet.createRow(row++).createCell(0).setCellValue("Brandsite");
        sheet.createRow(row++).createCell(0).setCellValue("PASS : " + brandsitePass);
        sheet.createRow(row++).createCell(0).setCellValue("FAIL : " + brandsiteFail);
        sheet.createRow(row++).createCell(0).setCellValue("PARTIAL : " + brandsitePartial);

        row++;
        sheet.createRow(row++).createCell(0).setCellValue("Buy Now");
        sheet.createRow(row++).createCell(0).setCellValue("PASS : " + buyNowPass);
        sheet.createRow(row++).createCell(0).setCellValue("FAIL : " + buyNowFail);
        sheet.createRow(row++).createCell(0).setCellValue("SKIPPED : " + buyNowSkipped);
    }
}
