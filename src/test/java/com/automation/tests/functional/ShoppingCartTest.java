package com.automation.tests.functional;

import com.automation.framework.annotations.FrameworkAnnotation;
import com.automation.framework.enums.AuthorType;
import com.automation.framework.enums.CategoryType;
import com.automation.framework.models.Product;
import com.automation.framework.pages.CartPage;
import com.automation.framework.pages.ProductsPage;
import com.automation.tests.BaseTest;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * Cart behaviour: adding, removing, badge counts, persistence across navigation and
 * subtotal arithmetic.
 */
public class ShoppingCartTest extends BaseTest {

    private static final List<String> THREE_PRODUCTS = List.of(
            "Sauce Labs Backpack",
            "Sauce Labs Bike Light",
            "Sauce Labs Bolt T-Shirt");

    @FrameworkAnnotation(
            testCaseId = "TC-CART-001",
            requirement = "REQ-CART-01",
            description = "Adding a single product updates the badge and lists the item in the cart",
            author = AuthorType.RAFI,
            category = {CategoryType.SMOKE, CategoryType.REGRESSION})
    @Test(groups = {"smoke", "regression", "cart"},
            description = "A single product can be added to the cart")
    public void shouldAddSingleProductToCart() {
        final String product = THREE_PRODUCTS.get(0);
        final CartPage cartPage = loginAsStandardUser()
                .addToCart(product)
                .openCart();

        assertSoftly(softly -> {
            softly.assertThat(cartPage.getItemCount()).as("Line item count").isEqualTo(1);
            softly.assertThat(cartPage.contains(product)).as("Cart should list [%s]", product).isTrue();
            softly.assertThat(cartPage.getQuantity(product)).as("Quantity for [%s]", product).isEqualTo(1);
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CART-002",
            requirement = "REQ-CART-02",
            description = "The badge count tracks the number of distinct products in the cart",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION})
    @Test(groups = {"regression", "cart"},
            description = "Badge count matches the number of items added")
    public void shouldTrackBadgeCountAcrossMultipleAdditions() {
        final ProductsPage productsPage = loginAsStandardUser().addToCart(THREE_PRODUCTS);

        assertThat(productsPage.header().getCartItemCount())
                .as("Badge should show one unit per distinct product added")
                .isEqualTo(THREE_PRODUCTS.size());
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CART-003",
            requirement = "REQ-CART-03",
            description = "Removing the last item empties the cart and hides the badge",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.REGRESSION, CategoryType.NEGATIVE})
    @Test(groups = {"regression", "cart"},
            description = "Removing the last item clears the cart and the badge")
    public void shouldClearBadgeWhenLastItemIsRemoved() {
        final String product = THREE_PRODUCTS.get(1);
        final CartPage cartPage = loginAsStandardUser()
                .addToCart(product)
                .openCart()
                .removeItem(product);

        assertSoftly(softly -> {
            softly.assertThat(cartPage.isEmpty()).as("Cart should hold no line items").isTrue();
            softly.assertThat(cartPage.header().isCartBadgeDisplayed())
                    .as("Badge must disappear rather than show zero")
                    .isFalse();
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CART-004",
            requirement = "REQ-CART-04",
            description = "Cart contents survive navigation back to the catalogue",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.REGRESSION})
    @Test(groups = {"regression", "cart"},
            description = "Cart contents persist when the user continues shopping")
    public void shouldPersistCartContentsWhileShopping() {
        final ProductsPage productsPage = loginAsStandardUser()
                .addToCart(THREE_PRODUCTS.get(0))
                .openCart()
                .continueShopping();

        assertSoftly(softly -> {
            softly.assertThat(productsPage.isProductInCart(THREE_PRODUCTS.get(0)))
                    .as("The catalogue card should still offer removal for an item already in the cart")
                    .isTrue();
            softly.assertThat(productsPage.header().getCartItemCount())
                    .as("Badge count after returning to the catalogue")
                    .isEqualTo(1);
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CART-005",
            requirement = "REQ-CART-05",
            description = "The cart subtotal equals the sum of its line items at catalogue prices",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION})
    @Test(groups = {"regression", "cart", "pricing"},
            description = "Line item prices in the cart match the catalogue")
    public void shouldPriceCartLineItemsAtCataloguePrices() {
        final ProductsPage productsPage = loginAsStandardUser();
        final BigDecimal catalogueTotal = productsPage.getAllProducts().stream()
                .filter(product -> THREE_PRODUCTS.contains(product.name()))
                .map(Product::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        final CartPage cartPage = productsPage.addToCart(THREE_PRODUCTS).openCart();

        assertThat(cartPage.getCalculatedSubtotal())
                .as("Cart subtotal should equal the sum of the same products' catalogue prices")
                .isEqualByComparingTo(catalogueTotal);
    }
}
