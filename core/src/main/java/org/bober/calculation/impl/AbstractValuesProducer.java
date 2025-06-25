package org.bober.calculation.impl;

import org.bober.calculation.api.ValuesProducer;
import org.springframework.lang.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * An abstract base class for {@link ValuesProducer} implementations that provides a
 * built-in caching layer.
 * <p>
 * This class handles the logic for ensuring that value production occurs only once.
 */
public abstract class AbstractValuesProducer implements ValuesProducer {

    private Map<String, Object> cached_result;

    protected abstract Map<String, Object> produce();

    @Override
    public Map<String, Object> getResult() {
        if (cached_result == null) {
            cached_result = produce();
        }
        return cached_result;
    }

    /**
     * Wraps a single value in an immutable map under the default {@link ValuesProducer#RESULT} key.
     * <p>
     * This is a convenience method for producers that compute only one value.
     *
     * @param object The single result object to be wrapped.
     * @return An immutable, single-entry map containing the provided value.
     */
    protected static Map<String, Object> wrapSingleResult(@Nullable Object object) {
        return Collections.singletonMap(RESULT, object);
    }

    /**
     * This builder serves as a flexible alternative to {@code Map.of()}, overcoming
     * its limitations by supporting an unlimited number of key-value pairs and allowing
     * {@code null} values.
     * <p>
     * <b>Usage Example:</b>
     * <pre>{@code
     * Map<String, Object> results = resultBuilder()
     *     .with("user", "John Doe")
     *     .with("loginCount", 42)
     *     .with("lastLogin", null) // null values are allowed
     *     .build();
     * }</pre>
     * @return A new, empty {@code ResultBuilder} instance.
     */
    protected static ResultBuilder resultBuilder() {
        return new ResultBuilder();
    }

    /**
     * A fluent builder for creating immutable {@code Map<String, Object>} instances.
     */
    public static class ResultBuilder {

        private final Map<String, Object> result = new HashMap<>();

        public ResultBuilder with(String key, @Nullable Object value) {
            result.put(key, value);
            return this;
        }

        public ResultBuilder with(Map<String, Object> resultsMap) {
            result.putAll(resultsMap);
            return this;
        }

        public Map<String, Object> build() {
            return Collections.unmodifiableMap(result);
        }
    }
}