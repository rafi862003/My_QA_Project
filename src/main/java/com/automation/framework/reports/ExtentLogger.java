package com.automation.framework.reports;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.utils.ScreenshotUtils;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;

import java.util.Optional;

/**
 * Thread-safe bridge between test code and the Extent report.
 *
 * <p>Page objects and tests call {@code ExtentLogger.info(..)} without knowing which
 * report node they belong to; the node is resolved from the calling thread. All methods
 * are no-ops when no node is bound, so framework classes can log freely even when a report
 * is not in play (for example during a plain {@code mvn test -Dtest=...} debug run).</p>
 */
public final class ExtentLogger {

    private static final ThreadLocal<ExtentTest> TEST_THREAD_LOCAL = new ThreadLocal<>();

    private ExtentLogger() {
        throw new AssertionError("ExtentLogger must not be instantiated");
    }

    static void setTest(final ExtentTest test) {
        TEST_THREAD_LOCAL.set(test);
    }

    static void unload() {
        TEST_THREAD_LOCAL.remove();
    }

    /**
     * @return the report node bound to this thread, if any
     */
    public static Optional<ExtentTest> currentTest() {
        return Optional.ofNullable(TEST_THREAD_LOCAL.get());
    }

    public static void info(final String message) {
        currentTest().ifPresent(test -> test.log(Status.INFO, message));
    }

    public static void warn(final String message) {
        currentTest().ifPresent(test -> test.log(Status.WARNING, message));
    }

    public static void skip(final String message) {
        currentTest().ifPresent(test -> test.log(Status.SKIP, message));
    }

    /**
     * Logs a passing step, attaching a screenshot only when
     * {@code screenshotOnPass} is enabled (it roughly doubles report size).
     */
    public static void pass(final String message) {
        currentTest().ifPresent(test -> {
            if (ConfigurationManager.config().screenshotOnPass()) {
                test.log(Status.PASS, message, screenshot());
            } else {
                test.log(Status.PASS, message);
            }
        });
    }

    /**
     * Logs a failing step with a screenshot of the browser at the moment of failure.
     */
    public static void fail(final String message) {
        currentTest().ifPresent(test -> {
            if (ConfigurationManager.config().screenshotOnFailure()) {
                test.log(Status.FAIL, message, screenshot());
            } else {
                test.log(Status.FAIL, message);
            }
        });
    }

    /**
     * Logs the throwable that failed the test, preserving the stack trace in the report.
     */
    public static void fail(final Throwable throwable) {
        currentTest().ifPresent(test -> test.log(Status.FAIL, throwable));
    }

    private static com.aventstack.extentreports.model.Media screenshot() {
        return MediaEntityBuilder
                .createScreenCaptureFromBase64String(ScreenshotUtils.captureAsBase64())
                .build();
    }
}
