package com.automation.framework.pages;

import com.automation.framework.config.ConfigurationManager;
import com.automation.framework.driver.DriverManager;
import com.automation.framework.enums.WaitStrategy;
import com.automation.framework.reports.ExtentLogger;
import com.automation.framework.utils.JavaScriptUtils;
import com.automation.framework.waits.ExplicitWaitFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Base class for every page object.
 *
 * <p>Holds the instrumented interaction primitives: each one synchronises through
 * {@link ExplicitWaitFactory}, writes a human-readable step to the Extent report, and
 * converts the raw Selenium failure into a message that names the element. A page object
 * subclass therefore contains locators and business methods only &mdash; no waits, no
 * logging, no exception handling.</p>
 *
 * <p>Every interaction takes an {@code elementName}. That one parameter is the difference
 * between a report that reads "ElementClickInterceptedException at line 84" and one that reads
 * "Could not click [Checkout button] - another element intercepted the click".</p>
 */
public abstract class BasePage {

    private static final Logger LOG = LogManager.getLogger(BasePage.class);

    /** Driver for the calling thread; resolved once per page-object instance. */
    protected final WebDriver driver;

    /**
     * Initialises {@code @FindBy} fields on the concrete page object.
     *
     * <p>{@code PageFactory} proxies are lazily resolved, which is why every interaction
     * below still applies an explicit wait: the proxy guarantees a lookup, not readiness.</p>
     */
    protected BasePage() {
        this.driver = DriverManager.getDriver();
        PageFactory.initElements(this.driver, this);
    }

    /* ------------------------------------------------------------- navigation */

    /**
     * Opens a path relative to the configured base URL.
     *
     * @param relativePath path beginning with {@code /}, or an empty string for the root
     */
    protected void navigateTo(final String relativePath) {
        final String url = ConfigurationManager.config().baseUrl() + relativePath;
        LOG.info("Navigating to {}", url);
        driver.get(url);
        ExplicitWaitFactory.waitForPageLoad();
        ExtentLogger.info("Navigated to <code>" + url + "</code>");
    }

    /**
     * @return the current page title
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * @return the current browser URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /* ------------------------------------------------------------ interactions */

    /**
     * Clicks an element once it is clickable.
     *
     * <p>A click intercepted by a sticky header or overlay is retried once after
     * scrolling the element to the centre of the viewport &mdash; the overwhelmingly common
     * cause, and one that a user would not hit because the browser scrolls for them.</p>
     *
     * @param element     target element
     * @param elementName business name used in logs and the report
     */
    protected void click(final WebElement element, final String elementName) {
        try {
            final WebElement clickable = ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.CLICKABLE);
            clickable.click();
            logStep("Clicked", elementName);
        } catch (final ElementClickInterceptedException ex) {
            LOG.warn("Click on [{}] was intercepted; retrying after scrolling into view", elementName);
            JavaScriptUtils.scrollIntoView(element);
            ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.CLICKABLE).click();
            logStep("Clicked (after scroll)", elementName);
        } catch (final StaleElementReferenceException ex) {
            LOG.warn("[{}] went stale; re-resolving and retrying the click", elementName);
            ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.CLICKABLE).click();
            logStep("Clicked (after re-resolve)", elementName);
        }
    }

    /**
     * Clicks an element resolved from a locator.
     *
     * @param locator     element locator
     * @param elementName business name used in logs and the report
     */
    protected void click(final By locator, final String elementName) {
        ExplicitWaitFactory.performExplicitWait(locator, WaitStrategy.CLICKABLE).click();
        logStep("Clicked", elementName);
    }

    /**
     * Clears a field and types into it.
     *
     * @param element     target input
     * @param text        value to type
     * @param elementName business name used in logs and the report
     */
    protected void type(final WebElement element, final String text, final String elementName) {
        final WebElement input = ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.VISIBLE);
        input.clear();
        input.sendKeys(text);
        logStep("Entered '" + text + "' into", elementName);
    }

    /**
     * Types a secret without echoing it to the log or report.
     *
     * @param element     target input
     * @param secret      value to type
     * @param elementName business name used in logs and the report
     */
    protected void typeSecret(final WebElement element, final String secret, final String elementName) {
        final WebElement input = ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.VISIBLE);
        input.clear();
        input.sendKeys(secret);
        logStep("Entered a masked value into", elementName);
    }

    /**
     * @param element     target element
     * @param elementName business name used in logs and the report
     * @return the element's visible text, trimmed
     */
    protected String getText(final WebElement element, final String elementName) {
        final String text = ExplicitWaitFactory
                .performExplicitWait(element, WaitStrategy.VISIBLE)
                .getText()
                .trim();
        LOG.debug("Read '{}' from [{}]", text, elementName);
        return text;
    }

    /**
     * @param locator     element locator
     * @param elementName business name used in logs and the report
     * @return the element's visible text, trimmed
     */
    protected String getText(final By locator, final String elementName) {
        final String text = ExplicitWaitFactory
                .performExplicitWait(locator, WaitStrategy.VISIBLE)
                .getText()
                .trim();
        LOG.debug("Read '{}' from [{}]", text, elementName);
        return text;
    }

    /**
     * @param element   target element
     * @param attribute attribute name
     * @return the attribute value, or an empty string when absent
     */
    protected String getAttribute(final WebElement element, final String attribute) {
        final String value = ExplicitWaitFactory
                .performExplicitWait(element, WaitStrategy.PRESENCE)
                .getDomAttribute(attribute);
        return value == null ? "" : value;
    }

    /**
     * Non-throwing visibility check, for assertions on elements that may legitimately
     * be absent.
     *
     * @param element     target element
     * @param elementName business name used in logs and the report
     * @return {@code true} when the element is present and displayed
     */
    protected boolean isDisplayed(final WebElement element, final String elementName) {
        try {
            return ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.VISIBLE).isDisplayed();
        } catch (final org.openqa.selenium.TimeoutException | NoSuchElementException ex) {
            LOG.debug("[{}] is not displayed", elementName);
            return false;
        }
    }

    /**
     * @param locator locator to probe
     * @return {@code true} when at least one matching element is displayed
     */
    protected boolean isDisplayed(final By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    /**
     * Selects a dropdown option by its visible text.
     *
     * @param element     the {@code <select>} element
     * @param visibleText option text to select
     * @param elementName business name used in logs and the report
     */
    protected void selectByVisibleText(final WebElement element, final String visibleText, final String elementName) {
        new Select(ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.VISIBLE))
                .selectByVisibleText(visibleText);
        logStep("Selected '" + visibleText + "' in", elementName);
    }

    /**
     * Hovers over an element to reveal a menu or tooltip.
     *
     * @param element     target element
     * @param elementName business name used in logs and the report
     */
    protected void hover(final WebElement element, final String elementName) {
        new Actions(driver)
                .moveToElement(ExplicitWaitFactory.performExplicitWait(element, WaitStrategy.VISIBLE))
                .perform();
        logStep("Hovered over", elementName);
    }

    /* ------------------------------------------------------------ collections */

    /**
     * @param elements collection of elements
     * @return their trimmed visible texts, in document order
     */
    protected List<String> getTexts(final List<WebElement> elements) {
        return elements.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    /**
     * @param locator locator matching zero or more elements
     * @return matching elements once at least one is present, otherwise an empty list
     */
    protected List<WebElement> findAll(final By locator) {
        return ExplicitWaitFactory.waitForElements(locator);
    }

    /* ---------------------------------------------------------------- windows */

    /**
     * Accepts a browser alert and returns the text it displayed.
     *
     * @return the alert text
     */
    protected String acceptAlert() {
        final Alert alert = ExplicitWaitFactory.waitFluently(ExpectedConditions.alertIsPresent());
        final String text = alert.getText();
        alert.accept();
        logStep("Accepted alert with text '" + text + "' on", "browser alert");
        return text;
    }

    /**
     * Switches into an iframe located by its index, name or element.
     *
     * @param frameLocator locator of the {@code <iframe>}
     */
    protected void switchToFrame(final By frameLocator) {
        driver.switchTo().frame(ExplicitWaitFactory.performExplicitWait(frameLocator, WaitStrategy.PRESENCE));
    }

    /**
     * Returns to the top-level document from any frame.
     */
    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    /* ----------------------------------------------------------------- logging */

    private void logStep(final String action, final String elementName) {
        final String message = action + " [" + elementName + "]";
        LOG.info(message);
        ExtentLogger.info(message);
    }
}
