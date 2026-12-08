package pageObjects;

import commons.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pageUIs.AdvancedSearchPageUI;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdvancedSearchPageObject_Techpanda extends BasePage {
    private WebDriver driver;

    public AdvancedSearchPageObject_Techpanda(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Enter SKU '{0}' and click Search")
    public void searchBySku(String sku) {
        waitForElementVisible(driver, AdvancedSearchPageUI.SKU_TEXTBOX);
        sendkeyToElement(driver, AdvancedSearchPageUI.SKU_TEXTBOX, sku);

        waitForElementClickable(driver, AdvancedSearchPageUI.SEARCH_BUTTON);
        clickToElement(driver, AdvancedSearchPageUI.SEARCH_BUTTON);
    }

    @Step("Enter Price range from '{0}' to '{1}' and click Search")
    public void searchByPriceRange(String priceFrom, String priceTo) {
        waitForElementVisible(driver, AdvancedSearchPageUI.PRICE_FROM_TEXTBOX);
        sendkeyToElement(driver, AdvancedSearchPageUI.PRICE_FROM_TEXTBOX, priceFrom);

        waitForElementVisible(driver, AdvancedSearchPageUI.PRICE_TO_TEXTBOX);
        sendkeyToElement(driver, AdvancedSearchPageUI.PRICE_TO_TEXTBOX, priceTo);

        waitForElementClickable(driver, AdvancedSearchPageUI.SEARCH_BUTTON);
        clickToElement(driver, AdvancedSearchPageUI.SEARCH_BUTTON);
    }

    @Step("Click 'Modify your search' link on Results page")
    public void clickModifyYourSearch() {
        waitForElementClickable(driver, AdvancedSearchPageUI.MODIFY_SEARCH_LINK);
        clickToElement(driver, AdvancedSearchPageUI.MODIFY_SEARCH_LINK);
    }

    @Step("Get list of all product names from Search Results")
    public List<String> getResultProductNames() {
        waitForAllElementVisible(driver, AdvancedSearchPageUI.RESULT_PRODUCT_NAMES);
        List<WebElement> elements = getListWebElement(driver, AdvancedSearchPageUI.RESULT_PRODUCT_NAMES);
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            names.add(el.getText().trim());
        }
        return names;
    }

    @Step("Get list of all product prices from Search Results")
    public List<String> getResultProductPrices() {
        waitForAllElementVisible(driver, AdvancedSearchPageUI.RESULT_PRODUCT_PRICES);
        List<WebElement> elements = getListWebElement(driver, AdvancedSearchPageUI.RESULT_PRODUCT_PRICES);
        List<String> prices = new ArrayList<>();
        for (WebElement el : elements) {
            prices.add(el.getText().trim());
        }
        return prices;
    }

    @Step("Fetch all product names and prices from Search Results")
    public Map<String, String> getSearchResultProductsWithPrice() {
        List<String> names = getResultProductNames();
        List<String> prices = getResultProductPrices();

        Map<String, String> resultMap = new LinkedHashMap<>();
        for (int i = 0; i < names.size(); i++) {
            resultMap.put(names.get(i), prices.get(i));
        }
        return resultMap;
    }
}