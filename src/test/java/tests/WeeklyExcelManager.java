package tests;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.LocalDate;

public class WeeklyExcelManager {

    public static XSSFWorkbook workbook;
    public static XSSFSheet sheet;
    public static int rowIndex = 0;

    private static final String FILE_NAME = "Weekly_Brandsite_Buynow_Data.xlsx";

    // Initialize or load workbook
    public static void initWorkbook() throws Exception {

        // 🔒 DO NOT reinitialize if already loaded
        if (workbook != null && sheet != null) {
            return;
        }

        String fileName = "Weekly_Brandsite_Buynow_Data.xlsx";
        File file = new File(fileName);

        if (file.exists()) {
            workbook = new XSSFWorkbook(new FileInputStream(file));
            sheet = workbook.getSheet(LocalDate.now().toString());

            if (sheet == null) {
                sheet = workbook.createSheet(LocalDate.now().toString());
                rowIndex = 0;
            } else {
                rowIndex = sheet.getLastRowNum() + 1;
            }
        } else {
            workbook = new XSSFWorkbook();
            sheet = workbook.createSheet(LocalDate.now().toString());
            rowIndex = 0;
        }
    }


    // Save and close workbook (CALL ONLY ONCE AT END)
    public static void saveAndClose() {
        try {
            FileOutputStream out =
                    new FileOutputStream("Weekly_Brandsite_Buynow_Data.xlsx");
            workbook.write(out);
            out.close();
            workbook.close();

            workbook = null;
            sheet = null;

            System.out.println("✅ Excel saved successfully: Weekly_Brandsite_Buynow_Data.xlsx");
        } catch (Exception e) {
            System.out.println("❌ Failed to save Excel → " + e.getMessage());
        }

}
}
