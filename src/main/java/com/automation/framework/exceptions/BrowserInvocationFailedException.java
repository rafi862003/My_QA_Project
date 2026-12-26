package com.automation.framework.exceptions;

import java.io.Serial;

/**
 * Raised when a browser session cannot be created: unsupported browser name,
 * an unreachable Grid hub, or a driver that failed to start.
 */
public class BrowserInvocationFailedException extends FrameworkException {

    @Serial
    private static final long serialVersionUID = 1L;

    public BrowserInvocationFailedException(final String message) {
        super(message);
    }

    public BrowserInvocationFailedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
