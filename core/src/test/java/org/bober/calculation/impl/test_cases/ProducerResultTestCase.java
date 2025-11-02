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

public class ProducerResultTestCase extends CalcFlowTestCase<ProducerResultTestCase.TestCase> {

    private static final String PRODUCER_1_RESULT = "producer1_result";
    private static final String PRODUCER_2_RESULT = "producer2_result";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(PRODUCER_1_RESULT, PRODUCER_2_RESULT));
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(
                Producer1.class, Producer2.class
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
        @ProducerResult(producer = Producer1.class)
        private String producer1Result;

        @ProducerResult(producer = Producer2.class, resultName = Producer2.RESULT_NAME)
        private String producer2Result;
    }

    @Data
    @EqualsAndHashCode(callSuper=false)
    static class Producer1 extends AbstractValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(PRODUCER_1_RESULT);
        }
    }

    @Data
    @EqualsAndHashCode(callSuper=false)
    static class Producer2 extends AbstractValuesProducer {
        public static final String RESULT_NAME = "result_name";

        @Override
        protected Map<String, Object> produce() {
            return Map.of(RESULT_NAME, PRODUCER_2_RESULT);
        }
    }


}
