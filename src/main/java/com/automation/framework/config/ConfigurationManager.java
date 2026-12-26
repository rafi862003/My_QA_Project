package com.automation.framework.config;

import org.aeonbits.owner.ConfigCache;

/**
 * Single access point to the configuration.
 *
 * <p>{@link ConfigCache} keeps one instance per interface, so repeated calls from
 * parallel threads do not re-read the property files.</p>
 */
public final class ConfigurationManager {

    private ConfigurationManager() {
        throw new AssertionError("ConfigurationManager must not be instantiated");
    }

    /**
     * @return the merged, typed configuration for this run
     */
    public static FrameworkConfig config() {
        return ConfigCache.getOrCreate(FrameworkConfig.class);
    }
}
