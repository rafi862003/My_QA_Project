package com.automation.tests.functional;

import com.automation.framework.annotations.FrameworkAnnotation;
import com.automation.framework.enums.AuthorType;
import com.automation.framework.enums.CategoryType;
import com.automation.framework.models.Product;
import com.automation.framework.pages.ProductDetailsPage;
import com.automation.framework.pages.ProductsPage;
import com.automation.tests.BaseTest;
import com.automation.tests.dataproviders.TestDataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * Catalogue rendering, sorting and product detail navigation.
 */
public class ProductCatalogTest extends BaseTest {

    private static final String SAMPLE_PRODUCT = "Sauce Labs Backpack";

    @FrameworkAnnotation(
            testCaseId = "TC-CAT-001",
            requirement = "REQ-CAT-01",
            description = "The catalogue lists every available product with a name, description and price",
            author = AuthorType.RAFI,
            category = {CategoryType.SMOKE, CategoryType.REGRESSION})
    @Test(groups = {"smoke", "regression", "catalogue"},
            description = "All catalogue items render with complete details")
    public void shouldRenderCompleteProductDetails() {
        final List<Product> products = loginAsStandardUser().getAllProducts();

        assertThat(products).as("Catalogue must not be empty").isNotEmpty();
        assertSoftly(softly -> products.forEach(product -> {
            softly.assertThat(product.name()).as("Product name").isNotBlank();
            softly.assertThat(product.description()).as("Description of [%s]", product.name()).isNotBlank();
            softly.assertThat(product.price())
                    .as("Price of [%s]", product.name())
                    .isGreaterThan(BigDecimal.ZERO);
        }));
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CAT-002",
            requirement = "REQ-CAT-02",
            description = "Each sort option reorders the catalogue as its label promises",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION, CategoryType.DATA_DRIVEN})
    @Test(groups = {"regression", "catalogue"},
            dataProvider = "sortOptions",
            dataProviderClass = TestDataProvider.class,
            description = "Catalogue sorting honours the selected option")
    public void shouldSortCatalogue(final String sortOption, final String expectedOrder) {
        final ProductsPage productsPage = loginAsStandardUser().sortBy(sortOption);

        switch (expectedOrder) {
            case "NAME_ASC" -> assertThat(productsPage.getProductNames())
                    .as("Names ascending for [%s]", sortOption)
                    .isSortedAccordingTo(Comparator.<String, String>comparing(
                            name -> name.toLowerCase(Locale.ROOT)));
            case "NAME_DESC" -> assertThat(productsPage.getProductNames())
                    .as("Names descending for [%s]", sortOption)
                    .isSortedAccordingTo(Comparator.<String, String>comparing(
                            name -> name.toLowerCase(Locale.ROOT)).reversed());
            case "PRICE_ASC" -> assertThat(productsPage.getProductPrices())
                    .as("Prices ascending for [%s]", sortOption)
                    .isSortedAccordingTo(Comparator.naturalOrder());
            case "PRICE_DESC" -> assertThat(productsPage.getProductPrices())
                    .as("Prices descending for [%s]", sortOption)
                    .isSortedAccordingTo(Comparator.reverseOrder());
            default -> throw new IllegalArgumentException("Unmapped sort expectation: " + expectedOrder);
        }
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CAT-003",
            requirement = "REQ-CAT-03",
            description = "A product's detail page shows the same name, description and price as its card",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.REGRESSION})
    @Test(groups = {"regression", "catalogue"},
            description = "Detail page content matches the catalogue card")
    public void shouldShowConsistentDetailsOnProductPage() {
        final ProductsPage productsPage = loginAsStandardUser();
        final Product fromCatalogue = productsPage.getAllProducts().stream()
                .filter(product -> SAMPLE_PRODUCT.equals(product.name()))
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Fixture product [" + SAMPLE_PRODUCT + "] is missing from the catalogue"));

        final ProductDetailsPage detailsPage = productsPage.openProduct(SAMPLE_PRODUCT);

        assertSoftly(softly -> {
            softly.assertThat(detailsPage.isLoaded()).as("Detail page should render").isTrue();
            softly.assertThat(detailsPage.getProduct())
                    .as("Detail page content should match the catalogue card exactly")
                    .isEqualTo(fromCatalogue);
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-CAT-004",
            requirement = "REQ-CAT-04",
            description = "A product added from its detail page is reflected in the cart badge",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.REGRESSION})
    @Test(groups = {"regression", "catalogue", "cart"},
            description = "Adding to the cart from the detail page updates the badge")
    public void shouldAddToCartFromDetailPage() {
        final ProductDetailsPage detailsPage = loginAsStandardUser()
                .openProduct(SAMPLE_PRODUCT)
                .addToCart();

        assertSoftly(softly -> {
            softly.assertThat(detailsPage.isInCart())
                    .as("The button should switch to Remove once the item is in the cart")
                    .isTrue();
            softly.assertThat(detailsPage.header().getCartItemCount())
                    .as("Cart badge count")
                    .isEqualTo(1);
        });
    }
}
