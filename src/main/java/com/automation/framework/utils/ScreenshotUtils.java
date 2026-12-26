package com.automation.framework.utils;

import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.driver.DriverManager;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures browser screenshots for the report and for the CI artefact directory.
 *
 * <p>Capture never throws: a screenshot is diagnostic output, and losing it must not
 * replace the real assertion failure with a {@code WebDriverException} in the report.</p>
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter FILE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ScreenshotUtils() {
        throw new AssertionError("ScreenshotUtils must not be instantiated");
    }

    /**
     * @return the current viewport as a Base64 string for embedding in the report,
     *         or an empty string when capture is impossible
     */
    public static String captureAsBase64() {
        if (!DriverManager.isDriverInitialised()) {
            return "";
        }
        try {
            return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BASE64);
        } catch (final RuntimeException ex) {
            LOG.warn("Screenshot capture failed: {}", ex.getMessage());
            return "";
        }
    }

    /**
     * Writes a PNG to the report's screenshot directory.
     *
     * @param testName name used in the file name; sanitised for the filesystem
     * @return absolute path of the saved file, or an empty string on failure
     */
    public static String captureToFile(final String testName) {
        if (!DriverManager.isDriverInitialised()) {
            return "";
        }
        final WebDriver driver = DriverManager.getDriver();
        final String fileName = sanitise(testName) + "-"
                + LocalDateTime.now().format(FILE_TIMESTAMP) + ".png";
        final File destination = new File(FrameworkConstants.SCREENSHOT_PATH, fileName);
        try {
            final File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(source, destination);
            LOG.info("Screenshot saved: {}", destination.getAbsolutePath());
            return destination.getAbsolutePath();
        } catch (final IOException | RuntimeException ex) {
            LOG.warn("Could not save screenshot for [{}]: {}", testName, ex.getMessage());
            return "";
        }
    }

    private static String sanitise(final String value) {
        return value == null || value.isBlank()
                ? "screenshot"
                : value.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
