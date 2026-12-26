package com.automation.framework.driver;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.config.FrameworkConfig;
import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.enums.BrowserType;
import com.automation.framework.enums.RunMode;
import com.automation.framework.exceptions.BrowserInvocationFailedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

/**
 * Creates and configures browser sessions.
 *
 * <p>The factory is the only place in the framework that calls a {@code WebDriver}
 * constructor. Tests ask {@code BaseTest} for a session; {@code BaseTest} asks this
 * factory; nothing else instantiates a driver.</p>
 *
 * <p>Driver binaries are resolved by Selenium Manager, bundled with Selenium since 4.6,
 * so the repository carries no checked-in {@code chromedriver} and CI needs no
 * driver-download step.</p>
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
        throw new AssertionError("DriverFactory must not be instantiated");
    }

    /**
     * Creates a session using the browser from configuration.
     *
     * @return a configured, ready-to-use driver
     */
    public static WebDriver createDriver() {
        return createDriver(ConfigurationManager.config().browser());
    }

    /**
     * Creates a session for an explicitly named browser. Suite XML files pass the
     * browser per {@code <test>} block to drive cross-browser execution.
     *
     * @param browserName browser name, e.g. {@code "chrome"}; case insensitive
     * @return a configured, ready-to-use driver
     */
    public static WebDriver createDriver(final String browserName) {
        final FrameworkConfig config = ConfigurationManager.config();
        final BrowserType browserType = BrowserType.from(browserName);
        final RunMode runMode = RunMode.from(config.runMode());

        LOG.info("Creating [{}] session in [{}] mode (headless={})",
                browserType, runMode, config.headless());

        final WebDriver driver = switch (runMode) {
            case LOCAL -> createLocalDriver(browserType);
            case REMOTE -> createRemoteDriver(browserType, config.gridUrl());
        };

        applyTimeouts(driver);
        if (!config.headless()) {
            driver.manage().window().maximize();
        }
        LOG.info("Session created: {}", sessionIdOf(driver));
        return driver;
    }

    private static WebDriver createLocalDriver(final BrowserType browserType) {
        final MutableCapabilities options = BrowserOptionsFactory.getOptions(browserType);
        try {
            return switch (browserType) {
                case CHROME -> new ChromeDriver((ChromeOptions) options);
                case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
                case EDGE -> new EdgeDriver((EdgeOptions) options);
                case SAFARI -> new SafariDriver((SafariOptions) options);
            };
        } catch (final RuntimeException ex) {
            throw new BrowserInvocationFailedException(
                    "Failed to start a local [" + browserType + "] session", ex);
        }
    }

    private static WebDriver createRemoteDriver(final BrowserType browserType, final String gridUrl) {
        try {
            final URL hubUrl = URI.create(gridUrl).toURL();
            return new RemoteWebDriver(hubUrl, BrowserOptionsFactory.getOptions(browserType));
        } catch (final MalformedURLException ex) {
            throw new BrowserInvocationFailedException("Malformed Grid hub URL: " + gridUrl, ex);
        } catch (final RuntimeException ex) {
            throw new BrowserInvocationFailedException(
                    "Grid at [" + gridUrl + "] refused a [" + browserType + "] session", ex);
        }
    }

    /**
     * Applies page-load and script ceilings. No implicit wait is set: mixing implicit
     * and explicit waits makes every {@code WebDriverWait} unpredictable, so the framework
     * uses explicit waits exclusively.
     */
    private static void applyTimeouts(final WebDriver driver) {
        driver.manage().timeouts().pageLoadTimeout(FrameworkConstants.PAGE_LOAD_TIMEOUT);
        driver.manage().timeouts().scriptTimeout(FrameworkConstants.SCRIPT_TIMEOUT);
    }

    private static String sessionIdOf(final WebDriver driver) {
        return driver instanceof RemoteWebDriver remote
                ? String.valueOf(remote.getSessionId())
                : "local-session";
    }
}
