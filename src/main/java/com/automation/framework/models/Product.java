package com.automation.framework.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A catalogue item as displayed in the storefront.
 *
 * <p>Price is a {@link BigDecimal} because the cart and checkout totals are asserted
 * to the cent; {@code double} arithmetic produces false failures on sums such as
 * {@code 29.99 + 9.99}.</p>
 *
 * @param name        product display name
 * @param description product description text
 * @param price       unit price
 */
public record Product(String name, String description, BigDecimal price) {

    /**
     * Parses a price as rendered by the UI, e.g. {@code "$29.99"}.
     *
     * @param name        product display name
     * @param description product description text
     * @param displayPrice price string including the currency symbol
     * @return a product with a normalised price
     */
    public static Product fromDisplay(final String name, final String description, final String displayPrice) {
        final String numeric = displayPrice == null ? "0" : displayPrice.replaceAll("[^0-9.]", "");
        return new Product(name, description,
                new BigDecimal(numeric.isEmpty() ? "0" : numeric).setScale(2, RoundingMode.HALF_UP));
    }
}
