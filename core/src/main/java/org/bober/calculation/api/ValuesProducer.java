package org.bober.calculation.api;

import java.util.Map;

/**
 * Every value producer should implement this interface to be properly instantiated and used.
 */
public interface ValuesProducer {
    String RESULT = "result";

    /**
     * Returns a map with results.
     * The key will be user in the `@ValuesProviderResult` annotation to autowire a specific result.
     * If the ValueProducer returns a single value, the `RESULT` constant should be used as a key.
     */
    Map<String, Object> getResult();
}
