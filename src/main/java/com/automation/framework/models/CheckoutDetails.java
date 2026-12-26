package com.automation.framework.models;

/**
 * Buyer information submitted on the checkout form.
 *
 * @param firstName  buyer's first name
 * @param lastName   buyer's last name
 * @param postalCode buyer's postal code
 */
public record CheckoutDetails(String firstName, String lastName, String postalCode) {

    /**
     * @return a valid, deterministic set of buyer details for positive-path tests
     */
    public static CheckoutDetails defaultBuyer() {
        return new CheckoutDetails("Mohammed", "Rafi", "M5V 2T6");
    }

    /**
     * @return the buyer's display name as the application renders it
     */
    public String fullName() {
        return firstName + " " + lastName;
    }
}
