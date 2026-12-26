package com.automation.framework.enums;

import com.automation.framework.exceptions.BrowserInvocationFailedException;

import java.util.Arrays;
import java.util.Locale;

/**
 * Browsers supported by {@link com.automation.framework.driver.DriverFactory}.
 */
public enum BrowserType {

    CHROME("chrome"),
    FIREFOX("firefox"),
    EDGE("edge"),
    SAFARI("safari");

    private final String browserName;

    BrowserType(final String browserName) {
        this.browserName = browserName;
    }

    public String getBrowserName() {
        return browserName;
    }

    /**
     * Resolves a configured browser string to its enum constant.
     *
     * @param value value read from configuration, e.g. {@code "chrome"}; case insensitive
     * @return matching constant
     * @throws BrowserInvocationFailedException when the value maps to no supported browser
     */
    public static BrowserType from(final String value) {
        return Arrays.stream(values())
                .filter(type -> type.browserName.equalsIgnoreCase(String.valueOf(value).trim()))
                .findFirst()
                .orElseThrow(() -> new BrowserInvocationFailedException(
                        String.format(Locale.ROOT,
                                "Unsupported browser '%s'. Supported values: %s",
                                value, Arrays.toString(values()))));
    }
}
