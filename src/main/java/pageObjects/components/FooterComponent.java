package pageObjects.components;

import commons.BasePage;
import commons.PageGeneratorManager;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import pageObjects.AdvancedSearchPageObject_Techpanda;
import pageUIs.ComponentUI;

public class FooterComponent extends BasePage {
    private WebDriver driver;

    public FooterComponent(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Click 'Advanced Search' link in Footer")
    public AdvancedSearchPageObject_Techpanda clickAdvancedSearchLink() {
        waitForElementClickable(driver, ComponentUI.FOOTER_ADVANCED_SEARCH_LINK);
        clickToElement(driver, ComponentUI.FOOTER_ADVANCED_SEARCH_LINK);
        return PageGeneratorManager.getAdvancedSearchPageTechPanda(driver);
    }
}