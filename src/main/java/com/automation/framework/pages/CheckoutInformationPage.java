package com.automation.framework.pages;

import com.automation.framework.models.CheckoutDetails;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Checkout step one: buyer information.
 *
 * <p>Exposes two submission paths because the validation rules are themselves under
 * test: {@link #submit(CheckoutDetails)} for the positive journey, and
 * {@link #submitExpectingValidationError(CheckoutDetails)} for the negative cases, which
 * stay on this page.</p>
 */
public class CheckoutInformationPage extends BasePage {

    private static final By ERROR_CONTAINER = By.cssSelector("h3[data-test='error']");

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement postalCodeField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    /**
     * @return {@code true} when the information form has rendered
     */
    public boolean isLoaded() {
        return isDisplayed(firstNameField, "First name field")
                && isDisplayed(continueButton, "Continue button");
    }

    /**
     * Fills the form without submitting it.
     *
     * @param details buyer details
     * @return this page, for chaining
     */
    public CheckoutInformationPage fill(final CheckoutDetails details) {
        type(firstNameField, details.firstName(), "First name field");
        type(lastNameField, details.lastName(), "Last name field");
        type(postalCodeField, details.postalCode(), "Postal code field");
        return this;
    }

    /**
     * Fills and submits the form, expecting the application to advance.
     *
     * @param details buyer details
     * @return the order overview step
     */
    public CheckoutOverviewPage submit(final CheckoutDetails details) {
        fill(details);
        click(continueButton, "Continue button");
        return new CheckoutOverviewPage();
    }

    /**
     * Fills and submits the form, expecting a validation error to hold the user here.
     *
     * @param details buyer details, deliberately incomplete
     * @return this page, so the caller can assert on the message
     */
    public CheckoutInformationPage submitExpectingValidationError(final CheckoutDetails details) {
        fill(details);
        click(continueButton, "Continue button");
        return this;
    }

    /**
     * @return the validation message, or an empty string when none is shown
     */
    public String getErrorMessage() {
        return isDisplayed(ERROR_CONTAINER) ? getText(ERROR_CONTAINER, "Validation message") : "";
    }

    /**
     * Abandons checkout.
     *
     * @return the cart page
     */
    public CartPage cancel() {
        click(cancelButton, "Cancel button");
        return new CartPage();
    }
}
