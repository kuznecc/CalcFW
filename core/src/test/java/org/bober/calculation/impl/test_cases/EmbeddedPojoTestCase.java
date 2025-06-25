package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.bober.calculation.api.annotation.EmbeddedCalculatedPojo;
import org.bober.calculation.api.annotation.ProducerResult;

import java.util.List;
import java.util.Map;

public class EmbeddedPojoTestCase extends CalcFlowTestCase<EmbeddedPojoTestCase.TestCase> {

    private static final String PRODUCER_RESULT = "producer1_result";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(new EmbeddedPojo(PRODUCER_RESULT)));
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(
                Producer.class, EmbeddedPojo.class
        );
    }

    @Override
    public List<List<? extends AbstractValuesProducer>> getInitialContext() {
        return List.of(List.of());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @EmbeddedCalculatedPojo
        private EmbeddedPojo embeddedPojo;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class EmbeddedPojo {
        @ProducerResult(producer = Producer.class)
        private String producer1Result;
    }

    @Data
    static class Producer extends AbstractValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(PRODUCER_RESULT);
        }
    }

}
