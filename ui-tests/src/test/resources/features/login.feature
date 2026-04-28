Feature: User Login functionality
  As a user of SauceDemo
  I want to log into the application
  So that I can purchase products

  @smoke
  Scenario: Successful login with valid credentials
    Given the user is on the SauceDemo login page
    When the user enters valid username "standard_user" and password "secret_sauce"
    Then the user should be redirected to the inventory page
