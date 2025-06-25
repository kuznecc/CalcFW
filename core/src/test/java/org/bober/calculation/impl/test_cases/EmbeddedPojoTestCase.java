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
    public List<List<? extends ValuesProducer>> getInitialContexts() {
        return List.of(List.of());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @org.bober.calculation.api.annotation.EmbeddedPojo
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
    @EqualsAndHashCode(callSuper=false)
    static class Producer extends AbstractValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(PRODUCER_RESULT);
        }
    }

}
