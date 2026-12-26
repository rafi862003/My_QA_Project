package com.automation.framework.pages;

import com.automation.framework.pages.components.NavigationHeader;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * The shopping cart, listing selected items before checkout.
 */
public class CartPage extends BasePage {

    private static final By CART_ITEM = By.className("cart_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By ITEM_QUANTITY = By.className("cart_quantity");

    @FindBy(css = "[data-test='title']")
    private WebElement pageHeading;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    private final NavigationHeader header = new NavigationHeader();

    /**
     * @return the persistent header component
     */
    public NavigationHeader header() {
        return header;
    }

    /**
     * @return the page heading, e.g. {@code "Your Cart"}
     */
    public String getHeading() {
        return getText(pageHeading, "Page heading");
    }

    /**
     * @return {@code true} when the cart view has rendered
     */
    public boolean isLoaded() {
        return isDisplayed(continueShoppingButton, "Continue shopping button");
    }

    /**
     * @return the number of line items in the cart
     */
    public int getItemCount() {
        return findAll(CART_ITEM).size();
    }

    /**
     * @return {@code true} when the cart holds no line items
     */
    public boolean isEmpty() {
        return getItemCount() == 0;
    }

    /**
     * @return the names of the items in the cart, in render order
     */
    public List<String> getItemNames() {
        return getTexts(findAll(ITEM_NAME));
    }

    /**
     * @param productName exact product name as displayed
     * @return {@code true} when the product is present as a line item
     */
    public boolean contains(final String productName) {
        return getItemNames().stream().anyMatch(productName::equalsIgnoreCase);
    }

    /**
     * @param productName exact product name as displayed
     * @return the quantity shown against that line item
     */
    public int getQuantity(final String productName) {
        return Integer.parseInt(findItem(productName).findElement(ITEM_QUANTITY).getText().trim());
    }

    /**
     * Sums the line items as rendered. Checkout totals are asserted against this value,
     * which catches a pricing defect that a hard-coded expected total would hide.
     *
     * @return the sum of {@code unit price x quantity} across all line items
     */
    public BigDecimal getCalculatedSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (final WebElement item : findAll(CART_ITEM)) {
            final BigDecimal price = new BigDecimal(
                    item.findElement(ITEM_PRICE).getText().replaceAll("[^0-9.]", ""));
            final int quantity = Integer.parseInt(item.findElement(ITEM_QUANTITY).getText().trim());
            subtotal = subtotal.add(price.multiply(BigDecimal.valueOf(quantity)));
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Removes a line item.
     *
     * @param productName exact product name as displayed
     * @return this page, for chaining
     */
    public CartPage removeItem(final String productName) {
        click(findItem(productName).findElement(By.cssSelector("button[data-test^='remove']")),
                "Remove - " + productName);
        return this;
    }

    /**
     * Starts checkout.
     *
     * @return the buyer-information step
     */
    public CheckoutInformationPage proceedToCheckout() {
        click(checkoutButton, "Checkout button");
        return new CheckoutInformationPage();
    }

    /**
     * Returns to the catalogue without checking out.
     *
     * @return the products page
     */
    public ProductsPage continueShopping() {
        click(continueShoppingButton, "Continue shopping button");
        return new ProductsPage();
    }

    private WebElement findItem(final String productName) {
        return findAll(CART_ITEM).stream()
                .filter(item -> productName.equalsIgnoreCase(item.findElement(ITEM_NAME).getText().trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "'" + productName + "' is not in the cart. Cart holds: " + getItemNames()));
    }
}
