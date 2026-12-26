package com.automation.framework.enums;

/**
 * Functional classification of a test, surfaced as an Extent report category
 * and mirrored by the TestNG {@code groups} attribute.
 */
public enum CategoryType {
    SMOKE,
    SANITY,
    REGRESSION,
    E2E,
    NEGATIVE,
    SECURITY,
    DATA_DRIVEN
}
