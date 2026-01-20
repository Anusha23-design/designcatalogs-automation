package tests;
public  class DealerResult {
    public String brandName;
    public String status;
    public String message;
    public String dealerUrl;

    public DealerResult(String brandName, String status, String message, String dealerUrl) {
        this.brandName = brandName;
        this.status = status;
        this.message = message;
        this.dealerUrl = dealerUrl;
    }

    public String getBrandName() { return brandName; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public String getDealerUrl() { return dealerUrl; }
}
