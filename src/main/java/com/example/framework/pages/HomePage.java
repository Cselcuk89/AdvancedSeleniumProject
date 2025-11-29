package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By searchInput = By.name("search");
    private final By searchButton = By.cssSelector(".btn.btn-default.btn-lg");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void search(String query) {
        driver.findElement(searchInput).sendKeys(query);
        driver.findElement(searchButton).click();
    }
}
