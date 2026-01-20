package tests;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class TeamsNotifier {

    // ✅ YOUR WORKING WEBHOOK URL
    private static final String WEBHOOK_URL =
                    "https://designstandard.webhook.office.com/webhookb2/933c11dc-0719-4e7d-a6eb-4b46b354e8ce@b3e7dd92-ae74-4eca-b765-8c842cc6f9c2/IncomingWebhook/957a11db6ba64fd3b63dbc51a2ee733d/21113eb5-e20f-4a04-9c60-a28a80f82327/V2Zy5ELg34tTS7Eha-beFi8PArN-kgMWUWtLEwB0BMoIA1";
    public static void sendSummary(
            int brandsitePass,
            int brandsitePartial,
            int brandsiteFail,
            int buyNowPass,
            int buyNowFail,
            int buyNowSkipped,
            String reportName,
            String sharePointLink
    ) {
        try {
            String todayDate = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy"));

            String message =
                    "**🧪 Daily Brandsite View and BuyNow Button Automation Report — " + todayDate + "**\n\n" +
                            "**View on Brandsite Button**\n\n" +
                            "✅ Pass: " + brandsitePass + "\n\n" +
                            "🟠 Partial: " + brandsitePartial + "\n\n" +
                            "❌ Fail: " + brandsiteFail + "\n\n" +
                            "**Buy Now Button**\n\n" +
                            "✅ Pass: " + buyNowPass + "\n\n" +
                            "❌ Fail: " + buyNowFail + "\n\n" +
//                            "⏭ Skipped: " + buyNowSkipped + "\n\n" +
                            "📄 Report: " + reportName + "\n\n" +
                            "🔗View Report " + sharePointLink;


            // ⚠️ Teams requires this exact structure
            String payload = "{ \"text\": \"" + message.replace("\"", "\\\"") + "\" }";

            URL url = new URL(WEBHOOK_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = conn.getResponseCode();
            System.out.println("Teams webhook response: " + responseCode);

        } catch (Exception e) {
            System.out.println("❌ Failed to send Teams message");
            e.printStackTrace();
        }

    }

    public static void sendDealersSummary(
            String frequency,
            int total,
            int success,
            int failed,
            String reportName,
            String reportLink
    ) {
        try {
            String todayDate = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy"));

            String message =
                    "**🧪 " + frequency + " Official Dealers Report — " + todayDate + "**\n\n"  +
                            "Total Brands: " + total + "\n\n" +
                            "✅ Working Links: " + success + "\n\n" +
                            "❌ Broken Links: " + failed + "\n\n" +
                            "📄 Report: " + reportName + "\n\n" +
                            "🔗 View Report: " + reportLink;

            String payload = "{ \"text\": \"" + message.replace("\"", "\\\"") + "\" }";

            URL url = new URL(WEBHOOK_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            System.out.println("Teams webhook response: " + conn.getResponseCode());

        } catch (Exception e) {
            System.out.println("❌ Failed to send Dealers Teams message");
            e.printStackTrace();
        }
    }
}
