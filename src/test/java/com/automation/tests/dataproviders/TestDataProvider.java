package com.automation.tests.dataproviders;

import com.automation.framework.constants.FrameworkConstants;
import com.automation.framework.models.CheckoutDetails;
import com.automation.framework.models.Credentials;
import com.automation.framework.utils.ExcelUtils;
import com.automation.framework.utils.JsonUtils;
import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

/**
 * Externalised test data, exposed as TestNG data providers.
 *
 * <p>Data lives in {@code src/test/resources/testdata} rather than in the test code, so a
 * new scenario is a new row rather than a new method. JSON is used where the shape is
 * nested; Excel is used where a tester or analyst maintains the rows, including the
 * {@code Execute} column that lets a row be disabled without a code change.</p>
 *
 * <p>Providers return {@code Object[][]} of domain records rather than loose strings: a
 * failing iteration then prints as {@code Credentials[username=locked_out_user, ...]}
 * instead of {@code [Ljava.lang.Object;@6d06d69c}.</p>
 */
public final class TestDataProvider {

    private TestDataProvider() {
        throw new AssertionError("TestDataProvider must not be instantiated");
    }

    /**
     * Login scenarios read from JSON: valid, locked out, wrong password, blank fields.
     *
     * @return one {@link Credentials} per iteration
     */
    @DataProvider(name = "loginScenarios")
    public static Object[][] loginScenarios() {
        final List<Map<String, Object>> rows =
                JsonUtils.readAsListOfMaps(FrameworkConstants.JSON_TEST_DATA_PATH);
        return rows.stream()
                .map(row -> new Object[]{new Credentials(
                        String.valueOf(row.getOrDefault("username", "")),
                        String.valueOf(row.getOrDefault("password", "")),
                        Boolean.parseBoolean(String.valueOf(row.getOrDefault("shouldSucceed", "false"))),
                        String.valueOf(row.getOrDefault("expectedMessage", "")),
                        String.valueOf(row.getOrDefault("scenario", "unnamed")))})
                .toArray(Object[][]::new);
    }

    /**
     * Only the login scenarios expected to fail, for the negative suite.
     *
     * @return one {@link Credentials} per iteration
     */
    @DataProvider(name = "invalidLoginScenarios")
    public static Object[][] invalidLoginScenarios() {
        return java.util.Arrays.stream(loginScenarios())
                .filter(row -> !((Credentials) row[0]).shouldSucceed())
                .toArray(Object[][]::new);
    }

    /**
     * Checkout form validation rows read from Excel, honouring the {@code Execute} flag.
     *
     * @return {@link CheckoutDetails} paired with the expected validation message
     */
    @DataProvider(name = "checkoutValidationData")
    public static Object[][] checkoutValidationData() {
        final List<Map<String, String>> rows = ExcelUtils.readExecutableRows(
                FrameworkConstants.EXCEL_TEST_DATA_PATH, "CheckoutValidation");
        return rows.stream()
                .map(row -> new Object[]{
                        new CheckoutDetails(
                                row.getOrDefault("FirstName", ""),
                                row.getOrDefault("LastName", ""),
                                row.getOrDefault("PostalCode", "")),
                        row.getOrDefault("ExpectedMessage", ""),
                        row.getOrDefault("Scenario", "unnamed")})
                .toArray(Object[][]::new);
    }

    /**
     * Catalogue sort options and the ordering each one must produce.
     *
     * @return the visible option text and an ordering key
     */
    @DataProvider(name = "sortOptions", parallel = false)
    public static Object[][] sortOptions() {
        return new Object[][]{
                {"Name (A to Z)", "NAME_ASC"},
                {"Name (Z to A)", "NAME_DESC"},
                {"Price (low to high)", "PRICE_ASC"},
                {"Price (high to low)", "PRICE_DESC"}
        };
    }
}
