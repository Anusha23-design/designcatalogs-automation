package tests;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.apache.poi.ss.usermodel.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;

import java.io.File;
import java.io.FileInputStream;
import java.time.Duration;
import java.util.*;

public class AllBrandsTest {

    WebDriver driver;
    Map<String, Integer> expectedCounts = new HashMap<>();
    WebDriverWait wait;

    @BeforeClass
    public void setup() throws Exception {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // 🧾 Load expected counts from Excel
        FileInputStream fis = new FileInputStream(new File("src/test/resources/testdata/brands.xlsx"));
        Workbook wb = WorkbookFactory.create(fis);
        Sheet sheet = wb.getSheetAt(0);
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String brand = row.getCell(0).getStringCellValue().trim();
            int count = (int) row.getCell(1).getNumericCellValue();
            expectedCounts.put(brand, count);
        }
        fis.close();

        // 🌐 Open website with direct login
        driver.get("https://design:Jimithepoodle2006@designcatalogs.com/brands");
        Thread.sleep(5000);
    }

    @Test(description = "Verify all brand counts from A to Z")
    @Description("Scrolls through all brands till Z, compares catalog count with Excel data, logs results in Allure, and continues even on mismatch.")
    public void verifyAllBrandsTillZ() throws Exception {

        Actions actions = new Actions(driver);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        SoftAssert softAssert = new SoftAssert();
        int brandsChecked = 0;

        StringBuilder summary = new StringBuilder();
        summary.append("🧾 **Brand Count Comparison Summary**\n\n");

        while (true) {
            List<WebElement> brandNames = driver.findElements(By.cssSelector("span.designer-name.font-h2-small-bold"));
            List<WebElement> brandImages = driver.findElements(By.cssSelector("img[onclick^='showPartner']"));

            if (brandImages.isEmpty()) {
                System.out.println("✅ No more brand images found — reached end (Z).");
                break;
            }

            for (int i = 0; i < brandImages.size(); i++) {
                try {
                    String brandName = brandNames.get(i).getText().trim();
                    WebElement imageElement = brandImages.get(i);

                    js.executeScript("arguments[0].scrollIntoView(true);", imageElement);
                    Thread.sleep(1000);

                    try {
                        wait.until(ExpectedConditions.elementToBeClickable(imageElement));
                        imageElement.click();
                    } catch (Exception e) {
                        js.executeScript("arguments[0].click();", imageElement);
                    }

                    WebElement countElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("span.ais-Stats-text.designers-title.filter-stats-text")));

                    String countText = countElement.getText().trim()
                            .replace(" Catalogs", "")
                            .replace(" Catalog", "")
                            .trim();

                    int actualCount = Integer.parseInt(countText);
                    int expectedCount = expectedCounts.getOrDefault(brandName, -1);

                    System.out.println("🔍 Checking brand: " + brandName);
                    System.out.println("📊 Expected: " + expectedCount + " | 🌐 Actual: " + actualCount);

                    if (expectedCount == actualCount) {
                        System.out.println("✅ Count matches for " + brandName);
                        summary.append("✅ ").append(brandName)
                                .append(" → Expected: ").append(expectedCount)
                                .append(", Actual: ").append(actualCount).append("\n");
                    } else {
                        System.out.println("❌ Count mismatch for " + brandName);
                        summary.append("❌ ").append(brandName)
                                .append(" → Expected: ").append(expectedCount)
                                .append(", Actual: ").append(actualCount).append("\n");
                    }

                    Allure.addAttachment("Brand Result",
                            brandName + " → Expected: " + expectedCount + " | Actual: " + actualCount);

                    // Soft assertion (doesn't stop test)
                    softAssert.assertEquals(actualCount, expectedCount,
                            "Count mismatch for brand: " + brandName);

                    driver.navigate().back();
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("span.designer-name.font-h2-small-bold")));
                    Thread.sleep(3000);

                    brandsChecked++;

                    brandNames = driver.findElements(By.cssSelector("span.designer-name.font-h2-small-bold"));
                    brandImages = driver.findElements(By.cssSelector("img[onclick^='showPartner']"));

                } catch (Exception e) {
                    System.out.println("⚠️ Error at brand #" + (brandsChecked + 1) + ": " + e.getMessage());
                    Allure.addAttachment("Error at brand #" + (brandsChecked + 1), e.getMessage());
                    driver.navigate().back();
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("span.designer-name.font-h2-small-bold")));
                }
            }

            js.executeScript("window.scrollBy(0, 1000);");
            Thread.sleep(3000);

            List<WebElement> moreImages = driver.findElements(By.cssSelector("img[onclick^='showPartner']"));
            if (moreImages.size() == brandImages.size()) {
                System.out.println("✅ Reached last brand image (Z).");
                break;
            }
        }

        System.out.println("🎯 Total brands verified: " + brandsChecked);
        summary.append("\n🎯 **Total Brands Verified:** ").append(brandsChecked);
        Allure.addAttachment("Summary Report", summary.toString());

        // Perform all soft asserts at the end
        softAssert.assertAll();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
