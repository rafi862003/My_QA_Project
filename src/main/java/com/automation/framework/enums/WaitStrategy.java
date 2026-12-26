package com.automation.framework.enums;

/**
 * Declares which {@code ExpectedCondition} a page interaction should wait on.
 *
 * <p>Page objects express intent ({@code CLICKABLE}, {@code VISIBLE}) and
 * {@link com.automation.framework.waits.ExplicitWaitFactory} owns the implementation, so no page
 * object ever constructs a {@code WebDriverWait} or calls {@code Thread.sleep}.</p>
 */
public enum WaitStrategy {

    /** Wait until the element is present in the DOM and displayed. */
    VISIBLE,

    /** Wait until the element is visible and enabled. */
    CLICKABLE,

    /** Wait until the element is attached to the DOM, regardless of visibility. */
    PRESENCE,

    /** Wait until the element is no longer visible or detached from the DOM. */
    INVISIBLE,

    /** Wait until the element is selected (checkbox / radio / option). */
    SELECTED,

    /** No wait &mdash; use only for elements already proven to be stable. */
    NONE
}
