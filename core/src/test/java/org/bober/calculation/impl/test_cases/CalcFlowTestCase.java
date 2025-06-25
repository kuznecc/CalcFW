package org.bober.calculation.impl.test_cases;

import org.bober.calculation.impl.AbstractValuesProducer;

import java.util.List;

abstract public class CalcFlowTestCase<T> {

    /**
     * Dto class with all configured dependencies
     */
    public abstract Class<T> getTargetClass();

    /**
     * Expected producers and embedded pojo's initialization sequence
     */
    public abstract List<Class<?>> expectedDependenciesList();

    /**
     * Expected instance of target class
     */
    public abstract List<T> getExpected();

    /**
     * Initial context to run test case
     */
    public abstract List<List<? extends AbstractValuesProducer>> getInitialContext();

    public Class<?> getInitialSpringConfig() {
        return Object.class;
    }

}

/*
generate a test class in the package org.bober.calculation.impl.test_cases.
it should extend CalcFlowTestCase.
it should contains inner class `TestCase` that will represent the test configuration.
Inner test class should be returned from testCaseTargetClass method.
as well the test class should contain all the producers and pojo's as inner classes that need for a test.
expectedDependenciesList method should return the predefined (hardcoded) list of producers and pojo clases to which the inner class references. The order should match the exact sequence of its initialisation that all the dependencies are instantiated before.

inner test case classes should represent next cases:
- injection results from different producers, one of which should return 2 results, one of which should be injected to result dto and another to another producer.
- injection on an embedded pojo that builds with producers
 */