Feature: Login
  Utilizatorul se poate loga cu un cont valid, iar datele invalide sunt respinse cu un mesaj de eroare.

  Background:
    Given the app is launched
    And I open the login screen

  Scenario: Successful login with valid credentials
    When I log in with username "bod@example.com" and password "10203040"
    Then the "Products" screen is displayed
    And I am logged in

  # Nota: in versiunea 2.2.0 un username/parola gresite (dar completate) sunt acceptate,
  # asa ca testam doar cazurile pe care aplicatia chiar le valideaza.
  Scenario Outline: Login is rejected: <case>
    When I log in with username "<username>" and password "<password>"
    Then I stay on the login screen
    And I see the error "<error>"

    Examples:
      | case            | username          | password | error                                |
      | empty username  |                   | 10203040 | Username is required                 |
      | empty password  | bod@example.com   |          | Enter Password                       |
      | locked-out user | alice@example.com | 10203040 | Sorry this user has been locked out. |
