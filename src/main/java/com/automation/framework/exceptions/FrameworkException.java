package com.automation.framework.exceptions;

import java.io.Serial;

/**
 * Base type for every fault raised by the framework itself.
 *
 * <p>Unchecked by design: a framework fault (missing driver, bad configuration,
 * unreadable test data) is a defect in the harness, not a condition a test is
 * expected to handle, so it must fail the test immediately and loudly.</p>
 */
public class FrameworkException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public FrameworkException(final String message) {
        super(message);
    }

    public FrameworkException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
