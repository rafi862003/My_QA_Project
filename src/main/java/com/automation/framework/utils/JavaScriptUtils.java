package com.automation.framework.utils;

import com.automation.framework.driver.DriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/**
 * Escape hatch for interactions the WebDriver protocol cannot express.
 *
 * <p>Used sparingly and deliberately: a JavaScript click bypasses the overlay and
 * enablement checks a real user is subject to, so it hides genuine defects. Prefer the
 * native interaction in {@code BasePage} and reach for this only for scrolling, reading
 * computed state, or working around a known application defect.</p>
 */
public final class JavaScriptUtils {

    private JavaScriptUtils() {
        throw new AssertionError("JavaScriptUtils must not be instantiated");
    }

    private static JavascriptExecutor executor() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }

    /**
     * Scrolls an element into the middle of the viewport, avoiding sticky headers
     * and footers that intercept clicks at the viewport edges.
     *
     * @param element element to bring into view
     */
    public static void scrollIntoView(final WebElement element) {
        executor().executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
    }

    /**
     * @param element element to click through the DOM API
     */
    public static void clickWithJavaScript(final WebElement element) {
        executor().executeScript("arguments[0].click();", element);
    }

    /**
     * Draws a temporary red outline around an element; useful when recording a failing
     * run for a defect report.
     *
     * @param element element to highlight
     */
    public static void highlight(final WebElement element) {
        executor().executeScript(
                "arguments[0].style.outline='3px solid #d93025'; arguments[0].style.outlineOffset='2px';",
                element);
    }

    /**
     * @return the page title as reported by the DOM, independent of driver caching
     */
    public static String getPageTitle() {
        return String.valueOf(executor().executeScript("return document.title;"));
    }

    /**
     * @param element element to inspect
     * @return {@code true} when the browser considers the element visible in the layout
     */
    public static boolean isRenderedInLayout(final WebElement element) {
        final Object result = executor().executeScript(
                "const r = arguments[0].getBoundingClientRect();"
                        + "return r.width > 0 && r.height > 0;", element);
        return Boolean.TRUE.equals(result);
    }

    /**
     * Scrolls to the bottom of the document, to trigger lazy-loaded content.
     */
    public static void scrollToBottom() {
        executor().executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }
}
