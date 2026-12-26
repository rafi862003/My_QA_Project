package com.automation.framework.exceptions;

import java.io.Serial;

/**
 * Raised when the Extent report cannot be created or flushed.
 */
public class ReportInitialisationException extends FrameworkException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ReportInitialisationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
