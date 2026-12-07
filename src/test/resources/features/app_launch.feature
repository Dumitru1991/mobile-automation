Feature: App launch
  My Demo App porneste corect si afiseaza catalogul de produse.

  Scenario: The app opens on the Products screen
    Given the app is launched
    Then the "Products" screen is displayed
    And the product catalog is shown
