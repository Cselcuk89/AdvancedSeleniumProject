package com.example.framework.pages;

import com.example.framework.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchResultsPage extends BasePage {

    private final By searchResults = By.cssSelector(".product-layout");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public int getResultsCount() {
        List<WebElement> results = driver.findElements(searchResults);
        return results.size();
    }
}
