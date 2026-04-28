Feature: User Login functionality
  As a user of SauceDemo
  I want to log into the application
  So that I can purchase products

  @smoke
  Scenario: Successful login with valid credentials
    Given the user is on the SauceDemo login page
    When the user enters valid username "standard_user" and password "secret_sauce"
    Then the user should be redirected to the inventory page

  Scenario Outline: Login with different credentials
    Given the user is on the SauceDemo login page
    When the user enters username <username> and password <password>
    Then the user should see error message <errorMessage>

    Examples:
      | username         | password         | errorMessage                       |
      | locked_out_user  | secret_sauce     | Epic sadface: Sorry, this user has been locked out. |
      | problem_user     | secret_sauce     | Epic sadface: Sorry, this user has been locked out. |
      | standard_user    | wrong_password   | Epic sadface: Username and password do not match.   |
