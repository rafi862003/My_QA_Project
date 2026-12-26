package com.automation.tests.functional;

import com.automation.framework.annotations.FrameworkAnnotation;
import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.enums.AuthorType;
import com.automation.framework.enums.CategoryType;
import com.automation.framework.models.Credentials;
import com.automation.framework.pages.LoginPage;
import com.automation.framework.pages.ProductsPage;
import com.automation.tests.BaseTest;
import com.automation.tests.dataproviders.TestDataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * Authentication behaviour: who may sign in, who may not, and what the user is told.
 *
 * <p>Assertions use AssertJ for readable failure messages, and soft assertions where a
 * test legitimately verifies several independent facts about one screen &mdash; a hard
 * assertion there reports only the first defect and hides the rest.</p>
 */
public class LoginTest extends BaseTest {

    @FrameworkAnnotation(
            testCaseId = "TC-AUTH-001",
            requirement = "REQ-AUTH-01",
            description = "A registered user with valid credentials reaches the product catalogue",
            author = AuthorType.RAFI,
            category = {CategoryType.SMOKE, CategoryType.REGRESSION})
    @Test(groups = {"smoke", "regression", "authentication"},
            description = "Valid credentials grant access to the catalogue")
    public void shouldAuthenticateUserWithValidCredentials() {
        final ProductsPage productsPage = launchApplication()
                .loginAs(ConfigurationManager.config().standardUser(),
                        ConfigurationManager.config().password());

        assertSoftly(softly -> {
            softly.assertThat(productsPage.isLoaded())
                    .as("Product catalogue should render after a successful sign-in")
                    .isTrue();
            softly.assertThat(productsPage.getHeading())
                    .as("Catalogue heading")
                    .isEqualTo("Products");
            softly.assertThat(productsPage.getCurrentUrl())
                    .as("Browser should be redirected to the inventory route")
                    .contains("inventory.html");
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-AUTH-002",
            requirement = "REQ-AUTH-02",
            description = "A user locked out by an administrator is refused access with a clear message",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION, CategoryType.NEGATIVE, CategoryType.SECURITY})
    @Test(groups = {"regression", "negative", "authentication"},
            description = "A locked-out account cannot sign in")
    public void shouldRefuseAccessToLockedOutUser() {
        final LoginPage loginPage = launchApplication()
                .loginExpectingFailure(new Credentials(
                        ConfigurationManager.config().lockedOutUser(),
                        ConfigurationManager.config().password(),
                        false,
                        "Sorry, this user has been locked out.",
                        "locked-out-user"));

        assertSoftly(softly -> {
            softly.assertThat(loginPage.isErrorDisplayed())
                    .as("An explanatory error must be shown rather than a silent failure")
                    .isTrue();
            softly.assertThat(loginPage.getErrorMessage())
                    .as("Lock-out message")
                    .contains("locked out");
            softly.assertThat(loginPage.getCurrentUrl())
                    .as("The user must remain on the login screen")
                    .doesNotContain("inventory.html");
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-AUTH-003",
            requirement = "REQ-AUTH-03",
            description = "Credential rejection messages do not disclose which field was wrong",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION, CategoryType.NEGATIVE, CategoryType.DATA_DRIVEN})
    @Test(groups = {"regression", "negative", "authentication"},
            dataProvider = "invalidLoginScenarios",
            dataProviderClass = TestDataProvider.class,
            description = "Invalid credential combinations are rejected with the expected message")
    public void shouldRejectInvalidCredentials(final Credentials credentials) {
        final LoginPage loginPage = launchApplication().loginExpectingFailure(credentials);

        assertThat(loginPage.getErrorMessage())
                .as("Validation message for scenario [%s]", credentials.scenario())
                .contains(credentials.expectedMessage());
    }

    @FrameworkAnnotation(
            testCaseId = "TC-AUTH-004",
            requirement = "REQ-AUTH-04",
            description = "Signing out returns the user to the login screen and ends the session",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION, CategoryType.SECURITY})
    @Test(groups = {"regression", "authentication", "security"},
            description = "Logout returns the user to the login screen")
    public void shouldEndSessionOnLogout() {
        final ProductsPage productsPage = loginAsStandardUser();
        productsPage.header().logout();

        final LoginPage loginPage = new LoginPage();
        assertThat(loginPage.isLoaded())
                .as("Login form should be shown after signing out")
                .isTrue();
    }

    @FrameworkAnnotation(
            testCaseId = "TC-AUTH-005",
            requirement = "REQ-AUTH-05",
            description = "Submitting an empty form reports the missing user name first",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.REGRESSION, CategoryType.NEGATIVE})
    @Test(groups = {"regression", "negative", "authentication"},
            description = "An empty login form is rejected with a field-level message")
    public void shouldRejectEmptyCredentials() {
        final LoginPage loginPage = launchApplication()
                .loginExpectingFailure(new Credentials("", "", false, "Username is required", "empty-form"));

        assertThat(loginPage.getErrorMessage())
                .as("Message shown when both fields are blank")
                .isEqualTo("Epic sadface: Username is required");
    }
}
