package com.automation.framework.exceptions;

import java.io.Serial;

/**
 * Raised when a test-data source is missing, unreadable, or does not contain the
 * requested key / sheet / row.
 */
public class InvalidTestDataException extends FrameworkException {

    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidTestDataException(final String message) {
        super(message);
    }

    public InvalidTestDataException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
