package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.impl.AbstractValuesProducer;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProducerResultTypesTestCase extends CalcFlowTestCase<ProducerResultTypesTestCase.TestCase> {

    private static final String STRING = "string";
    private static final String INTEGER = "integer";
    private static final String LONG = "long";
    private static final String LOCAL_DATE = "localDate";
    private static final String NULL = "nullValue";

    private static final String STRING_VALUE = "qwerty";
    private static final Integer INTEGER_VALUE = 42;
    private static final Long LONG_VALUE = 42222L;
    private static final LocalDate LOCAL_DATE_VALUE = LocalDate.of(1999, 9, 9);
    private static final String NULL_VALUE = null;

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(STRING_VALUE, INTEGER_VALUE, LONG_VALUE, LOCAL_DATE_VALUE, NULL_VALUE));
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(Producer.class);
    }

    @Override
    public List<List<? extends ValuesProducer>> getInitialContexts() {
        return List.of(List.of());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @ProducerResult(producer = Producer.class, resultName = STRING)
        public String stringResult;
        @ProducerResult(producer = Producer.class, resultName = INTEGER)
        public Integer integerResult;
        @ProducerResult(producer = Producer.class, resultName = LONG)
        public Long longResult;
        @ProducerResult(producer = Producer.class, resultName = LOCAL_DATE)
        public LocalDate localDateResult;
        @ProducerResult(producer = Producer.class, resultName = NULL)
        public String nullValue;
    }

    public static class Producer extends AbstractValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            var result = new HashMap<String, Object>();
            result.put(STRING, STRING_VALUE);
            result.put(INTEGER, INTEGER_VALUE);
            result.put(LONG, LONG_VALUE);
            result.put(LOCAL_DATE, LOCAL_DATE_VALUE);
            result.put(NULL, NULL_VALUE);
            return result;
        }
    }

}
