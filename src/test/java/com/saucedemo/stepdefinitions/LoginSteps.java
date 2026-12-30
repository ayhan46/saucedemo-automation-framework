package com.saucedemo.stepdefinitions;

import com.saucedemo.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for SauceDemo login scenarios.
 */
public class LoginSteps {

    private static final Logger log = LoggerFactory.getLogger(LoginSteps.class);
    private LoginPage loginPage;

    private LoginPage getLoginPage() {
        if (loginPage == null) {
            loginPage = new LoginPage();
        }
        return loginPage;
    }

    @Given("the user is on the SauceDemo login page")
    public void theUserIsOnTheSauceDemoLoginPage() {
        log.info("Opening SauceDemo login page");
        getLoginPage().open();
        assertThat(getLoginPage().isLoaded())
                .as("Login page should be loaded and form elements visible")
                .isTrue();
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWithUsernameAndPassword(String username, String password) {
        getLoginPage().loginAs(username, password);
    }

    @Then("the user should be redirected to a URL containing {string}")
    public void theUserShouldBeRedirectedToAUrlContaining(String expectedUrlPart) {
        getLoginPage().waitForUrlToContain(expectedUrlPart);
        String actualUrl = getLoginPage().getCurrentUrl();
        log.info("Verifying current URL '{}' contains '{}'", actualUrl, expectedUrlPart);
        assertThat(actualUrl)
                .as("Current URL should contain expected path after login")
                .contains(expectedUrlPart);
    }

    @Then("the login error message {string} should be displayed")
    public void theLoginErrorMessageShouldBeDisplayed(String expectedErrorMessage) {
        assertThat(getLoginPage().isErrorDisplayed())
                .as("Login error container should be visible")
                .isTrue();

        String actualErrorMessage = getLoginPage().getErrorMessage();
        log.info("Verifying login error message: '{}'", actualErrorMessage);
        assertThat(actualErrorMessage)
                .as("Displayed login error message should match expected text")
                .isEqualTo(expectedErrorMessage);
    }
}
