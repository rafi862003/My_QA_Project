package com.automation.framework.pages;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.models.Credentials;
import com.automation.framework.reports.ExtentLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * The storefront login screen &mdash; the entry point for every authenticated journey.
 *
 * <p>Business methods return the page object the application actually lands on, so a
 * misrouted navigation fails at compile time rather than at an assertion three steps later.</p>
 */
public class LoginPage extends BasePage {

    private static final By ERROR_CONTAINER = By.cssSelector("h3[data-test='error']");

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = ".login_logo")
    private WebElement applicationLogo;

    /**
     * Opens the application root.
     *
     * @return this page, for chaining
     */
    public LoginPage open() {
        navigateTo("");
        return this;
    }

    /**
     * Submits credentials expected to be accepted.
     *
     * @param username user name
     * @param password password
     * @return the products page the application redirects to
     */
    public ProductsPage loginAs(final String username, final String password) {
        submitCredentials(username, password);
        return new ProductsPage();
    }

    /**
     * Signs in with the configured standard user. Used by journeys whose subject is
     * not authentication itself.
     *
     * @return the products page
     */
    public ProductsPage loginAsStandardUser() {
        return loginAs(
                ConfigurationManager.config().standardUser(),
                ConfigurationManager.config().password());
    }

    /**
     * Submits credentials expected to be rejected, leaving the browser on this page.
     *
     * @param credentials credentials to submit
     * @return this page, so the caller can assert on the error message
     */
    public LoginPage loginExpectingFailure(final Credentials credentials) {
        submitCredentials(credentials.username(), credentials.password());
        return this;
    }

    /**
     * @return the validation message shown above the form, or an empty string when none
     */
    public String getErrorMessage() {
        return isDisplayed(ERROR_CONTAINER) ? getText(ERROR_CONTAINER, "Login error message") : "";
    }

    /**
     * @return {@code true} when the error banner is rendered
     */
    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_CONTAINER);
    }

    /**
     * @return {@code true} when the login form is ready for input
     */
    public boolean isLoaded() {
        return isDisplayed(applicationLogo, "Application logo")
                && isDisplayed(loginButton, "Login button");
    }

    private void submitCredentials(final String username, final String password) {
        ExtentLogger.info("Signing in as <b>" + username + "</b>");
        type(usernameField, username, "Username field");
        typeSecret(passwordField, password, "Password field");
        click(loginButton, "Login button");
    }
}
