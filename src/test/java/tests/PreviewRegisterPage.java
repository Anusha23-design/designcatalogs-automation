package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PreviewRegisterPage {

    WebDriver driver;

    public PreviewRegisterPage(WebDriver driver) {
        this.driver = driver;
    }

    public void openPreviewHomePage() {
        driver.get("https://NilsBacker:Designstandard@preview.designcatalogs.com/login");
    }

    public void enterEmail(String email) {
        driver.findElement(By.name("email")).sendKeys(email);
    }

    public void enterPassword(String password) {
        driver.findElement(By.name("password")).sendKeys(password);
    }

    public void clickLoginButton() {
        driver.findElement(By.xpath("//button[normalize-space()='Log in']")).click();
    }
}
