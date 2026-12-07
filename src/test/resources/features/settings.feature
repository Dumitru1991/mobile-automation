Feature: Settings navigation
  Fiecare sectiune din meniul principal Settings deschide ecranul corect.

  Background:
    Given the Settings app is open

  # Scenario Outline = acelasi scenariu, rulat o data pentru fiecare rand din Examples.
  # <section> si <option> sunt inlocuite cu valorile din tabel.
  Scenario Outline: Opening "<section>" shows "<option>"
    When I open the "<section>" section
    Then I should see the "<option>" option

    Examples:
      | section            | option               |
      | Network & internet | Airplane mode        |
      | Battery            | Battery Saver        |
      | Notifications      | Notification history |
      | Apps               | Default apps         |