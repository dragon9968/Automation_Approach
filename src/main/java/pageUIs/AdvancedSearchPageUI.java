package pageUIs;

public class AdvancedSearchPageUI {
    // Search Form
    public static final String SKU_TEXTBOX = "css=input#sku";
    public static final String PRICE_FROM_TEXTBOX = "css=input#price";
    public static final String PRICE_TO_TEXTBOX = "css=input#price_to";
    public static final String SEARCH_BUTTON = "xpath=//div[@class='buttons-set']//button[@title='Search']";

    // Search Results Page
    public static final String MODIFY_SEARCH_LINK = "xpath=//a[text()='Modify your search']";
    public static final String RESULT_PRODUCT_NAMES = "css=ul.products-grid h2.product-name a";
    public static final String RESULT_PRODUCT_PRICES = "css=ul.products-grid p.special-price span.price, ul.products-grid span.regular-price span.price";
}