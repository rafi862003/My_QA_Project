package com.automation.framework.models;

/**
 * Login credentials with the outcome the application is expected to produce.
 *
 * <p>A record rather than a bean: test data is immutable once read, and the generated
 * {@code equals}/{@code toString} make data-driven failures readable in the report.</p>
 *
 * @param username          user name to submit
 * @param password          password to submit
 * @param shouldSucceed     whether login is expected to be granted
 * @param expectedMessage   error text expected when {@code shouldSucceed} is {@code false}
 * @param scenario          short label shown in reports and data-provider names
 */
public record Credentials(
        String username,
        String password,
        boolean shouldSucceed,
        String expectedMessage,
        String scenario) {

    /**
     * Factory for a positive-path credential pair.
     *
     * @param username user name
     * @param password password
     * @return credentials expected to authenticate successfully
     */
    public static Credentials valid(final String username, final String password) {
        return new Credentials(username, password, true, "", "valid-credentials");
    }

    /**
     * @return the password masked for safe logging
     */
    public String maskedPassword() {
        return password == null || password.isEmpty() ? "" : "*".repeat(password.length());
    }

    @Override
    public String toString() {
        return "Credentials[username=%s, password=%s, shouldSucceed=%s, scenario=%s]"
                .formatted(username, maskedPassword(), shouldSucceed, scenario);
    }
}
