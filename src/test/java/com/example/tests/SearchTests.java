package com.example.tests;

import com.example.framework.pages.HomePage;
import com.example.framework.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchTests extends BaseTest {

    @Test(description = "Search for a product")
    public void searchForProduct() {
        HomePage homePage = new HomePage(driver);
        homePage.search("MacBook");

        SearchResultsPage searchResultsPage = new SearchResultsPage(driver);
        Assert.assertTrue(searchResultsPage.getResultsCount() > 0, "Expected search results to be displayed");
    }
}
