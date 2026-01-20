package tests;

import org.testng.annotations.Test;

public class WeeklyCMSRunner {

    @Test(priority = 1)
    public void runBrandsiteFilter() throws Exception {
        WeeklyCMS_PageFilterTest brandsite = new WeeklyCMS_PageFilterTest();
        brandsite.openAndClickFilters();
    }

    @Test(priority = 2)
    public void runBuyNowFilter() throws Exception {
        WeeklyCMS_BuyNowFilterTest buynow = new WeeklyCMS_BuyNowFilterTest();
        buynow.openAndClickFilters();
    }

    @Test(priority = 3)
    public void finalizeExcel() {
        WeeklyExcelManager.saveAndClose();
    }
}
