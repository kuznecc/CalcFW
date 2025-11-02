package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.impl.AbstractValuesProducer;

import java.util.List;
import java.util.Map;

public class ProducerResultWithSpellTestCase extends CalcFlowTestCase<ProducerResultWithSpellTestCase.TestCase> {

    private static final String PRODUCER_RESULT_1 = "Producer_Result1";
    private static final String PRODUCER_RESULT_2 = "Producer_Result2";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(PRODUCER_RESULT_1.toLowerCase(), PRODUCER_RESULT_2.toUpperCase(), PRODUCER_RESULT_2 + PRODUCER_RESULT_2));
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(
                Producer.class
        );
    }

    @Override
    public List<List<? extends ValuesProducer>> getInitialContexts() {
        return List.of(List.of());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @ProducerResult(producer = Producer.class, resultName = Producer.RESULT1, exp = "toLowerCase()")
        private String producerResult1;

        @ProducerResult(producer = Producer.class, resultName = Producer.RESULT2, exp = "toUpperCase()")
        private String producerResult2;

        @ProducerResult(producer = Producer.class, resultName = Producer.RESULT2, exp = "#s + #s", expAlias = "s")
        public String concatenatedResult2;
    }

    @Data
    @EqualsAndHashCode(callSuper=false)
    static class Producer extends AbstractValuesProducer {
        public static final String RESULT1 = "result_1";
        public static final String RESULT2 = "result_2";

        @Override
        protected Map<String, Object> produce() {
            return Map.of(RESULT1, PRODUCER_RESULT_1, RESULT2, PRODUCER_RESULT_2);
        }
    }


}
