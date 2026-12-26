package com.automation.framework.enums;

/**
 * Where the browser session is created.
 *
 * <ul>
 *   <li>{@link #LOCAL} &mdash; driver binary resolved by Selenium Manager on the executing machine.</li>
 *   <li>{@link #REMOTE} &mdash; session requested from a Selenium Grid / cloud provider hub URL.</li>
 * </ul>
 */
public enum RunMode {

    LOCAL,
    REMOTE;

    public static RunMode from(final String value) {
        return REMOTE.name().equalsIgnoreCase(String.valueOf(value).trim()) ? REMOTE : LOCAL;
    }
}
