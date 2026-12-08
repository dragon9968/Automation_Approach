package stepDefinitions;

import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import commons.DriverManager;
import commons.PageGeneratorManager;
import hooks.CucumberHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import org.testng.Assert;
import pageObjects.AdvancedSearchPageObject_Techpanda;
import pageObjects.components.FooterComponent;

import java.util.Map;

public class AdvancedSearchSteps {
    private FooterComponent footerComponent;
    private AdvancedSearchPageObject_Techpanda advancedSearchPage;

    // Hàm bọc an toàn: Chỉ ghi lên Extent Report khi có plugin Extent đang chạy (TestRunner / testng.xml / mvn test)
    // Nếu bấm Play trực tiếp ở file .feature thì tự động bỏ qua, không gây NullPointerException
    private void logToExtent(String message) {
        if (ExtentCucumberAdapter.getCurrentStep() != null) {
            ExtentCucumberAdapter.addTestStepLog(message);
        }
    }

    @When("the user clicks on {string} link in the Footer")
    public void theUserClicksOnLinkInTheFooter(String linkName) {
        this.footerComponent = PageGeneratorManager.getFooterComponent(DriverManager.getDriver());
        if ("Advanced Search".equalsIgnoreCase(linkName)) {
            this.advancedSearchPage = footerComponent.clickAdvancedSearchLink();
        }
        logToExtent("<b>Browser:</b> " + CucumberHooks.CURRENT_BROWSER.get()
                + "<br><b>Footer Action:</b> Clicked on '" + linkName + "'");
    }

    @When("the user searches products with price range from {string} to {string}")
    public void theUserSearchesProductsWithPriceRangeFromTo(String priceFrom, String priceTo) {
        advancedSearchPage.searchByPriceRange(priceFrom, priceTo);
        logToExtent("<b>Search Criteria:</b> Price from <b>$" + priceFrom + "</b> to <b>$" + priceTo + "</b>");
    }

    @Then("the search results should display products within price range {double} to {double}")
    public void theSearchResultsShouldDisplayProductsWithinPriceRangeTo(double minPrice, double maxPrice) {
        Map<String, String> products = advancedSearchPage.getSearchResultProductsWithPrice();

        StringBuilder htmlLog = new StringBuilder();
        htmlLog.append("<b>Browser:</b> ").append(CucumberHooks.CURRENT_BROWSER.get())
                .append(" | <b>Total Products Found:</b> ").append(products.size())
                .append("<br><table border='1' cellpadding='5' style='border-collapse:collapse; margin-top:5px;'>")
                .append("<tr><th>Product Name</th><th>Fetched Price</th></tr>");

        for (Map.Entry<String, String> entry : products.entrySet()) {
            htmlLog.append("<tr><td>").append(entry.getKey()).append("</td><td>")
                    .append(entry.getValue()).append("</td></tr>");
        }
        htmlLog.append("</table>");

        logToExtent(htmlLog.toString());
        Allure.addAttachment("Search Results (" + minPrice + " - " + maxPrice + ")", products.toString());
        System.out.println("--> [INFO] Search Results (" + minPrice + " - " + maxPrice + "): " + products);

        Assert.assertFalse(products.isEmpty(),
                "🚨 ERROR: No products found for price range " + minPrice + " - " + maxPrice);

        for (Map.Entry<String, String> entry : products.entrySet()) {
            String productName = entry.getKey();
            double actualPrice = Double.parseDouble(entry.getValue().replace("$", "").replace(",", "").trim());

            Assert.assertTrue(actualPrice >= minPrice && actualPrice <= maxPrice,
                    "🚨 ERROR: Product '" + productName + "' has price $" + actualPrice
                            + " which is outside range [" + minPrice + " - " + maxPrice + "]!");
        }
    }

    @When("the user clicks on {string} link")
    public void theUserClicksOnLink(String linkText) {
        advancedSearchPage.clickModifyYourSearch();
        logToExtent("<b>Action:</b> Clicked '" + linkText + "' to enter new price range");
    }

    @When("the user searches products with SKU {string}")
    public void theUserSearchesProductsWithSku(String sku) {
        advancedSearchPage.searchBySku(sku);
        logToExtent("<b>Search Criteria:</b> SKU = <b>" + sku + "</b>");
    }

    @Then("the search results should display the expected products:")
    public void theSearchResultsShouldDisplayTheExpectedProducts(io.cucumber.datatable.DataTable dataTable) {
        Map<String, String> actualProducts = advancedSearchPage.getSearchResultProductsWithPrice();
        var expectedList = dataTable.asMaps();

        // Ghi bảng kết quả thực tế lên Extent Report
        StringBuilder htmlLog = new StringBuilder();
        htmlLog.append("<b>Environment:</b> ").append(CucumberHooks.CURRENT_ENV.get())
                .append(" | <b>Browser:</b> ").append(CucumberHooks.CURRENT_BROWSER.get())
                .append(" | <b>Total Products Found:</b> ").append(actualProducts.size())
                .append("<br><table border='1' cellpadding='5' style='border-collapse:collapse; margin-top:5px;'>")
                .append("<tr><th>Product Name</th><th>Actual Price</th><th>Expected Price</th></tr>");

        for (Map<String, String> row : expectedList) {
            String expName = row.get("productName");
            String expPrice = row.get("price");
            String actPrice = actualProducts.getOrDefault(expName, "NOT FOUND");
            htmlLog.append("<tr><td>").append(expName).append("</td><td>")
                    .append(actPrice).append("</td><td>").append(expPrice).append("</td></tr>");
        }
        htmlLog.append("</table>");

        logToExtent(htmlLog.toString());
        Allure.addAttachment("SKU Search Results", actualProducts.toString());
        System.out.println("--> [INFO] SKU Search Results: " + actualProducts);

        // 1. Verify số lượng sản phẩm khớp với bảng mong đợi (3 sản phẩm)
        Assert.assertEquals(actualProducts.size(), expectedList.size(),
                "🚨 ERROR: Number of found products does not match!");

        // 2. Verify từng tên sản phẩm và giá tương ứng
        for (Map<String, String> row : expectedList) {
            String expectedName = row.get("productName");
            String expectedPrice = row.get("price");

            Assert.assertTrue(actualProducts.containsKey(expectedName),
                    "🚨 ERROR: Expected product '" + expectedName + "' was not found in search results!");
            Assert.assertEquals(actualProducts.get(expectedName), expectedPrice,
                    "🚨 ERROR: Price mismatch for product '" + expectedName + "'!");
        }
    }
}