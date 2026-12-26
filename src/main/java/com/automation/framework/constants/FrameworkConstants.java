package com.automation.framework.constants;

import java.time.Duration;

/**
 * Immutable, framework-wide constants.
 *
 * <p>Values that change per environment or per run belong in
 * {@code config.properties} and are read through
 * {@link com.automation.framework.config.ConfigurationManager}. Only values that are
 * structural to the framework itself (paths, timeouts, retry counts) live here.</p>
 */
public final class FrameworkConstants {

    private FrameworkConstants() {
        throw new AssertionError("FrameworkConstants is a constants holder and must not be instantiated");
    }

    /* ------------------------------------------------------------------ paths */

    public static final String PROJECT_ROOT = System.getProperty("user.dir");
    public static final String RESOURCES_PATH = PROJECT_ROOT + "/src/test/resources";
    public static final String CONFIG_FILE_PATH = RESOURCES_PATH + "/config/config.properties";
    public static final String TEST_DATA_PATH = RESOURCES_PATH + "/testdata";
    public static final String JSON_TEST_DATA_PATH = TEST_DATA_PATH + "/test-data.json";
    public static final String EXCEL_TEST_DATA_PATH = TEST_DATA_PATH + "/test-data.xlsx";

    public static final String OUTPUT_PATH = PROJECT_ROOT + "/reports";
    public static final String SCREENSHOT_PATH = OUTPUT_PATH + "/screenshots";
    public static final String EXTENT_REPORT_NAME = "ExecutionReport.html";

    /* --------------------------------------------------------------- timeouts */

    /** Default ceiling for every explicit wait. */
    public static final Duration EXPLICIT_WAIT_TIMEOUT = Duration.ofSeconds(20);

    /** Polling interval used by fluent waits. */
    public static final Duration POLLING_INTERVAL = Duration.ofMillis(500);

    /** Page load ceiling applied through WebDriver timeouts. */
    public static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(45);

    /** Script execution ceiling applied through WebDriver timeouts. */
    public static final Duration SCRIPT_TIMEOUT = Duration.ofSeconds(30);

    /* ---------------------------------------------------------------- retries */

    /** Maximum number of re-executions for a failed test (flake containment only). */
    public static final int MAX_RETRY_COUNT = 1;

    /* ------------------------------------------------------------ excel sheets */

    public static final String DEFAULT_EXCEL_SHEET = "TestData";
}
