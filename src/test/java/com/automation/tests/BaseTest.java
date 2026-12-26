package com.automation.tests;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.driver.DriverFactory;
import com.automation.framework.driver.DriverManager;
import com.automation.framework.pages.LoginPage;
import com.automation.framework.pages.ProductsPage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.io.File;

/**
 * Lifecycle shared by every test class.
 *
 * <p>Design rules this class enforces:</p>
 * <ul>
 *   <li><b>One browser per test method.</b> {@code @BeforeMethod} creates the session and
 *       {@code @AfterMethod} quits it, so no test inherits cookies, local storage or a cart
 *       from the test before it. Tests stay independent and can run in any order.</li>
 *   <li><b>No driver field.</b> The session lives in {@link DriverManager}'s thread-local,
 *       never in an instance field, because TestNG reuses one class instance across parallel
 *       methods &mdash; a {@code protected WebDriver driver} field is the single most common
 *       cause of cross-talk in a parallel suite.</li>
 *   <li><b>{@code alwaysRun = true}</b> on both hooks, so configuration still runs when the
 *       suite is filtered down to a group.</li>
 * </ul>
 */
public abstract class BaseTest {

    private static final Logger LOG = LogManager.getLogger(BaseTest.class);

    /** Subclasses are instantiated by TestNG only. */
    protected BaseTest() {
        // intentionally empty
    }

    @BeforeSuite(alwaysRun = true)
    public void prepareOutputDirectories() {
        for (final String path : new String[]{FrameworkConstants.OUTPUT_PATH, FrameworkConstants.SCREENSHOT_PATH}) {
            final File directory = new File(path);
            if (!directory.exists() && !directory.mkdirs()) {
                LOG.warn("Could not create output directory {}", path);
            }
        }
    }

    /**
     * Creates the browser session for one test method.
     *
     * @param browser browser name supplied by the suite XML; falls back to configuration
     *                when the {@code <test>} block does not set it
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional final String browser) {
        final String resolvedBrowser = (browser == null || browser.isBlank())
                ? ConfigurationManager.config().browser()
                : browser;
        final WebDriver driver = DriverFactory.createDriver(resolvedBrowser);
        DriverManager.setDriver(driver);
    }

    /**
     * Quits the session. Runs even when the test failed or was skipped, so a failing
     * suite cannot leave orphaned browser processes on a build agent.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.unload();
    }

    /* ------------------------------------------------------------- fixtures */

    /**
     * Opens the application at its login screen.
     *
     * @return the login page object
     */
    protected LoginPage launchApplication() {
        return new LoginPage().open();
    }

    /**
     * Signs in as the configured standard user.
     *
     * <p>Authentication is a precondition for most journeys, not the subject of them, so it
     * is performed here through the UI once per test rather than re-asserted in every class.</p>
     *
     * @return the products page
     */
    protected ProductsPage loginAsStandardUser() {
        return launchApplication().loginAsStandardUser();
    }
}
