package com.automation.framework.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Checkout step two: order summary, taxes and total.
 *
 * <p>Exposes the three money values separately so a test can assert that
 * {@code subtotal + tax == total} against what the application rendered, rather than
 * against a figure hard-coded in the test.</p>
 */
public class CheckoutOverviewPage extends BasePage {

    @FindBy(className = "summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(className = "summary_tax_label")
    private WebElement taxLabel;

    @FindBy(className = "summary_total_label")
    private WebElement totalLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    @FindBy(className = "summary_info")
    private WebElement summaryContainer;

    /**
     * @return {@code true} when the summary has rendered
     */
    public boolean isLoaded() {
        return isDisplayed(summaryContainer, "Order summary")
                && isDisplayed(finishButton, "Finish button");
    }

    /**
     * @return the item subtotal, excluding tax
     */
    public BigDecimal getSubtotal() {
        return parseMoney(getText(subtotalLabel, "Item subtotal"));
    }

    /**
     * @return the tax applied to the order
     */
    public BigDecimal getTax() {
        return parseMoney(getText(taxLabel, "Tax"));
    }

    /**
     * @return the order total as rendered
     */
    public BigDecimal getTotal() {
        return parseMoney(getText(totalLabel, "Order total"));
    }

    /**
     * @return {@code true} when the rendered total equals subtotal plus tax
     */
    public boolean isTotalArithmeticCorrect() {
        return getSubtotal().add(getTax()).compareTo(getTotal()) == 0;
    }

    /**
     * Confirms the order.
     *
     * @return the confirmation page
     */
    public CheckoutCompletePage finishOrder() {
        click(finishButton, "Finish button");
        return new CheckoutCompletePage();
    }

    /**
     * Abandons the order at the summary step.
     *
     * @return the products page the application returns to
     */
    public ProductsPage cancel() {
        click(cancelButton, "Cancel button");
        return new ProductsPage();
    }

    private static BigDecimal parseMoney(final String label) {
        final String numeric = label.replaceAll("[^0-9.]", "");
        return new BigDecimal(numeric.isEmpty() ? "0" : numeric).setScale(2, RoundingMode.HALF_UP);
    }
}
