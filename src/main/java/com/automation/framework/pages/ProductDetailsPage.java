package com.automation.framework.pages;

import com.automation.framework.models.Product;
import com.automation.framework.pages.components.NavigationHeader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * A single product's detail screen, reached by clicking a catalogue item.
 */
public class ProductDetailsPage extends BasePage {

    @FindBy(className = "inventory_details_name")
    private WebElement productName;

    @FindBy(className = "inventory_details_desc")
    private WebElement productDescription;

    @FindBy(className = "inventory_details_price")
    private WebElement productPrice;

    @FindBy(css = "button[data-test^='add-to-cart']")
    private WebElement addToCartButton;

    @FindBy(css = "button[data-test^='remove']")
    private WebElement removeButton;

    @FindBy(id = "back-to-products")
    private WebElement backToProductsButton;

    private final NavigationHeader header = new NavigationHeader();

    /**
     * @return the persistent header component
     */
    public NavigationHeader header() {
        return header;
    }

    /**
     * @return {@code true} when the detail view has rendered
     */
    public boolean isLoaded() {
        return isDisplayed(productName, "Product name")
                && isDisplayed(backToProductsButton, "Back to products button");
    }

    /**
     * @return the product as rendered on this page
     */
    public Product getProduct() {
        return Product.fromDisplay(
                getText(productName, "Product name"),
                getText(productDescription, "Product description"),
                getText(productPrice, "Product price"));
    }

    /**
     * Adds the displayed product to the cart.
     *
     * @return this page, for chaining
     */
    public ProductDetailsPage addToCart() {
        click(addToCartButton, "Add to cart button");
        return this;
    }

    /**
     * Removes the displayed product from the cart.
     *
     * @return this page, for chaining
     */
    public ProductDetailsPage removeFromCart() {
        click(removeButton, "Remove button");
        return this;
    }

    /**
     * @return {@code true} when the button offers removal, i.e. the item is in the cart
     */
    public boolean isInCart() {
        return isDisplayed(By.cssSelector("button[data-test^='remove']"));
    }

    /**
     * Returns to the catalogue.
     *
     * @return the products page
     */
    public ProductsPage backToProducts() {
        click(backToProductsButton, "Back to products button");
        return new ProductsPage();
    }
}
