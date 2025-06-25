package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;

import java.util.List;
import java.util.Map;

public class ProducerResultWithInitialCtxTestCase extends CalcFlowTestCase<ProducerResultWithInitialCtxTestCase.TestCase> {

    private static final String INITIAL_PRODUCER_VALUE = "producer2_result";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(INITIAL_PRODUCER_VALUE));
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(InitialProducer.class);
    }

    @Override
    public List<List<? extends AbstractValuesProducer>> getInitialContext() {
        return List.of(List.of(new InitialProducer(INITIAL_PRODUCER_VALUE)));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @ProducerResult(producer = InitialProducer.class)
        private String producer1Result;
    }

    @Value
    static class InitialProducer extends AbstractValuesProducer {

        private String value;

        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(value);
        }
    }


}
