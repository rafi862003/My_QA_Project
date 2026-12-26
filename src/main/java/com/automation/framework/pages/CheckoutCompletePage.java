package com.automation.framework.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Checkout step three: order confirmation.
 */
public class CheckoutCompletePage extends BasePage {

    @FindBy(className = "complete-header")
    private WebElement confirmationHeader;

    @FindBy(className = "complete-text")
    private WebElement confirmationText;

    @FindBy(id = "back-to-products")
    private WebElement backHomeButton;

    /**
     * @return {@code true} when the confirmation has rendered
     */
    public boolean isLoaded() {
        return isDisplayed(confirmationHeader, "Order confirmation header");
    }

    /**
     * @return the confirmation headline, e.g. {@code "Thank you for your order!"}
     */
    public String getConfirmationMessage() {
        return getText(confirmationHeader, "Order confirmation header");
    }

    /**
     * @return the dispatch note shown below the headline
     */
    public String getDispatchMessage() {
        return getText(confirmationText, "Dispatch message");
    }

    /**
     * Returns to the catalogue after ordering.
     *
     * @return the products page
     */
    public ProductsPage backToProducts() {
        click(backHomeButton, "Back home button");
        return new ProductsPage();
    }
}
