# Structural conventions for static analysis

This codebase is written so a tool can parse it and recover the *test model* — pages,
locators, actions, cases, data bindings and suite composition — without executing anything.
Every convention below is held consistently across the whole source tree, so a parser can
rely on it rather than pattern-matching defensively.

Read this alongside `ARCHITECTURE.md`, which describes the same structure from a design
rather than a parsing point of view.

---

## 1. What is recoverable, and from where

| Model element | Source of truth | How to recover it |
|---|---|---|
| Test case | `@Test` method in `src/test/java/.../tests/**` | Method declaration |
| Case id, requirement, owner, category | `@FrameworkAnnotation` on the same method | Annotation members |
| Suite membership | `groups` on `@Test`; `<groups>` / `<classes>` / `<packages>` in `suites/*.xml` | Annotation + XML |
| Page | Class extending `BasePage` in `framework/pages/**` | Supertype |
| Locator | `@FindBy` field, or `private static final By` constant | Field declaration |
| Action | `public` method on a page class | Method signature |
| Screen transition | Return type of a page's public method | Return type |
| Data binding | `dataProvider` + `dataProviderClass` on `@Test` | Annotation members |
| Data file | `FrameworkConstants.*_TEST_DATA_PATH` referenced in `TestDataProvider` | Constant resolution |
| Configuration key | `@Key` on a `FrameworkConfig` method | Annotation member |

---

## 2. Naming grammar

Held without exception, so names alone classify a declaration:

```
Page object            <Noun>Page                 LoginPage, CartPage, CheckoutOverviewPage
Component object       <Noun>                     NavigationHeader          (in pages/components)
Test class             <Noun>Test                 LoginTest, CheckoutJourneyTest
Test method            should<Outcome>[<Condition>]  shouldRejectInvalidCredentials
Data provider method   <plural noun>              loginScenarios, checkoutValidationData
Factory / manager      <Noun>Factory | <Noun>Manager
Static utility         <Noun>Utils                ScreenshotUtils, ExcelUtils
Enum constant          UPPER_SNAKE_CASE
Locator constant       UPPER_SNAKE_CASE : By      PRODUCT_CARD, ERROR_CONTAINER
Test case id           TC-<AREA>-<NNN>            TC-AUTH-001
Requirement id         REQ-<AREA>-<NN>            REQ-AUTH-01
```

One class per file; the file name always equals the public type name. Packages mirror
directories with no exceptions.

---

## 3. Locator declaration — exactly two forms

Any element reference in this codebase is one of:

**Form A — PageFactory field** (an element used as a singleton on the page):

```java
@FindBy(id = "login-button")
private WebElement loginButton;
```

**Form B — `By` constant** (an element queried repeatedly, used as a scope root, or
matched as a collection):

```java
private static final By PRODUCT_CARD = By.className("inventory_item");
```

There is no third form: no inline `driver.findElement(By.id("x"))` in a test, no locator
string built at the call site, and no XPath assembled by concatenation. A parser can
therefore enumerate a page's surface by reading field declarations only.

Locator strategies in use, in order of preference: `id` → `data-test` attribute CSS →
`className` → other CSS. XPath appears nowhere, which is itself a recoverable property.

Nested lookups are expressed as `scopeElement.findElement(CONSTANT)` inside a page's private
helper (`findProductCard`, `findItem`) — never in a test or a public page method.

---

## 4. Test method shape

Every test body follows the same three-part shape, so an extractor can segment it:

```java
@FrameworkAnnotation(testCaseId = …, requirement = …, description = …,
                     author = …, category = …)
@Test(groups = {…}, description = …[, dataProvider = …, dataProviderClass = …])
public void should<Outcome>(<data parameters>) {
    <1. arrange + act>   // a chain of page-object calls starting at loginAsStandardUser()
                         //    or launchApplication()
    <2. assert>          // assertThat(...) / assertSoftly(softly -> ...)
}
```

Properties a parser can rely on:

- The entry point of every chain is a `BaseTest` fixture method
  (`launchApplication()` or `loginAsStandardUser()`), never a `new` page object.
- Page-object chains are fluent, so the sequence of screens a case visits is the sequence of
  return types along the chain — recoverable by type resolution alone.
- Assertions are AssertJ, always in the form `assertThat(<actual>).as(<description>).<matcher>(<expected>)`.
  The `.as(..)` text is the human-readable expected result for that step.
- No `try`/`catch`, no conditionals and no loops in a test body, except the `switch` in the
  parameterised sort test, which maps a data-provider key to its expected ordering.
- No `WebDriver`, `By`, `WebElement` or wait reference appears in any test class. The single
  exception is the `BaseTest` fixture, which holds the newly created session in a local
  variable just long enough to hand it to `DriverManager`. Verify with:
  `grep -rn "WebDriver\|WebElement\|findElement\|By\." src/test/java --include=*.java | grep -v BaseTest.java`
  → no matches.

---

## 5. Data binding

```
@Test(dataProvider = "loginScenarios", dataProviderClass = TestDataProvider.class)
         │                                      │
         │                                      └─ one class holds every provider
         └─ matches @DataProvider(name = "loginScenarios")
```

- All providers live in `com.automation.tests.dataproviders.TestDataProvider` and are
  `public static` returning `Object[][]`.
- Each provider resolves its file through a `FrameworkConstants` path constant, so the
  test-to-data-file edge is recoverable by constant resolution:
  `TC-AUTH-003 → loginScenarios → JSON_TEST_DATA_PATH → testdata/test-data.json`.
- Providers emit domain records (`Credentials`, `CheckoutDetails`), not loose `String`s, so
  each column's meaning is carried by a named record component rather than by position.
- Excel sheets carry an `Execute` column; rows marked `no` are excluded at provider level,
  not commented out.

---

## 6. Framework invariants worth asserting in a parser

These hold everywhere and make good consistency checks for any tool reading this tree:

1. No class outside `framework/driver` calls a `WebDriver` constructor.
2. No class outside `framework/waits` constructs a `WebDriverWait` or `FluentWait`.
3. `Thread.sleep` appears in no executable statement — the only occurrences are two Javadoc
   comments stating the rule.
4. No implicit wait is configured; `DriverFactory.applyTimeouts` sets only page-load and
   script timeouts.
5. The driver is reached only via `DriverManager.getDriver()`; there is no `WebDriver`
   instance field on any test or page class except `BasePage.driver`, which is `final` and
   assigned once in the constructor.
6. Every `@Test` has both a `groups` attribute and a `@FrameworkAnnotation`, and the
   `CategoryType` values agree with the group names.
7. Every page-object public method either returns a page object (a transition) or returns a
   value / `void` (a query or an action) — never both responsibilities in one method.
8. Utility classes are `final` with a private constructor that throws `AssertionError`.

---

## 7. Suite composition

`src/test/resources/suites/*.xml` is the deployment descriptor of the suite:

- `smoke.xml` — group filter `smoke`, package-scoped, `parallel="methods"`.
- `regression.xml` — class-scoped, grouped into three `<test>` blocks by functional area.
- `parallel-cross-browser.xml` — one `<test>` block per browser, each pinning the
  `browser` parameter that `BaseTest.setUp` reads via `@Parameters`.

The `<listeners>` block in each suite is what wires reporting and retry; a suite without it
runs the tests but produces no report. Maven profiles in `pom.xml` map a profile name to a
suite file through the `suite.file` property, so the full chain
`mvn -Psmoke → suite.file → smoke.xml → groups → @Test methods` is statically resolvable.

---

## 8. Deliberate non-uniformities

Flagged so a parser does not treat them as noise:

| Location | Departure | Reason |
|---|---|---|
| `ProductCatalogTest.shouldSortCatalogue` | `switch` on a data-provider key | Four orderings share one journey; four near-identical methods would be worse. |
| `BasePage.click` | `catch` blocks | The only self-healing in the codebase, bounded to one retry. |
| `ExplicitWaitFactory.waitForElements` | swallows `TimeoutException` | Returns an empty list so a test can assert "no results" without catching. |
| `LoginPage` | both a `By` constant and `@FindBy` fields | The error banner is absent most of the time, so it is probed by locator, not held as a field. |
| `NavigationHeader.getCartItemCount` | `catch (NoSuchElementException)` | The badge is absent — not zero — when the cart is empty. |
