package com.automation.framework.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Deterministic date handling for test data and report labels.
 *
 * <p>All formatters are explicit about {@link Locale} so a build agent's locale cannot
 * change the generated data &mdash; a classic source of tests that pass in one region and
 * fail in another.</p>
 */
public final class DateTimeUtils {

    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ROOT);
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ROOT);
    public static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT);

    private DateTimeUtils() {
        throw new AssertionError("DateTimeUtils must not be instantiated");
    }

    /**
     * @return today's date as {@code yyyy-MM-dd}
     */
    public static String today() {
        return LocalDate.now().format(ISO_DATE);
    }

    /**
     * @param days offset in days; negative for the past
     * @return the shifted date as {@code yyyy-MM-dd}
     */
    public static String daysFromToday(final int days) {
        return LocalDate.now().plusDays(days).format(ISO_DATE);
    }

    /**
     * @return a timestamp suitable for file names and unique test data
     */
    public static String timestamp() {
        return LocalDateTime.now().format(TIMESTAMP);
    }

    /**
     * Builds a value unique within a run, for fields the application rejects as duplicates.
     *
     * @param prefix human-readable prefix, e.g. {@code "ORD"}
     * @return the prefix joined to a timestamp
     */
    public static String uniqueValue(final String prefix) {
        return prefix + "-" + timestamp();
    }
}
