package com.automation.framework.waits;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.driver.DriverManager;
import com.automation.framework.enums.WaitStrategy;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * The framework's only synchronisation point.
 *
 * <p>Centralising waits here enforces two rules that keep a suite stable at scale:
 * no {@code Thread.sleep} anywhere in the codebase, and no implicit wait configured on
 * the driver (which would silently inflate every explicit wait).</p>
 */
public final class ExplicitWaitFactory {

    private ExplicitWaitFactory() {
        throw new AssertionError("ExplicitWaitFactory must not be instantiated");
    }

    /**
     * Resolves a locator into an element under the requested condition.
     *
     * @param locator  element locator
     * @param strategy condition to satisfy before returning
     * @return the located element, or {@code null} for {@link WaitStrategy#INVISIBLE}
     */
    public static WebElement performExplicitWait(final By locator, final WaitStrategy strategy) {
        final WebDriverWait wait = newWait();
        return switch (strategy) {
            case VISIBLE -> wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            case CLICKABLE -> wait.until(ExpectedConditions.elementToBeClickable(locator));
            case PRESENCE -> wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            case SELECTED -> {
                wait.until(ExpectedConditions.elementToBeSelected(locator));
                yield DriverManager.getDriver().findElement(locator);
            }
            case INVISIBLE -> {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
                yield null;
            }
            case NONE -> DriverManager.getDriver().findElement(locator);
        };
    }

    /**
     * Applies a condition to an element already resolved by {@code PageFactory}.
     *
     * @param element  proxied or concrete element
     * @param strategy condition to satisfy before returning
     * @return the same element once the condition holds
     */
    public static WebElement performExplicitWait(final WebElement element, final WaitStrategy strategy) {
        final WebDriverWait wait = newWait();
        return switch (strategy) {
            case VISIBLE -> wait.until(ExpectedConditions.visibilityOf(element));
            case CLICKABLE -> wait.until(ExpectedConditions.elementToBeClickable(element));
            case SELECTED -> {
                wait.until(ExpectedConditions.elementToBeSelected(element));
                yield element;
            }
            case INVISIBLE -> {
                wait.until(ExpectedConditions.invisibilityOf(element));
                yield element;
            }
            case PRESENCE, NONE -> element;
        };
    }

    /**
     * Waits for at least one element to be present and returns all matches.
     * Returns an empty list instead of throwing when nothing appears, so callers can
     * assert on "no results" without catching a timeout.
     *
     * @param locator element locator
     * @return matching elements, possibly empty
     */
    public static List<WebElement> waitForElements(final By locator) {
        try {
            return newWait().until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        } catch (final org.openqa.selenium.TimeoutException ex) {
            return List.of();
        }
    }

    /**
     * Waits for the document to finish loading and for jQuery, when present, to go idle.
     * Guards navigation that triggers asynchronous rendering.
     */
    public static void waitForPageLoad() {
        newWait().until(driver -> {
            final Object state = ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("return document.readyState");
            final Object jQueryIdle = ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("return (window.jQuery === undefined) || (jQuery.active === 0)");
            return "complete".equals(state) && Boolean.TRUE.equals(jQueryIdle);
        });
    }

    /**
     * A fluent wait that tolerates elements being re-rendered mid-poll &mdash; the usual
     * cause of {@code StaleElementReferenceException} on single-page applications.
     *
     * @param condition condition to evaluate
     * @param <T>       condition result type
     * @return the condition's result
     */
    public static <T> T waitFluently(final Function<WebDriver, T> condition) {
        final FluentWait<WebDriver> wait = new FluentWait<>(DriverManager.getDriver())
                .withTimeout(configuredTimeout())
                .pollingEvery(FrameworkConstants.POLLING_INTERVAL)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return wait.until(condition);
    }

    private static WebDriverWait newWait() {
        return new WebDriverWait(DriverManager.getDriver(), configuredTimeout());
    }

    private static Duration configuredTimeout() {
        final int seconds = ConfigurationManager.config().explicitWaitSeconds();
        return seconds > 0 ? Duration.ofSeconds(seconds) : FrameworkConstants.EXPLICIT_WAIT_TIMEOUT;
    }
}
