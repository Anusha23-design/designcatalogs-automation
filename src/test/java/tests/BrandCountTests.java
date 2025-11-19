package tests;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.apache.poi.ss.usermodel.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.FileInputStream;
import java.time.Duration;
import java.util.*;

public class BrandCountTests {

    WebDriver driver;
    Map<String, Integer> expectedCounts = new HashMap<>();
    WebDriverWait wait;

    @BeforeClass
    public void setup() throws Exception {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // 🧾 Load Excel expected counts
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

        // 🌐 Open website and login
        driver.get("https://design:Jimithepoodle2006@designcatalogs.com/brands");
        Thread.sleep(5000);
    }

    @Test(description = "Verify all brand counts by clicking on brand images")
    @Description("Clicks brand images row by row, compares catalog count with Excel expected values.")
    public void verifyAllBrandCounts() throws Exception {

        int totalBrandsToCheck = 12; // 4 rows × 3 brands
        int brandsChecked = 0;
        Actions actions = new Actions(driver);

        while (brandsChecked < totalBrandsToCheck) {

            // Re-fetch brand elements each time after navigation
            List<WebElement> brandNames = driver.findElements(By.cssSelector("span.designer-name.font-h2-small-bold"));
            List<WebElement> brandImages = driver.findElements(By.cssSelector("img[onclick^='showPartner']"));

            int currentBatchEnd = Math.min(brandsChecked + 3, totalBrandsToCheck);

            for (int i = brandsChecked; i < currentBatchEnd && i < brandImages.size(); i++) {
                String brandName = brandNames.get(i).getText().trim();
                WebElement imageElement = brandImages.get(i);

                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", imageElement);
                Thread.sleep(1000);

                // Click the image
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(imageElement));
                    imageElement.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", imageElement);
                }

                // Wait for catalog count to appear
                WebElement countElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("span.ais-Stats-text.designers-title.filter-stats-text")));

                // Clean the text safely
                String countText = countElement.getText().trim()
                        .replace(" Catalogs", "")
                        .replace(" Catalog", "")
                        .trim();

                int actualCount = Integer.parseInt(countText);
                int expectedCount = expectedCounts.getOrDefault(brandName, -1);

                // 🧾 Log result
                System.out.println("🔍 Checking brand: " + brandName);
                System.out.println("📊 Expected: " + expectedCount + " | 🌐 Actual: " + actualCount);

                Allure.addAttachment("Brand Result", brandName + " → Expected: " + expectedCount + " | Actual: " + actualCount);

                if (expectedCount == actualCount) {
                    System.out.println("✅ Count matches for " + brandName);
                } else {
                    System.out.println("❌ Count mismatch for " + brandName);
                }

                Assert.assertEquals(actualCount, expectedCount, "Count mismatch for brand: " + brandName);

                // Navigate back and wait for brands page to reload
                driver.navigate().back();
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("span.designer-name.font-h2-small-bold")));
                Thread.sleep(3000);
            }

            brandsChecked += 3;

            // Scroll down to load next row
            ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 600);");
            Thread.sleep(3000);
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
