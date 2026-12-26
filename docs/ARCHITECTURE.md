# Architecture

## 1. Layers

```
┌──────────────────────────────────────────────────────────────────────┐
│  Suite layer            src/test/resources/suites/*.xml              │
│  Which tests run, in what order, on which browser, how parallel      │
└───────────────┬──────────────────────────────────────────────────────┘
                │ TestNG reads the XML, applies listeners
┌───────────────▼──────────────────────────────────────────────────────┐
│  Test layer             com.automation.tests.*                       │
│  Business intent and assertions only. No locators, no waits,         │
│  no WebDriver references.                                            │
└───────────────┬──────────────────────────────────────────────────────┘
                │ calls business methods, receives the next page object
┌───────────────▼──────────────────────────────────────────────────────┐
│  Page layer             com.automation.framework.pages.*             │
│  Locators + business methods. Knows the screen, not the test.        │
└───────────────┬──────────────────────────────────────────────────────┘
                │ inherits instrumented primitives
┌───────────────▼──────────────────────────────────────────────────────┐
│  Framework core         driver · waits · config · reports · utils    │
│  Session lifecycle, synchronisation, configuration, reporting        │
└───────────────┬──────────────────────────────────────────────────────┘
                │
┌───────────────▼──────────────────────────────────────────────────────┐
│  Selenium WebDriver 4  ──►  local browser  |  Selenium Grid          │
└──────────────────────────────────────────────────────────────────────┘
```

A dependency only ever points downwards. The page layer never imports a test class; the
framework core never imports a page object. That is what allows the core to be extracted
into a shared library once a second suite needs it.

## 2. Execution sequence for one test method

```
TestNG                 BaseTest            DriverFactory        TestNGListener
  │                       │                     │                    │
  ├─ onStart(suite) ──────┼─────────────────────┼───────────────────►│ initReport()
  ├─ @BeforeMethod ──────►│                     │                    │
  │                       ├─ createDriver() ───►│                    │
  │                       │   ◄── WebDriver ────┤                    │
  │                       ├─ DriverManager.setDriver(..)             │
  ├─ onTestStart ─────────┼─────────────────────┼───────────────────►│ createTest(), read
  │                       │                     │                    │ @FrameworkAnnotation
  ├─ test method ─────────┼─ page objects ─► ExplicitWaitFactory ───►│ step logs
  ├─ onTestSuccess/Failure┼─────────────────────┼───────────────────►│ pass()/fail() + screenshot
  ├─ @AfterMethod ───────►│ DriverManager.unload()                   │
  └─ onFinish(suite) ─────┴─────────────────────┴───────────────────►│ flushReport()
```

## 3. Thread confinement

`parallel="methods"` means TestNG invokes several `@Test` methods concurrently **on the same
class instance**. Anything held in an instance or static field is therefore shared.

The framework keeps exactly three things per thread, all in `ThreadLocal`:

| Holder | Content | Set by | Cleared by |
|---|---|---|---|
| `DriverManager` | the `WebDriver` session | `BaseTest.setUp` | `BaseTest.tearDown` |
| `ExtentLogger` | the `ExtentTest` report node | `TestNGListener.onTestStart` | `flushReport` |
| (implicit) | page objects | created inside the test method | garbage collected |

Page objects are created inside a test method and resolve the driver through
`DriverManager` at construction, so they are naturally confined to the creating thread.

Clearing matters as much as setting: TestNG runs on a pooled executor, so a thread-local
left in place is inherited by the next test on that thread.

## 4. Synchronisation policy

- **One entry point.** All waiting goes through `ExplicitWaitFactory`.
- **No implicit wait.** `DriverFactory.applyTimeouts` sets page-load and script ceilings
  only. An implicit wait would be added to every explicit wait, making a 20-second wait
  take 30 and masking which condition actually failed.
- **No `Thread.sleep`.** Verifiable with `grep -rn "Thread.sleep" src/`.
- **Intent, not mechanism.** A page object says `WaitStrategy.CLICKABLE`; it does not
  construct a `WebDriverWait`.
- **Bounded self-healing.** `BasePage.click` retries exactly once on an intercepted or
  stale element, after scrolling into view. One retry fixes the two mechanical causes;
  more than one would hide a real defect.

## 5. Configuration resolution

```
-Dbrowser=firefox                 (1) command line / Surefire systemPropertyVariables
     ↓ not set
BROWSER environment variable      (2) CI secret store and container env
     ↓ not set
config-local.properties           (3) developer overrides, git-ignored
     ↓ not set
config.properties                 (4) committed defaults
     ↓ not set
@DefaultValue in FrameworkConfig  (5) compile-time floor — the suite always runs
```

`ConfigurationManager.config()` returns a cached, typed instance, so parallel threads do not
re-read the files.

## 6. Reporting pipeline

`@FrameworkAnnotation` on a test method is read reflectively by `TestNGListener.onTestStart`
and mapped onto the report:

| Annotation member | Report destination |
|---|---|
| `testCaseId` | prefixed to the test name |
| `description` | test description |
| `author[]` | Author view |
| `category[]` | Category view |
| `requirement` | additional category, giving a requirement-grouped view |

Because the metadata lives on the method, the traceability matrix in
`TEST-CASE-CATALOG.md` is derivable from the source tree rather than maintained by hand.

## 7. Extension points

| To add | Change |
|---|---|
| A browser | One constant in `BrowserType`, one branch in `BrowserOptionsFactory` and `DriverFactory`. |
| A wait condition | One constant in `WaitStrategy`, one branch in `ExplicitWaitFactory`. |
| A cloud provider (BrowserStack, LambdaTest) | `runMode=remote` plus provider capabilities in `BrowserOptionsFactory`; no page or test changes. |
| An API precondition step | A new client under `utils`, called from `BaseTest` — seeding state over HTTP is faster and less brittle than driving the UI to set it up. |
| A new data source (database, CSV) | A reader beside `JsonUtils` / `ExcelUtils` and a provider in `TestDataProvider`. |
