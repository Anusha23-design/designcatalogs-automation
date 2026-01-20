package tests;

import org.testng.annotations.Test;

public class DailyCMSRunner {

    @Test(priority = 1)
    public void runBrandsiteFilter() throws Exception {
        System.out.println("🚀 RUNNING Brandsite Filter");
        DailyCMS_PageFilterTest brandsite = new DailyCMS_PageFilterTest();
        brandsite.openAndClickFilters();
    }

    @Test(priority = 2)
    public void runBuyNowFilter() throws Exception {
        System.out.println("🚀 RUNNING BuyNow Filter");
        DailyCMS_BuyNowFilterTest buynow = new DailyCMS_BuyNowFilterTest();
        buynow.openAndClickFilters();
    }

    @Test(priority = 3)
    public void finalizeExcel() {
        System.out.println("🔥 FINALIZE EXCEL TEST STARTED");
        DailyExcelManager.saveAndClose();
        System.out.println("🔥 FINALIZE EXCEL TEST FINISHED");
    }
}
