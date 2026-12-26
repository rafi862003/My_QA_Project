package com.automation.framework.driver;

import com.automation.framework.exceptions.DriverNotInitialisedException;
import org.openqa.selenium.WebDriver;

/**
 * Thread-confined holder for the active {@link WebDriver}.
 *
 * <p>Every test thread owns exactly one driver. Holding it in a {@link ThreadLocal}
 * rather than a field on a shared base class is what makes {@code parallel="methods"}
 * safe: no page object, utility or listener can reach another thread's session.</p>
 *
 * <p>Contract: {@link #setDriver(WebDriver)} is called once per test method by
 * {@code BaseTest}, and {@link #unload()} is called in the matching teardown. Failing to
 * unload leaks the thread-local entry and, in a pooled executor, the browser session.</p>
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverManager() {
        throw new AssertionError("DriverManager must not be instantiated");
    }

    /**
     * @return the driver bound to the calling thread
     * @throws DriverNotInitialisedException if no driver has been set for this thread
     */
    public static WebDriver getDriver() {
        final WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new DriverNotInitialisedException(
                    "No WebDriver bound to thread '" + Thread.currentThread().getName()
                            + "'. Ensure the test extends BaseTest and that setUp() completed.");
        }
        return driver;
    }

    /**
     * Binds a driver to the calling thread.
     *
     * @param driver freshly created session; must not be {@code null}
     */
    public static void setDriver(final WebDriver driver) {
        if (driver == null) {
            throw new DriverNotInitialisedException("Refusing to bind a null WebDriver to the current thread");
        }
        DRIVER_THREAD_LOCAL.set(driver);
    }

    /**
     * @return {@code true} when the calling thread currently holds a driver
     */
    public static boolean isDriverInitialised() {
        return DRIVER_THREAD_LOCAL.get() != null;
    }

    /**
     * Quits the session and removes the thread-local entry. Safe to call twice.
     */
    public static void unload() {
        final WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            driver.quit();
        }
        DRIVER_THREAD_LOCAL.remove();
    }
}
