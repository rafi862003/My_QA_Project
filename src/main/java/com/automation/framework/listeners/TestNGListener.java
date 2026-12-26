package com.automation.framework.listeners;

import com.automation.framework.annotations.FrameworkAnnotation;
import com.automation.framework.enums.AuthorType;
import com.automation.framework.enums.CategoryType;
import com.automation.framework.reports.ExtentLogger;
import com.automation.framework.reports.ExtentReportManager;
import com.aventstack.extentreports.ExtentTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Binds TestNG's execution lifecycle to the Extent report and the log.
 *
 * <p>Registered once in each suite XML, so tests themselves contain no reporting
 * code: a test method asserts, and the listener records.</p>
 *
 * <p>Metadata comes from {@link FrameworkAnnotation} on the test method, read
 * reflectively here, which is what populates the report's Author and Category views and
 * the traceability matrix.</p>
 */
public class TestNGListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(TestNGListener.class);

    /* ------------------------------------------------------------ suite level */

    @Override
    public void onStart(final ISuite suite) {
        LOG.info("================ SUITE START: {} ================", suite.getName());
        ExtentReportManager.initReport();
    }

    @Override
    public void onFinish(final ISuite suite) {
        ExtentReportManager.flushReport();
        LOG.info("================ SUITE FINISH: {} ================", suite.getName());
        LOG.info("Report available at: {}", ExtentReportManager.getReportFilePath());
    }

    /* ------------------------------------------------------------- test level */

    @Override
    public void onStart(final ITestContext context) {
        LOG.info("---- <test> block start: {} (browser={}) ----",
                context.getName(), context.getCurrentXmlTest().getParameter("browser"));
    }

    @Override
    public void onFinish(final ITestContext context) {
        LOG.info("---- <test> block finish: {} | passed={} failed={} skipped={} ----",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    /* ------------------------------------------------------------ method level */

    @Override
    public void onTestStart(final ITestResult result) {
        final FrameworkAnnotation metadata = metadataOf(result);
        final String testName = displayNameOf(result, metadata);

        final ExtentTest test = ExtentReportManager.createTest(testName, descriptionOf(result, metadata));

        if (metadata != null) {
            test.assignAuthor(Arrays.stream(metadata.author()).map(AuthorType::name).toArray(String[]::new));
            test.assignCategory(Arrays.stream(metadata.category()).map(CategoryType::name).toArray(String[]::new));
            if (!metadata.requirement().isBlank()) {
                test.assignCategory(metadata.requirement());
            }
        }

        LOG.info(">>> START {} {}", testName, parametersOf(result));
        ExtentLogger.info("Test started on thread [" + Thread.currentThread().getName() + "]");
    }

    @Override
    public void onTestSuccess(final ITestResult result) {
        ExtentLogger.pass(displayNameOf(result, metadataOf(result)) + " passed in " + durationOf(result));
        LOG.info("<<< PASS  {} ({})", result.getMethod().getMethodName(), durationOf(result));
    }

    @Override
    public void onTestFailure(final ITestResult result) {
        final String name = displayNameOf(result, metadataOf(result));
        ExtentLogger.fail(name + " failed after " + durationOf(result));
        if (result.getThrowable() != null) {
            ExtentLogger.fail(result.getThrowable());
        }
        LOG.error("<<< FAIL  {} ({})", result.getMethod().getMethodName(), durationOf(result),
                result.getThrowable());
    }

    @Override
    public void onTestSkipped(final ITestResult result) {
        final String reason = result.getThrowable() == null
                ? "dependency failed or test was excluded"
                : result.getThrowable().getMessage();
        ExtentLogger.skip("Skipped: " + reason);
        LOG.warn("<<< SKIP  {} - {}", result.getMethod().getMethodName(), reason);
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(final ITestResult result) {
        ExtentLogger.warn("Failed but within the configured success percentage");
        LOG.warn("<<< PARTIAL {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailedWithTimeout(final ITestResult result) {
        ExtentLogger.fail("Test exceeded its configured timeout");
        onTestFailure(result);
    }

    /* ----------------------------------------------------------------- helpers */

    private static FrameworkAnnotation metadataOf(final ITestResult result) {
        final Method method = result.getMethod().getConstructorOrMethod().getMethod();
        return method == null ? null : method.getAnnotation(FrameworkAnnotation.class);
    }

    private static String displayNameOf(final ITestResult result, final FrameworkAnnotation metadata) {
        final String methodName = result.getMethod().getMethodName();
        if (metadata == null || metadata.testCaseId().isBlank()) {
            return methodName;
        }
        return metadata.testCaseId() + " | " + methodName;
    }

    private static String descriptionOf(final ITestResult result, final FrameworkAnnotation metadata) {
        if (metadata != null && !metadata.description().isBlank()) {
            return metadata.description();
        }
        final String testNgDescription = result.getMethod().getDescription();
        return testNgDescription == null ? "" : testNgDescription;
    }

    private static String parametersOf(final ITestResult result) {
        final Object[] parameters = result.getParameters();
        if (parameters == null || parameters.length == 0) {
            return "";
        }
        return "with data " + Arrays.stream(parameters)
                .map(String::valueOf)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    private static String durationOf(final ITestResult result) {
        return Duration.ofMillis(result.getEndMillis() - result.getStartMillis()).toMillis() + " ms";
    }
}
