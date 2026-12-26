package com.automation.framework.annotations;

import com.automation.framework.enums.AuthorType;
import com.automation.framework.enums.CategoryType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declarative test metadata read reflectively by
 * {@link com.automation.framework.listeners.TestNGListener} and written into the Extent report.
 *
 * <p>Keeping ownership, category and the requirement identifier on the test method itself
 * makes the traceability matrix derivable from the source tree rather than maintained by hand.</p>
 *
 * <pre>{@code
 * @FrameworkAnnotation(
 *     testCaseId = "TC-LOGIN-001",
 *     requirement = "REQ-AUTH-01",
 *     author = AuthorType.RAFI,
 *     category = {CategoryType.SMOKE, CategoryType.REGRESSION})
 * @Test(groups = {"smoke", "regression"})
 * public void shouldLoginWithValidCredentials() { ... }
 * }</pre>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface FrameworkAnnotation {

    /** Stable identifier of the test case in the test management tool. */
    String testCaseId() default "";

    /** Requirement / user story this test verifies, for the traceability matrix. */
    String requirement() default "";

    /** Short business description; falls back to the method name when empty. */
    String description() default "";

    /** Owning author(s), used for failure routing. */
    AuthorType[] author();

    /** Functional categories; mirrored by TestNG groups. */
    CategoryType[] category();
}
