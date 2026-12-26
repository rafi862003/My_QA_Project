package com.automation.framework.utils;

import com.automation.framework.exceptions.InvalidTestDataException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reads JSON test data into POJOs or generic maps.
 *
 * <p>Parsed files are cached per path, so a data provider feeding fifty iterations
 * reads the file once rather than fifty times.</p>
 */
public final class JsonUtils {

    private static final Logger LOG = LogManager.getLogger(JsonUtils.class);

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final Map<String, List<Map<String, Object>>> CACHE = new ConcurrentHashMap<>();

    private JsonUtils() {
        throw new AssertionError("JsonUtils must not be instantiated");
    }

    /**
     * Reads a JSON array of objects as a list of maps, suitable for a TestNG data provider.
     *
     * @param filePath absolute path to the JSON file
     * @return immutable view of the parsed rows
     * @throws InvalidTestDataException when the file is missing or malformed
     */
    public static List<Map<String, Object>> readAsListOfMaps(final String filePath) {
        return CACHE.computeIfAbsent(filePath, path -> {
            try {
                LOG.debug("Loading JSON test data from {}", path);
                return MAPPER.readValue(new File(path), new TypeReference<List<Map<String, Object>>>() { });
            } catch (final IOException ex) {
                throw new InvalidTestDataException("Unable to read JSON test data at " + path, ex);
            }
        });
    }

    /**
     * Reads a JSON array into a typed list.
     *
     * @param filePath absolute path to the JSON file
     * @param type     target element type
     * @param <T>      target element type
     * @return parsed objects
     * @throws InvalidTestDataException when the file is missing or malformed
     */
    public static <T> List<T> readAsList(final String filePath, final Class<T> type) {
        try {
            return MAPPER.readValue(new File(filePath),
                    MAPPER.getTypeFactory().constructCollectionType(List.class, type));
        } catch (final IOException ex) {
            throw new InvalidTestDataException(
                    "Unable to deserialise " + filePath + " into List<" + type.getSimpleName() + ">", ex);
        }
    }

    /**
     * Reads a single JSON object into a typed instance.
     *
     * @param filePath absolute path to the JSON file
     * @param type     target type
     * @param <T>      target type
     * @return parsed object
     * @throws InvalidTestDataException when the file is missing or malformed
     */
    public static <T> T readAsObject(final String filePath, final Class<T> type) {
        try {
            return MAPPER.readValue(new File(filePath), type);
        } catch (final IOException ex) {
            throw new InvalidTestDataException(
                    "Unable to deserialise " + filePath + " into " + type.getSimpleName(), ex);
        }
    }

    /**
     * Serialises any object to a compact JSON string, for log and report output.
     *
     * @param value object to serialise
     * @return JSON representation, or the object's {@code toString()} on failure
     */
    public static String toJson(final Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (final IOException ex) {
            LOG.warn("Could not serialise {} to JSON: {}", value, ex.getMessage());
            return String.valueOf(value);
        }
    }

    /**
     * Clears the parsed-file cache. Called between suites when test data is regenerated
     * at runtime.
     */
    public static void clearCache() {
        CACHE.clear();
    }
}
