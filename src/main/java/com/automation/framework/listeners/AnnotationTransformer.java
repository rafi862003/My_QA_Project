package com.automation.framework.listeners;

import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Attaches {@link RetryAnalyzer} to every {@code @Test} method at runtime.
 *
 * <p>Without this, each test would need {@code retryAnalyzer = RetryAnalyzer.class}
 * repeated on its annotation &mdash; duplication that is silently forgotten on new tests.
 * Declaring the transformer once in the suite XML applies the policy to the whole suite.</p>
 */
public class AnnotationTransformer implements IAnnotationTransformer {

    @Override
    public void transform(final ITestAnnotation annotation,
                          final Class<?> testClass,
                          final Constructor<?> testConstructor,
                          final Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null
                || !RetryAnalyzer.class.equals(annotation.getRetryAnalyzerClass())) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }
}
