Feature: SauceDemo Authentication

  Background:
    Given the user is on the SauceDemo login page

  @smoke
  Scenario: Successful login with valid standard user credentials
    When the user logs in with username "standard_user" and password "secret_sauce"
    Then the user should be redirected to a URL containing "/inventory.html"

  @regression
  Scenario Outline: Unsuccessful login displays the appropriate error message
    When the user logs in with username <username> and password <password>
    Then the login error message <expectedError> should be displayed

    Examples:
      | username          | password         | expectedError                                                               |
      | "locked_out_user" | "secret_sauce"   | "Epic sadface: Sorry, this user has been locked out."                       |
      | "standard_user"   | "wrong_password" | "Epic sadface: Username and password do not match any user in this service" |
      | ""                | "secret_sauce"   | "Epic sadface: Username is required"                                        |
      | "standard_user"   | ""               | "Epic sadface: Password is required"                                        |
