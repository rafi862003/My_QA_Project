package com.automation.tests.e2e;

import com.automation.framework.annotations.FrameworkAnnotation;
import com.automation.framework.enums.AuthorType;
import com.automation.framework.enums.CategoryType;
import com.automation.framework.models.CheckoutDetails;
import com.automation.framework.pages.CartPage;
import com.automation.framework.pages.CheckoutCompletePage;
import com.automation.framework.pages.CheckoutInformationPage;
import com.automation.framework.pages.CheckoutOverviewPage;
import com.automation.framework.pages.ProductsPage;
import com.automation.tests.BaseTest;
import com.automation.tests.dataproviders.TestDataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * End-to-end purchase journeys: sign in, select, check out, confirm.
 *
 * <p>These are the tests that justify the suite's existence &mdash; each one exercises
 * authentication, catalogue, cart, pricing and order confirmation in a single pass, so a
 * regression anywhere in that chain fails here even if the narrower functional tests
 * happen to pass.</p>
 */
public class CheckoutJourneyTest extends BaseTest {

    private static final List<String> ORDER_ITEMS = List.of(
            "Sauce Labs Backpack",
            "Sauce Labs Fleece Jacket");

    @FrameworkAnnotation(
            testCaseId = "TC-E2E-001",
            requirement = "REQ-ORDER-01",
            description = "A standard user can complete a purchase from sign-in to order confirmation",
            author = AuthorType.RAFI,
            category = {CategoryType.SMOKE, CategoryType.E2E, CategoryType.REGRESSION})
    @Test(groups = {"smoke", "regression", "e2e"},
            description = "Happy-path purchase journey completes and is confirmed")
    public void shouldCompletePurchaseJourney() {
        final CheckoutCompletePage confirmation = loginAsStandardUser()
                .addToCart(ORDER_ITEMS)
                .openCart()
                .proceedToCheckout()
                .submit(CheckoutDetails.defaultBuyer())
                .finishOrder();

        assertSoftly(softly -> {
            softly.assertThat(confirmation.isLoaded()).as("Confirmation page should render").isTrue();
            softly.assertThat(confirmation.getConfirmationMessage())
                    .as("Order confirmation headline")
                    .containsIgnoringCase("thank you for your order");
            softly.assertThat(confirmation.getDispatchMessage())
                    .as("Dispatch note")
                    .isNotBlank();
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-E2E-002",
            requirement = "REQ-ORDER-02",
            description = "The order total equals the cart subtotal plus the tax the application applies",
            author = AuthorType.RAFI,
            category = {CategoryType.E2E, CategoryType.REGRESSION})
    @Test(groups = {"regression", "e2e", "pricing"},
            description = "Checkout totals reconcile against the cart subtotal")
    public void shouldReconcileOrderTotalAgainstCartSubtotal() {
        final CartPage cartPage = loginAsStandardUser()
                .addToCart(ORDER_ITEMS)
                .openCart();
        final BigDecimal cartSubtotal = cartPage.getCalculatedSubtotal();

        final CheckoutOverviewPage overview = cartPage
                .proceedToCheckout()
                .submit(CheckoutDetails.defaultBuyer());

        assertSoftly(softly -> {
            softly.assertThat(overview.getSubtotal())
                    .as("Checkout subtotal should equal the cart subtotal")
                    .isEqualByComparingTo(cartSubtotal);
            softly.assertThat(overview.getTax())
                    .as("Tax should be a positive amount")
                    .isGreaterThan(BigDecimal.ZERO);
            softly.assertThat(overview.isTotalArithmeticCorrect())
                    .as("Rendered total must equal subtotal plus tax")
                    .isTrue();
        });
    }

    @FrameworkAnnotation(
            testCaseId = "TC-E2E-003",
            requirement = "REQ-ORDER-03",
            description = "Incomplete buyer information is rejected with a field-specific message",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.E2E, CategoryType.NEGATIVE, CategoryType.DATA_DRIVEN})
    @Test(groups = {"regression", "negative", "e2e"},
            dataProvider = "checkoutValidationData",
            dataProviderClass = TestDataProvider.class,
            description = "Checkout form validation blocks incomplete submissions")
    public void shouldRejectIncompleteBuyerInformation(final CheckoutDetails details,
                                                       final String expectedMessage,
                                                       final String scenario) {
        final CheckoutInformationPage informationPage = loginAsStandardUser()
                .addToCart(ORDER_ITEMS.get(0))
                .openCart()
                .proceedToCheckout()
                .submitExpectingValidationError(details);

        assertThat(informationPage.getErrorMessage())
                .as("Validation message for scenario [%s]", scenario)
                .contains(expectedMessage);
    }

    @FrameworkAnnotation(
            testCaseId = "TC-E2E-004",
            requirement = "REQ-ORDER-04",
            description = "Cancelling at the summary step abandons the order without placing it",
            author = AuthorType.QA_ENGINEER,
            category = {CategoryType.E2E, CategoryType.REGRESSION})
    @Test(groups = {"regression", "e2e"},
            description = "An order can be abandoned at the summary step")
    public void shouldAbandonOrderAtSummaryStep() {
        final ProductsPage productsPage = loginAsStandardUser()
                .addToCart(ORDER_ITEMS.get(0))
                .openCart()
                .proceedToCheckout()
                .submit(CheckoutDetails.defaultBuyer())
                .cancel();

        assertSoftly(softly -> {
            softly.assertThat(productsPage.isLoaded())
                    .as("Cancelling should return the user to the catalogue")
                    .isTrue();
            softly.assertThat(productsPage.header().getCartItemCount())
                    .as("An abandoned order must leave the cart contents intact")
                    .isEqualTo(1);
        });
    }
}
