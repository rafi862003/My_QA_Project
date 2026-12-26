package com.automation.framework.exceptions;

import java.io.Serial;

/**
 * Raised when framework code asks for the current thread's WebDriver before
 * {@code DriverManager.setDriver(..)} has run, or after it has been cleared.
 */
public class DriverNotInitialisedException extends FrameworkException {

    @Serial
    private static final long serialVersionUID = 1L;

    public DriverNotInitialisedException(final String message) {
        super(message);
    }
}
