package com.automation.framework.listeners;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Re-runs a failed test a bounded number of times.
 *
 * <p>Retries exist to contain genuine environment flakiness (a Grid node dropping a
 * session, a CDN hiccup), not to mask product defects. The ceiling is therefore low
 * ({@link FrameworkConstants#MAX_RETRY_COUNT}), retries can be switched off entirely via
 * {@code retryFailedTests=false}, and every retry is logged so a test that only ever passes
 * on the second attempt is visible rather than hidden.</p>
 *
 * <p>TestNG instantiates one analyzer per test method, so the counter needs no static
 * state; it is atomic because a data-driven method can be retried from several threads.</p>
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);

    private final AtomicInteger attempts = new AtomicInteger(0);

    @Override
    public boolean retry(final ITestResult result) {
        if (!ConfigurationManager.config().retryFailedTests()) {
            return false;
        }
        if (attempts.get() >= FrameworkConstants.MAX_RETRY_COUNT) {
            return false;
        }
        final int attempt = attempts.incrementAndGet();
        LOG.warn("Retrying [{}] - attempt {} of {}. Previous failure: {}",
                result.getMethod().getMethodName(),
                attempt,
                FrameworkConstants.MAX_RETRY_COUNT,
                result.getThrowable() == null ? "unknown" : result.getThrowable().getMessage());
        return true;
    }
}
