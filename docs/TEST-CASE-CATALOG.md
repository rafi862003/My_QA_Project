# Test case catalogue and traceability matrix

Generated from `@FrameworkAnnotation` metadata in the test sources. Every row maps a
requirement to the automated test that verifies it and the suite that runs it.

## 1. Traceability matrix

| Test case | Requirement | Test method | Class | Groups | Data source |
|---|---|---|---|---|---|
| TC-AUTH-001 | REQ-AUTH-01 | `shouldAuthenticateUserWithValidCredentials` | `LoginTest` | smoke, regression, authentication | config |
| TC-AUTH-002 | REQ-AUTH-02 | `shouldRefuseAccessToLockedOutUser` | `LoginTest` | regression, negative, authentication | config |
| TC-AUTH-003 | REQ-AUTH-03 | `shouldRejectInvalidCredentials` | `LoginTest` | regression, negative, authentication | `test-data.json` (6 rows) |
| TC-AUTH-004 | REQ-AUTH-04 | `shouldEndSessionOnLogout` | `LoginTest` | regression, authentication, security | config |
| TC-AUTH-005 | REQ-AUTH-05 | `shouldRejectEmptyCredentials` | `LoginTest` | regression, negative, authentication | inline |
| TC-CAT-001 | REQ-CAT-01 | `shouldRenderCompleteProductDetails` | `ProductCatalogTest` | smoke, regression, catalogue | application |
| TC-CAT-002 | REQ-CAT-02 | `shouldSortCatalogue` | `ProductCatalogTest` | regression, catalogue | `sortOptions` provider (4 rows) |
| TC-CAT-003 | REQ-CAT-03 | `shouldShowConsistentDetailsOnProductPage` | `ProductCatalogTest` | regression, catalogue | application |
| TC-CAT-004 | REQ-CAT-04 | `shouldAddToCartFromDetailPage` | `ProductCatalogTest` | regression, catalogue, cart | inline |
| TC-CART-001 | REQ-CART-01 | `shouldAddSingleProductToCart` | `ShoppingCartTest` | smoke, regression, cart | inline |
| TC-CART-002 | REQ-CART-02 | `shouldTrackBadgeCountAcrossMultipleAdditions` | `ShoppingCartTest` | regression, cart | inline |
| TC-CART-003 | REQ-CART-03 | `shouldClearBadgeWhenLastItemIsRemoved` | `ShoppingCartTest` | regression, cart | inline |
| TC-CART-004 | REQ-CART-04 | `shouldPersistCartContentsWhileShopping` | `ShoppingCartTest` | regression, cart | inline |
| TC-CART-005 | REQ-CART-05 | `shouldPriceCartLineItemsAtCataloguePrices` | `ShoppingCartTest` | regression, cart, pricing | application |
| TC-E2E-001 | REQ-ORDER-01 | `shouldCompletePurchaseJourney` | `CheckoutJourneyTest` | smoke, regression, e2e | inline |
| TC-E2E-002 | REQ-ORDER-02 | `shouldReconcileOrderTotalAgainstCartSubtotal` | `CheckoutJourneyTest` | regression, e2e, pricing | application |
| TC-E2E-003 | REQ-ORDER-03 | `shouldRejectIncompleteBuyerInformation` | `CheckoutJourneyTest` | regression, negative, e2e | `test-data.xlsx` → `CheckoutValidation` |
| TC-E2E-004 | REQ-ORDER-04 | `shouldAbandonOrderAtSummaryStep` | `CheckoutJourneyTest` | regression, e2e | inline |

**Totals:** 18 test methods · 29 executed iterations once the three data providers expand
(15 single-iteration + 6 login rows + 4 sort options + 4 executable checkout rows) ·
4 smoke cases · 2 pricing-sensitive cases.

## 2. Detailed cases

### TC-AUTH-001 — Valid credentials grant access
- **Preconditions:** application reachable; `standard_user` is active.
- **Steps:** open the application → enter the configured user name and password → submit.
- **Expected:** catalogue renders; heading reads `Products`; URL contains `inventory.html`.
- **Assertion style:** soft — three independent facts about one screen are all reported.

### TC-AUTH-002 — Locked-out account is refused
- **Preconditions:** `locked_out_user` is locked by an administrator.
- **Steps:** submit the locked account's valid credentials.
- **Expected:** an error banner naming the lock-out; the browser stays on the login screen.
- **Why it matters:** a silent failure or a redirect here is an access-control defect.

### TC-AUTH-003 — Invalid credentials are rejected (data-driven)
Rows in `test-data.json`: unknown user, wrong password, blank user name, blank password,
locked-out user, SQL-injection string. Each asserts the expected message fragment.
- **Security note:** the unknown-user and wrong-password rows expect the *same* message, so
  the test fails if the application starts disclosing which field was wrong — user
  enumeration.

### TC-CART-005 / TC-E2E-002 — Pricing reconciliation
Totals are never hard-coded. The test reads catalogue prices, sums them itself, and asserts
the cart subtotal and the checkout total against that sum, so a price change is not a test
failure but a pricing *defect* is.

### TC-E2E-003 — Checkout validation (data-driven)
Rows in `test-data.xlsx` → `CheckoutValidation`, with an `Execute` column so a tester can
disable a row without touching code. Covers each required field individually plus the
all-blank case; the whitespace-only row is parked (`Execute=no`) pending a product decision.

## 3. Coverage gaps, stated deliberately

| Area | Status | Reason |
|---|---|---|
| Payment authorisation | Not covered | The demo application has no payment step. |
| Accessibility (WCAG) | Not covered | Needs axe-core integration; tracked separately. |
| Visual regression | Not covered | Needs a baseline image store. |
| Performance timings | Not covered | Belongs in a load-test suite, not a functional one. |
| `problem_user` / `performance_glitch_user` | Partially covered | Accounts exist in config; journeys not yet written. |
