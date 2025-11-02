package org.bober.calculation.impl.test_cases;

import lombok.*;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.impl.AbstractValuesProducer;

import java.util.List;
import java.util.Map;

public class DtoClassInheritanceTestCase extends CalcFlowTestCase<DtoClassInheritanceTestCase.TestCase> {

    private static final String PRODUCER_RESULT_1 = "Producer_Result1";
    private static final String PRODUCER_RESULT_2 = "Producer_Result2";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(PRODUCER_RESULT_1, PRODUCER_RESULT_2));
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
    @EqualsAndHashCode(callSuper = true)
    @ToString(callSuper = true)
    public static class TestCase extends ParentTestCase {
        @ProducerResult(producer = Producer.class, resultName = Producer.RESULT1)
        private String producer2Result1;

        public TestCase(String producer2Result1, String producer2Result2) {
            super(producer2Result2);
            this.producer2Result1 = producer2Result1;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private abstract static class ParentTestCase {
        @ProducerResult(producer = Producer.class, resultName = Producer.RESULT2)
        private String producer2Result2;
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
