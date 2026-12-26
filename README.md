# Selenium Automation Framework

Production-grade UI test automation framework: **Java 17 · Selenium 4 · TestNG · ExtentReports · Maven**.

Hybrid design — Page Object Model for structure, data-driven providers for coverage, and a
thread-confined driver so the suite runs in parallel without cross-talk.

The application under test is the public [SauceDemo](https://www.saucedemo.com) storefront, chosen so
the suite is runnable out of the box with no environment to provision.

---

## 1. Quick start

```bash
# Prerequisites: JDK 17+, Maven 3.8+, Chrome installed. No driver binary needed —
# Selenium Manager (bundled since Selenium 4.6) resolves and caches it.

git clone <repository-url>
cd selenium-automation-framework

mvn clean test                                  # full regression, headless Chrome
mvn clean test -Psmoke                          # smoke suite only
mvn clean test -Dbrowser=firefox -Dheadless=false
mvn clean test -Dtest=LoginTest                 # single class (bypasses the suite XML)
mvn clean test -Dtest=LoginTest#shouldEndSessionOnLogout   # single method
```

Group filtering is done by suite file rather than by `-Dgroups`: Surefire ignores `groups`
when `suiteXmlFiles` is configured, so `-Psmoke` is the supported way to narrow a run.

The report is written to `reports/ExecutionReport.html`; logs to `logs/automation.log`;
failure screenshots to `reports/screenshots/`.

### Cross-browser on a Grid

```bash
docker compose -f docker-compose-grid.yml up -d
mvn clean test -Pparallel,grid -Dgrid.url=http://localhost:4444/wd/hub
docker compose -f docker-compose-grid.yml down
```

---

## 2. Project layout

```
selenium-automation-framework
├── pom.xml                          Dependency and plugin management, execution profiles
├── Jenkinsfile                      Declarative CI pipeline
├── docker-compose-grid.yml          Selenium Grid 4 (hub + chrome/firefox/edge nodes)
├── .github/workflows/               GitHub Actions: smoke on PR, regression nightly
│
├── src/main/java/com/automation/framework/
│   ├── annotations/                 @FrameworkAnnotation — test metadata and traceability
│   ├── config/                      Typed, layered configuration (Owner)
│   ├── constants/                   Paths, timeouts, retry ceiling
│   ├── driver/                      DriverFactory, DriverManager (ThreadLocal), options
│   ├── enums/                       BrowserType, RunMode, WaitStrategy, Author, Category
│   ├── exceptions/                  Framework exception hierarchy
│   ├── listeners/                   TestNG listener, retry analyzer, annotation transformer
│   ├── models/                      Immutable test-data records
│   ├── pages/                       BasePage + page objects + reusable components
│   ├── reports/                     ExtentReports lifecycle and thread-safe logger
│   ├── utils/                       Screenshot, JSON, Excel, JavaScript, date helpers
│   └── waits/                       ExplicitWaitFactory — the only synchronisation point
│
└── src/test/
    ├── java/com/automation/tests/
    │   ├── BaseTest.java            Per-method session lifecycle
    │   ├── dataproviders/           TestNG data providers over JSON and Excel
    │   ├── functional/              Login, catalogue, cart
    │   └── e2e/                     Checkout journeys
    └── resources/
        ├── config/config.properties Environment configuration
        ├── log4j2.xml               Console (INFO) + rolling file (DEBUG)
        ├── suites/                  smoke, regression, parallel-cross-browser
        └── testdata/                test-data.json, test-data.xlsx
```

---

## 3. Design decisions worth knowing

| Decision | Reason |
|---|---|
| Driver in a `ThreadLocal`, never an instance field | TestNG reuses one class instance across parallel methods; an instance field is the classic cause of two tests sharing one browser. |
| One browser session per test method | Tests stay independent and can run in any order or subset; no test inherits a cart or a cookie. |
| **No implicit wait anywhere** | Mixing implicit and explicit waits makes every `WebDriverWait` timeout unpredictable. All synchronisation goes through `ExplicitWaitFactory`. |
| **No `Thread.sleep`** | Enforced by convention and reviewable with one grep; sleeps trade run time for an illusion of stability. |
| Layered config: CLI → env → local file → committed file → default | The same build artefact runs on a laptop and in CI with no edit. |
| Page methods return the next page object | A misrouted navigation fails at compile time, not three assertions later. |
| Interactions take an `elementName` | Turns `ElementClickInterceptedException at line 84` into `Could not click [Checkout button]`. |
| Money as `BigDecimal` | `double` arithmetic produces false failures on totals such as `29.99 + 9.99`. |
| Retry ceiling of 1, switchable off | Contains genuine environment flakiness; too high a ceiling hides product defects. |
| Credentials never committed | `password` is supplied by environment variable or CI secret; the file default is the demo app's public value only. |

---

## 4. Configuration reference

Every key below can be overridden on the command line with `-Dkey=value`, by an environment
variable, or in the git-ignored `src/test/resources/config/config-local.properties`.

| Key | Default | Purpose |
|---|---|---|
| `baseUrl` | `https://www.saucedemo.com` | Application under test |
| `browser` | `chrome` | `chrome` \| `firefox` \| `edge` \| `safari` |
| `headless` | `true` | Run without a visible window |
| `runMode` | `local` | `local` \| `remote` (Grid) |
| `gridUrl` | `http://localhost:4444/wd/hub` | Grid hub, used when `runMode=remote`. Override with `-Dgrid.url=…` |
| `explicitWaitSeconds` | `20` | Ceiling for every explicit wait |
| `screenshotOnFailure` | `true` | Embed a screenshot in the report on failure |
| `screenshotOnPass` | `false` | Embed one on success too (roughly doubles report size) |
| `retryFailedTests` | `true` | Enable the retry analyzer |
| `password` | demo value | Application password. Override with `-Dapp.password=…` or a `password` environment variable; never commit a real one |
| `windowWidth` / `windowHeight` | `1920` / `1080` | Viewport for headless runs |

---

## 5. Writing a new test

```java
public class ExampleTest extends BaseTest {

    @FrameworkAnnotation(
            testCaseId = "TC-CART-010",
            requirement = "REQ-CART-07",
            description = "Business-readable statement of what is being proven",
            author = AuthorType.RAFI,
            category = {CategoryType.REGRESSION, CategoryType.SMOKE})
    @Test(groups = {"regression", "cart"}, description = "One-line summary")
    public void shouldDoTheThing() {
        CartPage cart = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .openCart();

        assertThat(cart.getItemCount())
                .as("Line item count")
                .isEqualTo(1);
    }
}
```

Conventions enforced by review:

1. Test methods read as a sentence: `should<ExpectedOutcome><UnderCondition>`.
2. Every `@Test` carries both `@FrameworkAnnotation` (reporting and traceability) and
   TestNG `groups` (suite selection). The category enum and the group names agree.
3. No locators, waits or `WebDriver` calls in a test class. If a test needs a new
   interaction, it is added to the page object.
4. Every assertion carries an `.as(..)` description.
5. Test data that varies goes to `testdata/`, not into the test body.

---

## 6. Reporting

- **ExtentReports** (`reports/ExecutionReport.html`) — dashboard, per-test steps, embedded
  failure screenshots, and Category / Author views populated from `@FrameworkAnnotation`.
- **Surefire** (`target/surefire-reports/`) — JUnit XML consumed by Jenkins and GitHub Actions.
- **Log4j2** (`logs/automation.log`) — DEBUG trail with the thread name on every line, which is
  how a line in a parallel run is traced back to its test method.

---

## 7. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `DriverNotInitialisedException` | The test class does not extend `BaseTest`, or a `@BeforeMethod` in a subclass overrode `setUp` without calling it. |
| `SessionNotCreatedException: browser version mismatch` | Clear the Selenium Manager cache: `rm -rf ~/.cache/selenium`. |
| Random "page crash" on a Grid node | `shm_size` is too small; the supplied compose file sets 2 GB per node. |
| Report is written but empty | The suite XML does not register `TestNGListener`, so `flushReport()` never ran. |
| Tests pass alone, fail in parallel | State shared between tests — look for a `static` field or a `WebDriver` instance field. |

---

## 8. Test coverage

See [`docs/TEST-CASE-CATALOG.md`](docs/TEST-CASE-CATALOG.md) for the full case list and the
requirement traceability matrix, and [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for the
layer-by-layer design.
