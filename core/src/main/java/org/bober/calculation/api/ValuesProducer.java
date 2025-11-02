package org.bober.calculation.api;

import java.util.Map;

/**
 * Defines a contract for all Producer classes.
 */
public interface ValuesProducer {
    /**
     * The default key for a single-value result.
     * <p>
     * Using this key simplifies result injection with {@code @ValuesProviderResult} annotation,
     * allows to omit {@code resultName} parameter.
     */
    String RESULT = "result";

    /**
     * Produces and returns a map of named values.
     * <p>
     * The framework invokes this method to inject results into other components.
     *
     * @return A {@code Map<String, Object>} containing the produced values. If the
     *         producer computes only a single value, it should be stored under the
     *         {@link #RESULT} key to simplify its injection.
     */
    Map<String, Object> getResult();
}
