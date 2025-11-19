package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.util.*;

public class ExcelReader {

    public static Object[][] getBrandData(String filePath) {
        Object[][] data = null;

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();

            data = new Object[rowCount - 1][2];
            for (int i = 1; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                data[i - 1][0] = row.getCell(0).getStringCellValue();
                data[i - 1][1] = (int) row.getCell(1).getNumericCellValue();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }
    public static int getExpectedCount(String filePath, String brandName) {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Cell nameCell = row.getCell(0);
                    if (nameCell != null && nameCell.getStringCellValue().trim().equalsIgnoreCase(brandName)) {
                        Cell countCell = row.getCell(1);
                        return (int) countCell.getNumericCellValue();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1; // Return -1 if not found
    }

}
