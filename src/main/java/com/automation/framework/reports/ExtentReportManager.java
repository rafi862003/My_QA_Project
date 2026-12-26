package com.automation.framework.reports;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.exceptions.ReportInitialisationException;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.aventstack.extentreports.reporter.configuration.ViewName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Owns the lifetime of the Extent report.
 *
 * <p>Exactly one {@link ExtentReports} instance exists per JVM; the per-test
 * {@link ExtentTest} nodes it hands out are tracked per thread by {@link ExtentLogger},
 * which is what keeps a parallel run's log lines attached to the right test.</p>
 *
 * <p>Lifecycle is driven by {@link com.automation.framework.listeners.TestNGListener}:
 * {@link #initReport()} on suite start, {@link #flushReport()} on suite finish.</p>
 */
public final class ExtentReportManager {

    private static final Logger LOG = LogManager.getLogger(ExtentReportManager.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private static ExtentReports extentReports;
    private static String reportFilePath;

    private ExtentReportManager() {
        throw new AssertionError("ExtentReportManager must not be instantiated");
    }

    /**
     * Creates the report and its output directory. Idempotent: a second call during the
     * same JVM is ignored so nested suites do not overwrite the first report.
     */
    public static synchronized void initReport() {
        if (extentReports != null) {
            return;
        }

        final File outputDirectory = new File(FrameworkConstants.OUTPUT_PATH);
        if (!outputDirectory.exists() && !outputDirectory.mkdirs()) {
            LOG.warn("Could not create report directory at {}", outputDirectory.getAbsolutePath());
        }

        reportFilePath = FrameworkConstants.OUTPUT_PATH + "/" + FrameworkConstants.EXTENT_REPORT_NAME;

        final ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle("UI Automation Execution Report");
        sparkReporter.config().setReportName("Selenium Automation Framework");
        sparkReporter.config().setTimeStampFormat("dd-MM-yyyy HH:mm:ss");
        sparkReporter.config().setEncoding("utf-8");
        sparkReporter.viewConfigurer()
                .viewOrder()
                .as(new ViewName[]{
                        ViewName.DASHBOARD,
                        ViewName.TEST,
                        ViewName.CATEGORY,
                        ViewName.AUTHOR,
                        ViewName.EXCEPTION})
                .apply();

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        attachEnvironmentDetails();

        LOG.info("Extent report initialised at {}", reportFilePath);
    }

    /**
     * Writes everything buffered to disk. Must run after the last test, or the report
     * is written but empty.
     */
    public static synchronized void flushReport() {
        if (extentReports == null) {
            return;
        }
        try {
            extentReports.flush();
        } catch (final RuntimeException ex) {
            // A report that cannot be written is a harness fault, not a test failure:
            // fail loudly rather than finish a green build with no evidence behind it.
            throw new ReportInitialisationException(
                    "Failed to write the Extent report to " + reportFilePath, ex);
        } finally {
            ExtentLogger.unload();
        }
        LOG.info("Extent report flushed: {}", reportFilePath);
    }

    /**
     * Creates a report node for one test and binds it to the calling thread.
     *
     * @param testName    display name of the test
     * @param description business description shown under the name
     * @return the created node
     */
    public static synchronized ExtentTest createTest(final String testName, final String description) {
        final ExtentTest test = extentReports.createTest(testName, description);
        ExtentLogger.setTest(test);
        return test;
    }

    /**
     * @return absolute path of the generated report, for CI log output
     */
    public static String getReportFilePath() {
        return reportFilePath;
    }

    private static void attachEnvironmentDetails() {
        extentReports.setSystemInfo("Application URL", ConfigurationManager.config().baseUrl());
        extentReports.setSystemInfo("Browser", ConfigurationManager.config().browser());
        extentReports.setSystemInfo("Run Mode", ConfigurationManager.config().runMode());
        extentReports.setSystemInfo("Headless", String.valueOf(ConfigurationManager.config().headless()));
        extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("Executed By", System.getProperty("user.name"));
        extentReports.setSystemInfo("Executed At", LocalDateTime.now().format(TIMESTAMP));
    }
}
