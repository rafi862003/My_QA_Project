package com.automation.framework.pages.components;

import com.automation.framework.pages.BasePage;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * The persistent application header: cart badge, cart link and the burger menu.
 *
 * <p>Modelled as a component rather than duplicated across every page object, because
 * it appears on all authenticated pages. Component objects are what keep a POM from
 * degenerating into one god-class per screen.</p>
 */
public class NavigationHeader extends BasePage {

    @FindBy(className = "shopping_cart_link")
    private WebElement cartLink;

    @FindBy(className = "shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement burgerMenuButton;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    @FindBy(id = "reset_sidebar_link")
    private WebElement resetAppStateLink;

    @FindBy(id = "react-burger-cross-btn")
    private WebElement closeMenuButton;

    /**
     * @return the number shown on the cart badge, or {@code 0} when the cart is empty
     *         (the badge is absent, not zero, when nothing has been added)
     */
    public int getCartItemCount() {
        try {
            final String badgeText = cartBadge.getText().trim();
            return badgeText.isEmpty() ? 0 : Integer.parseInt(badgeText);
        } catch (final NoSuchElementException | NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * @return {@code true} when the cart badge is rendered
     */
    public boolean isCartBadgeDisplayed() {
        return isDisplayed(org.openqa.selenium.By.className("shopping_cart_badge"));
    }

    /**
     * Opens the cart.
     */
    public void openCart() {
        click(cartLink, "Cart link");
    }

    /**
     * Opens the slide-out navigation menu.
     *
     * @return this component, for chaining
     */
    public NavigationHeader openMenu() {
        click(burgerMenuButton, "Burger menu button");
        return this;
    }

    /**
     * Opens the menu and signs the user out.
     */
    public void logout() {
        openMenu();
        click(logoutLink, "Logout link");
    }

    /**
     * Opens the menu and resets the demo application's state, so a test leaves no
     * residue in the cart for the next test sharing the session.
     */
    public void resetApplicationState() {
        openMenu();
        click(resetAppStateLink, "Reset App State link");
        click(closeMenuButton, "Close menu button");
    }
}
