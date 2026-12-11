Feature: App launch
  My Demo App starts correctly and shows the product catalog.

  Scenario: The app opens on the Products screen
    Given the app is launched
    Then the "Products" screen is displayed
    And the product catalog is shown
