package com.automation.framework.driver;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.config.FrameworkConfig;
import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.enums.BrowserType;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.safari.SafariOptions;

import java.util.List;

/**
 * Builds the browser capabilities used for both local and Grid sessions.
 *
 * <p>Options are built in one place so a local run and a Grid run are configured
 * identically; a defect that reproduces in CI then reproduces locally.</p>
 */
public final class BrowserOptionsFactory {

    private BrowserOptionsFactory() {
        throw new AssertionError("BrowserOptionsFactory must not be instantiated");
    }

    /**
     * @param browserType browser to configure
     * @return capabilities ready to hand to a local driver or a {@code RemoteWebDriver}
     */
    public static MutableCapabilities getOptions(final BrowserType browserType) {
        final FrameworkConfig config = ConfigurationManager.config();
        final String windowSizeArgument = "--window-size=" + config.windowWidth() + "," + config.windowHeight();

        return switch (browserType) {
            case CHROME -> chromeOptions(config, windowSizeArgument);
            case EDGE -> edgeOptions(config, windowSizeArgument);
            case FIREFOX -> firefoxOptions(config);
            case SAFARI -> safariOptions();
        };
    }

    private static ChromeOptions chromeOptions(final FrameworkConfig config, final String windowSizeArgument) {
        final ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--remote-allow-origins=*",
                "--disable-notifications",
                "--disable-popup-blocking",
                "--disable-infobars",
                "--disable-dev-shm-usage",   // containers: avoid the 64 MB /dev/shm default
                "--no-sandbox",
                windowSizeArgument);
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        // Chrome's password-leak bubble steals focus and breaks form submission in CI.
        options.setExperimentalOption("prefs", java.util.Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false));
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        applyCommonCapabilities(options);
        return options;
    }

    private static EdgeOptions edgeOptions(final FrameworkConfig config, final String windowSizeArgument) {
        final EdgeOptions options = new EdgeOptions();
        options.addArguments(
                "--disable-notifications",
                "--disable-dev-shm-usage",
                "--no-sandbox",
                windowSizeArgument);
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        applyCommonCapabilities(options);
        return options;
    }

    private static FirefoxOptions firefoxOptions(final FrameworkConfig config) {
        final FirefoxOptions options = new FirefoxOptions();
        if (config.headless()) {
            options.addArguments("-headless");
        }
        options.addArguments("-width", String.valueOf(config.windowWidth()));
        options.addArguments("-height", String.valueOf(config.windowHeight()));
        options.addPreference("dom.webnotifications.enabled", false);
        options.addPreference("signon.rememberSignons", false);
        applyCommonCapabilities(options);
        return options;
    }

    private static SafariOptions safariOptions() {
        // Safari supports neither headless mode nor arbitrary CLI arguments.
        final SafariOptions options = new SafariOptions();
        applyCommonCapabilities(options);
        return options;
    }

    /**
     * Capabilities that must hold for every browser: do not block on sub-resources
     * that never finish loading, and never let a stray alert silently abort a test.
     */
    private static void applyCommonCapabilities(final MutableCapabilities options) {
        options.setCapability(CapabilityType.PAGE_LOAD_STRATEGY, PageLoadStrategy.NORMAL);
        options.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.IGNORE);
        options.setCapability(CapabilityType.ACCEPT_INSECURE_CERTS, true);
        options.setCapability("se:recordVideo", false);
        options.setCapability("se:timeout.pageLoad", FrameworkConstants.PAGE_LOAD_TIMEOUT.toMillis());
    }
}
