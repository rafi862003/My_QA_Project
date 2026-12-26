package com.automation.framework.pages;

import com.automation.framework.models.Product;
import com.automation.framework.pages.components.NavigationHeader;
import com.automation.framework.utils.JavaScriptUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.openqa.selenium.NoSuchElementException;

/**
 * The product catalogue shown immediately after a successful sign-in.
 *
 * <p>Add-to-cart buttons are located relative to the product card rather than by a
 * global index, so inserting a product into the catalogue does not break the tests.</p>
 */
public class ProductsPage extends BasePage {

    private static final By PRODUCT_CARD = By.className("inventory_item");
    private static final By PRODUCT_NAME = By.className("inventory_item_name");
    private static final By PRODUCT_PRICE = By.className("inventory_item_price");
    private static final By PRODUCT_DESCRIPTION = By.className("inventory_item_desc");

    @FindBy(css = "[data-test='title']")
    private WebElement pageHeading;

    @FindBy(css = "[data-test='product-sort-container']")
    private WebElement sortDropdown;

    @FindBy(className = "inventory_list")
    private WebElement inventoryContainer;

    private final NavigationHeader header = new NavigationHeader();

    /**
     * @return the persistent header component for cart and menu interactions
     */
    public NavigationHeader header() {
        return header;
    }

    /**
     * @return {@code true} when the catalogue has rendered at least one product
     */
    public boolean isLoaded() {
        return isDisplayed(inventoryContainer, "Inventory container")
                && !findAll(PRODUCT_CARD).isEmpty();
    }

    /**
     * @return the page heading, e.g. {@code "Products"}
     */
    public String getHeading() {
        return getText(pageHeading, "Page heading");
    }

    /**
     * @return the number of product cards rendered
     */
    public int getProductCount() {
        return findAll(PRODUCT_CARD).size();
    }

    /**
     * @return every catalogue item with its name, description and price
     */
    public List<Product> getAllProducts() {
        final List<Product> products = new ArrayList<>();
        for (final WebElement card : findAll(PRODUCT_CARD)) {
            products.add(Product.fromDisplay(
                    card.findElement(PRODUCT_NAME).getText().trim(),
                    card.findElement(PRODUCT_DESCRIPTION).getText().trim(),
                    card.findElement(PRODUCT_PRICE).getText().trim()));
        }
        return products;
    }

    /**
     * @return product names in the order the catalogue renders them
     */
    public List<String> getProductNames() {
        return getTexts(findAll(PRODUCT_NAME));
    }

    /**
     * @return product prices in the order the catalogue renders them
     */
    public List<BigDecimal> getProductPrices() {
        return getAllProducts().stream().map(Product::price).toList();
    }

    /**
     * Adds a named product to the cart.
     *
     * @param productName exact product name as displayed
     * @return this page, for chaining
     * @throws NoSuchElementException when no card matches the name
     */
    public ProductsPage addToCart(final String productName) {
        final WebElement card = findProductCard(productName);
        JavaScriptUtils.scrollIntoView(card);
        click(card.findElement(By.cssSelector("button[data-test^='add-to-cart']")),
                "Add to cart - " + productName);
        return this;
    }

    /**
     * Adds several products in one call, as a journey precondition.
     *
     * @param productNames product names to add
     * @return this page, for chaining
     */
    public ProductsPage addToCart(final List<String> productNames) {
        productNames.forEach(this::addToCart);
        return this;
    }

    /**
     * Removes a named product from the cart while staying on the catalogue.
     *
     * @param productName exact product name as displayed
     * @return this page, for chaining
     */
    public ProductsPage removeFromCart(final String productName) {
        final WebElement card = findProductCard(productName);
        click(card.findElement(By.cssSelector("button[data-test^='remove']")),
                "Remove from cart - " + productName);
        return this;
    }

    /**
     * @param productName exact product name as displayed
     * @return {@code true} when the card's button offers removal, i.e. the item is in the cart
     */
    public boolean isProductInCart(final String productName) {
        return !findProductCard(productName)
                .findElements(By.cssSelector("button[data-test^='remove']"))
                .isEmpty();
    }

    /**
     * Applies a catalogue sort order.
     *
     * @param option visible option text, e.g. {@code "Price (low to high)"}
     * @return this page, for chaining
     */
    public ProductsPage sortBy(final String option) {
        selectByVisibleText(sortDropdown, option, "Sort dropdown");
        return this;
    }

    /**
     * @return {@code true} when prices are rendered in ascending order
     */
    public boolean isSortedByPriceAscending() {
        final List<BigDecimal> prices = getProductPrices();
        return prices.equals(prices.stream().sorted().toList());
    }

    /**
     * @return {@code true} when names are rendered in ascending alphabetical order
     */
    public boolean isSortedByNameAscending() {
        final List<String> names = getProductNames();
        return names.equals(names.stream()
                .sorted(Comparator.comparing(name -> name.toLowerCase(Locale.ROOT)))
                .toList());
    }

    /**
     * Opens a product's detail page.
     *
     * @param productName exact product name as displayed
     * @return the product detail page
     */
    public ProductDetailsPage openProduct(final String productName) {
        click(findProductCard(productName).findElement(PRODUCT_NAME), "Product link - " + productName);
        return new ProductDetailsPage();
    }

    /**
     * Opens the cart.
     *
     * @return the cart page
     */
    public CartPage openCart() {
        header.openCart();
        return new CartPage();
    }

    private WebElement findProductCard(final String productName) {
        return findAll(PRODUCT_CARD).stream()
                .filter(card -> productName.equalsIgnoreCase(card.findElement(PRODUCT_NAME).getText().trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "No product card found for '" + productName + "'. Rendered products: "
                                + getProductNames()));
    }
}
