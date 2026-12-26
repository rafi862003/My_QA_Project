package com.automation.framework.config;

import org.aeonbits.owner.Config;

/**
 * Typed view over the framework's configuration.
 *
 * <p>Sources are resolved in order, so a value supplied on the command line
 * ({@code -Dbrowser=firefox}) overrides {@code config.properties}, which in turn
 * overrides the {@code @DefaultValue} declared here. That layering is what lets the
 * same build run unchanged on a developer laptop and in CI.</p>
 *
 * @see ConfigurationManager
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "file:${user.dir}/src/test/resources/config/config-local.properties",
        "file:${user.dir}/src/test/resources/config/config.properties",
        "classpath:config/config.properties"
})
public interface FrameworkConfig extends Config {

    /* ------------------------------------------------------------- application */

    @Key("baseUrl")
    @DefaultValue("https://www.saucedemo.com")
    String baseUrl();

    @Key("secondaryAppUrl")
    @DefaultValue("https://the-internet.herokuapp.com")
    String secondaryAppUrl();

    /* ----------------------------------------------------------------- browser */

    @Key("browser")
    @DefaultValue("chrome")
    String browser();

    @Key("headless")
    @DefaultValue("true")
    boolean headless();

    @Key("windowWidth")
    @DefaultValue("1920")
    int windowWidth();

    @Key("windowHeight")
    @DefaultValue("1080")
    int windowHeight();

    /* ------------------------------------------------------------- execution */

    @Key("runMode")
    @DefaultValue("local")
    String runMode();

    @Key("gridUrl")
    @DefaultValue("http://localhost:4444/wd/hub")
    String gridUrl();

    @Key("explicitWaitSeconds")
    @DefaultValue("20")
    int explicitWaitSeconds();

    /* ------------------------------------------------------------- reporting */

    @Key("screenshotOnFailure")
    @DefaultValue("true")
    boolean screenshotOnFailure();

    @Key("screenshotOnPass")
    @DefaultValue("false")
    boolean screenshotOnPass();

    @Key("retryFailedTests")
    @DefaultValue("true")
    boolean retryFailedTests();

    /* ------------------------------------------------------------ credentials */

    @Key("standardUser")
    @DefaultValue("standard_user")
    String standardUser();

    @Key("lockedOutUser")
    @DefaultValue("locked_out_user")
    String lockedOutUser();

    @Key("problemUser")
    @DefaultValue("problem_user")
    String problemUser();

    /**
     * Password for the demo application. Real credentials must come from the
     * environment or a secret store, never from a file committed to the repository.
     */
    @Key("password")
    @DefaultValue("secret_sauce")
    String password();
}
