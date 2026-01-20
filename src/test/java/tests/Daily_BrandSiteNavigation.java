// Daily Check Code //
package tests;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.Test;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;

public class Daily_BrandSiteNavigation extends BaseTest {
    public static String cleanText(String text) {
        if (text == null) return "";

        return text
                .toLowerCase()
                // normalize curly quotes to normal apostrophe
                .replace("’", "'")
                .replace("‘", "'")

                // remove special characters (keep numbers & letters)
                .replaceAll("[|.,/\\\\()\\-]", " ")

                // fix letter + number split: "stitz 2" → "stitz2"
                .replaceAll("([a-zA-Z])\\s+(\\d)", "$1$2")

                // normalize spaces
                .replaceAll("\\s+", " ")
                .trim();
    }
    public static TitleResult extractBrandTitle(WebDriver driver, WebDriverWait wait, JavascriptExecutor js) {

        TitleResult result;

        // 1️⃣ Try without scrolling
        result = tryGetTitleWithSource(driver, wait);
        if (result != null) return result;

        // 2️⃣ Scroll & retry
        js.executeScript("window.scrollTo(0, document.body.scrollHeight/2);");
        sleep(800);

        result = tryGetTitleWithSource(driver, wait);
        if (result != null) return result;

        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        sleep(800);

        result = tryGetTitleWithSource(driver, wait);
        if (result != null) return result;

        // 3️⃣ Final fallback
        return new TitleResult(driver.getTitle().trim(), "browser-title");
    }

    public static TitleResult tryGetTitleWithSource(WebDriver driver, WebDriverWait wait) {

        String[] selectors = {
                "h1",
                "h1 span",
                "div.title",
                "div.product-title",
                "div[class*='title']"
        };

        for (String css : selectors) {
            try {
                WebElement el = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css))
                );
                String text = el.getText().trim();
                if (!text.isEmpty()) {
                    return new TitleResult(text, css);
                }
            } catch (Exception ignored) {}
        }

        return null;
    }

    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {}
    }
    public static String extractProductFromRaw(String rawText, String productName) {

        if (rawText == null || rawText.trim().isEmpty()) {
            return "";
        }

        if (productName == null || productName.trim().isEmpty()) {
            return "";
        }

        String cleanRaw = cleanText(rawText);
        String cleanProduct = cleanText(productName);

        // Case 1: full product name found
        if (cleanRaw.contains(cleanProduct)) {
            return productName;
        }

        // Case 2: word-by-word match (Ping + Pong split)
        StringBuilder matched = new StringBuilder();
        for (String word : cleanProduct.split(" ")) {
            if (cleanRaw.contains(word)) {
                matched.append(word).append(" ");
            }
        }

        return matched.toString().trim();
    }

    static class TitleResult {
        String title;
        String source;

        TitleResult(String title, String source) {
            this.title = title;
            this.source = source;
        }
    }




    @Test
    public void verifyBrandSiteTitles() throws Exception {

        String excelPath = "Daily_FilteredPages_January.xlsx";
        FileInputStream fis = new FileInputStream(new File(excelPath));
        Workbook wb = new XSSFWorkbook(fis);
        Sheet sheet = wb.getSheetAt(wb.getNumberOfSheets() - 1);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(35));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // === CREATE NEW RESULT WORKBOOK ===
        String resultExcelPath = "Daily_BrandSiteResults_January.xlsx";
        Workbook resultWb;

// 🔹 If file exists → OPEN it
        File resultFile = new File(resultExcelPath);
        if (resultFile.exists()) {
            FileInputStream resultFis = new FileInputStream(resultFile);
            resultWb = new XSSFWorkbook(resultFis);
            resultFis.close();
        }
// 🔹 Else → CREATE new file
        else {
            resultWb = new XSSFWorkbook();
        }


        // === SHEET NAME AS TODAY'S DATE ===
        String today = java.time.LocalDate.now().toString();   // Example: 2025-02-10

        // Check if sheet exists (in this new workbook normally it won't, but good for future use)
        Sheet resultSheet = resultWb.getSheet(today);

        if (resultSheet != null) {
            int index = resultWb.getSheetIndex(resultSheet);
            resultWb.removeSheetAt(index);
        }

        // Create fresh sheet for today
        resultSheet = resultWb.createSheet(today);

        // === HEADER ROW ===
        Row header = resultSheet.createRow(0);
        header.createCell(0).setCellValue("SL NO");
        header.createCell(1).setCellValue("Catalog ID");
        header.createCell(2).setCellValue("Page ID");
        header.createCell(3).setCellValue("Title on Brand Page");
        header.createCell(4).setCellValue("Extracted Title");
        header.createCell(5).setCellValue("Result Status");
        // === RESULT CELL STYLES ===
        CellStyle passStyle = resultWb.createCellStyle();
        passStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        passStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle failStyle = resultWb.createCellStyle();
        failStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        failStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle partialStyle = resultWb.createCellStyle();
        partialStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
        partialStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle defaultStyle = resultWb.createCellStyle();
        // === SUMMARY STYLES ===
        CellStyle headerStyle = resultWb.createCellStyle();
        Font boldFont = resultWb.createFont();
        boldFont.setBold(true);
        headerStyle.setFont(boldFont);

        CellStyle greenStyle = resultWb.createCellStyle();
        greenStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        greenStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        greenStyle.setFont(boldFont);

        CellStyle redStyle = resultWb.createCellStyle();
        redStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        redStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        redStyle.setFont(boldFont);

        CellStyle orangeStyle = resultWb.createCellStyle();
        orangeStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
        orangeStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        orangeStyle.setFont(boldFont);

        CellStyle grayStyle = resultWb.createCellStyle();
        grayStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        grayStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        grayStyle.setFont(boldFont);




        int rowIndex = 1;// result sheet row index
        int totalCount = 0;
        int passCount = 0;
        int failCount = 0;
        int partialCount = 0;
        int rawNotFoundCount = 0;


        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);
            if (row == null) break;

// SAFE CELL READ
            String pageId = row.getCell(1) != null ? row.getCell(1).getStringCellValue().trim() : "";
            String catalogId = row.getCell(2) != null ? row.getCell(2).getStringCellValue().trim() : "";
            String rawText = row.getCell(4) != null ? row.getCell(4).getStringCellValue().trim() : "";

// 🔴 STOP when both are empty
            if (pageId.isEmpty() && catalogId.isEmpty()) {
                System.out.println("✅ Reached last valid catalog. Stopping execution.");
                break;
            }

//            String pageId = row.getCell(1).getStringCellValue().trim();
//            String catalogId = row.getCell(2).getStringCellValue().trim();
//            String rawText = row.getCell(4).getStringCellValue().trim();

            String fullTitle = "";
            String productName = "";
            String resultStatus = "FAIL";

            ArrayList<String> tabs = null;

            try {

                String url = "https://designcatalogs.com/catalog/" + catalogId + "?scrollTo=" + pageId;
                System.out.println("\nOpening: " + url);
                driver.get(url);
                Thread.sleep(3000);

                // Cookie
                try {
                    WebElement accept = wait.until(
                            ExpectedConditions.elementToBeClickable(
                                    By.xpath("//button[contains(text(),'Accept')]"))
                    );
                    js.executeScript("arguments[0].click();", accept);
                } catch (Exception ignore) {}

                // 🔥 SAFE PAGE BLOCK
                WebElement pageBlock = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.id("catalog-page-" + pageId)
                        )
                );

                WebElement viewBrandButton = pageBlock.findElement(
                        By.xpath(".//button[contains(text(),'View on Brand Site')]")
                );
                js.executeScript("arguments[0].click();", viewBrandButton);

                WebElement continueBtn = wait.until(
                        ExpectedConditions.elementToBeClickable(By.id("pop-up-approve"))
                );
                js.executeScript("arguments[0].click();", continueBtn);

                tabs = new ArrayList<>(driver.getWindowHandles());
                driver.switchTo().window(tabs.get(1));

                // Brand site cookie
                try {
                    WebElement accept = wait.until(
                            ExpectedConditions.elementToBeClickable(
                                    By.xpath("//button[contains(text(),'Accept')]"))
                    );
                    js.executeScript("arguments[0].click();", accept);
                } catch (Exception ignore) {}

                TitleResult titleResult = extractBrandTitle(driver, wait, js);
                fullTitle = titleResult.title;

                System.out.println("Title on Brand Page : " + fullTitle);
                System.out.println("Title picked using : " + titleResult.source);

// BRAND reference
                productName = fullTitle;




                // RAW TEXT CHECK
                if (rawText == null || rawText.trim().isEmpty() || rawText.length() < 3) {

                    System.out.println("⚠ RAW TEXT NOT FOUND for Catalog: "
                            + catalogId + " Page: " + pageId);

                    resultStatus = "RAW TEXT NOT FOUND";
                    productName = "";   // ✅ Extracted column should be blank


                } else {

                    String cleanRaw = cleanText(rawText);
                    String cleanFull = cleanText(fullTitle);
                    String extractedFromRaw = extractProductFromRaw(rawText, fullTitle);
                    productName = extractedFromRaw;   // ✅ what goes to Excel


// Count word match
                    int matched = 0;
                    for (String w : cleanFull.split(" ")) {
                        if (cleanRaw.contains(w)) matched++;
                    }

                    double matchPercent = (matched * 100.0) / cleanFull.split(" ").length;

                    if (matchPercent >= 80) {
                        resultStatus = "PASS";
                    } else if (!extractedFromRaw.isEmpty()) {
                        resultStatus = "PARTIAL MATCH";
                    } else {
                        resultStatus = "FAIL";
                    }

// ✅ THIS is what goes to Excel now
                    productName = extractedFromRaw;

                }


            } catch (Exception e) {

                System.out.println("❌ ERROR for Catalog: " + catalogId + " Page: " + pageId);
                System.out.println("Reason: " + e.getMessage());

                resultStatus = "ERROR – " + e.getClass().getSimpleName();

            } finally {

                // ALWAYS WRITE RESULT
                Row resultRow = resultSheet.createRow(rowIndex);
                resultRow.createCell(0).setCellValue(rowIndex);
                resultRow.createCell(1).setCellValue(catalogId);
                resultRow.createCell(2).setCellValue(pageId);
                resultRow.createCell(3).setCellValue(fullTitle);
                resultRow.createCell(4).setCellValue(productName);
                // === RESULT STATUS WITH COLOR ===
                Cell statusCell = resultRow.createCell(5);
                statusCell.setCellValue(resultStatus);

                if ("PASS".equalsIgnoreCase(resultStatus)) {
                    statusCell.setCellStyle(passStyle);
                }
                else if ("FAIL".equalsIgnoreCase(resultStatus)) {
                    statusCell.setCellStyle(failStyle);
                }
                else if ("PARTIAL MATCH".equalsIgnoreCase(resultStatus)) {
                    statusCell.setCellStyle(partialStyle);
                }
                else {
                    statusCell.setCellStyle(defaultStyle);
                }
                totalCount++;

                switch (resultStatus) {
                    case "PASS":
                        passCount++;
                        break;
                    case "FAIL":
                        failCount++;
                        break;
                    case "PARTIAL MATCH":
                        partialCount++;
                        break;
                    case "RAW TEXT NOT FOUND":
                        rawNotFoundCount++;
                        break;
                }

                rowIndex++;

                // CLEANUP TABS
                try {
                    if (driver.getWindowHandles().size() > 1) {
                        driver.close();
                        driver.switchTo().window(new ArrayList<>(driver.getWindowHandles()).get(0));
                    }
                } catch (Exception ignore) {}
            }
        }
        // === SHIFT EXISTING ROWS DOWN ===
        resultSheet.shiftRows(0, resultSheet.getLastRowNum(), 7);

// === SUMMARY HEADER ===
        Row summaryHeader = resultSheet.createRow(0);
        Cell summaryTitle = summaryHeader.createCell(0);
        summaryTitle.setCellValue("SUMMARY");
        summaryTitle.setCellStyle(headerStyle);

// === SUMMARY DATA ===
        Object[][] summaryData = {
                {"Total Count", totalCount, headerStyle},
                {"PASS", passCount, greenStyle},
                {"FAIL", failCount, redStyle},
                {"PARTIAL MATCH", partialCount, orangeStyle},
                {"RAW TEXT NOT FOUND", rawNotFoundCount, grayStyle}
        };

        int summaryRowIndex = 1;
        for (Object[] rowData : summaryData) {
            Row r = resultSheet.createRow(summaryRowIndex++);
            Cell label = r.createCell(0);
            Cell value = r.createCell(1);

            label.setCellValue((String) rowData[0]);
            value.setCellValue((Integer) rowData[1]);

            label.setCellStyle((CellStyle) rowData[2]);
            value.setCellStyle((CellStyle) rowData[2]);
        }

// Space row
        resultSheet.createRow(summaryRowIndex);



// SAVE RESULT FILE
//        String resultExcelPath = "Daily_BrandSiteResults.xlsx";
        FileOutputStream fos = new FileOutputStream(resultExcelPath);
        resultWb.write(fos);
        fos.close();
        resultWb.close();

        System.out.println("✅ Daily_BrandSiteResults_January.xlsx updated successfully.");


        driver.quit();
        wb.close();

    }
}