@advanced_search
Feature: Catalog Advanced Search Feature

  Background:
    Given the user is on the TechPanda homepage

  @search_TC_11
  Scenario: TC_11_Verify_Search_Functionality_By_Price_Range
    When the user clicks on "Advanced Search" link in the Footer
    And the user searches products with price range from "0" to "150"
    Then the search results should display products within price range 0 to 150
    When the user clicks on "Modify your search" link
    And the user searches products with price range from "151" to "1000"
    Then the search results should display products within price range 151 to 1000

  @search_TC_12
  Scenario: TC_12_Verify_Search_Functionality_By_SKU
    When the user clicks on "Advanced Search" link in the Footer
    And the user searches products with SKU "mob"
    Then the search results should display the expected products:
      | productName    | price   |
      | SONY XPERIA    | $100.00 |
      | IPHONE         | $500.00 |
      | SAMSUNG GALAXY | $130.00 |