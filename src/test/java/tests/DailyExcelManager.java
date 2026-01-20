package tests;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.LocalDate;


public class DailyExcelManager {
    static {
        System.out.println("🔥 LOADED DailyExcelManager FROM → " +
                DailyExcelManager.class.getProtectionDomain()
                        .getCodeSource()
                        .getLocation());
    }


    public static XSSFWorkbook workbook;
    public static XSSFSheet sheet;
    public static int rowIndex = 0;

    private static final String FILE_NAME = "Daily_Brandsite_Buynow_Data.xlsx";

    // ================= INIT WORKBOOK =================
    public static synchronized void initWorkbook() throws Exception {

        System.out.println("🔥 DailyExcelManager.initWorkbook() CALLED");

        // If already initialized → do nothing
        if (workbook != null && sheet != null) {
            return;
        }

        File file = new File(FILE_NAME);
        String todaySheet = LocalDate.now().toString();

        // ---------- CASE 1: FILE EXISTS ----------
        if (file.exists()) {

            // 🔴 Handle ZERO BYTE file
            if (file.length() == 0) {
                System.out.println("⚠ Found empty Excel file. Recreating...");
                workbook = new XSSFWorkbook();
            } else {
                try (FileInputStream fis = new FileInputStream(file)) {
                    workbook = new XSSFWorkbook(fis);
                } catch (Exception e) {
                    System.out.println("⚠ Corrupted Excel detected. Recreating...");
                    workbook = new XSSFWorkbook();
                }
            }

        }
        // ---------- CASE 2: FILE DOES NOT EXIST ----------
        else {
            workbook = new XSSFWorkbook();
        }

        // ---------- SHEET HANDLING ----------
        sheet = workbook.getSheet(todaySheet);

        if (sheet != null) {
            int last = sheet.getLastRowNum();
            for (int i = last; i >= 0; i--) {
                sheet.removeRow(sheet.getRow(i));
            }
            rowIndex = 0;
        } else {
            sheet = workbook.createSheet(todaySheet);
            rowIndex = 0;
        }
    }

        // ================= SAVE & CLOSE =================
        public static synchronized void saveAndClose () {
            System.out.println("📁 Writing Excel to → " + new File(FILE_NAME).getAbsolutePath());


            try {

                // Safety net
                if (workbook == null) {
                    System.out.println("⚠ Workbook was null. Creating empty workbook.");
                    workbook = new XSSFWorkbook();
                    sheet = workbook.createSheet(LocalDate.now().toString());
                }

                try (FileOutputStream fos = new FileOutputStream(FILE_NAME)) {
                    workbook.write(fos);
                }

                workbook.close();

                workbook = null;
                sheet = null;

                System.out.println("✅ Excel saved successfully: " + FILE_NAME);

            } catch (Exception e) {
                System.out.println("❌ Failed to save Excel → " + e.getMessage());
            }
        }
    }

