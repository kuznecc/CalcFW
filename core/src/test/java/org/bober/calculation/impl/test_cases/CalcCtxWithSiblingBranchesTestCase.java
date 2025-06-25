package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;

import java.util.List;
import java.util.Map;

public class CalcCtxWithSiblingBranchesTestCase extends CalcFlowTestCase<CalcCtxWithSiblingBranchesTestCase.TestCase> {

    public static final String FIRST_SIBLING_CTX_VALUE = "first_sibling_ctx_value";
    public static final String SECOND_SIBLING_CTX_VALUE = "second_sibling_ctx_value";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<List<? extends AbstractValuesProducer>> getInitialContext() {
        return List.of(
                List.<AbstractValuesProducer>of(new InitialProducer(FIRST_SIBLING_CTX_VALUE)),
                List.<AbstractValuesProducer>of(new InitialProducer(SECOND_SIBLING_CTX_VALUE))
        );
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(
                new TestCase(Producer.PREFIX + FIRST_SIBLING_CTX_VALUE, FIRST_SIBLING_CTX_VALUE),
                new TestCase(Producer.PREFIX + SECOND_SIBLING_CTX_VALUE, SECOND_SIBLING_CTX_VALUE)
        );
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(InitialProducer.class, Producer.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @ProducerResult(producer = Producer.class)
        private String producerResult;
        @ProducerResult(producer = InitialProducer.class)
        private String initialProducerResult;
    }

    @Data
    static class Producer extends AbstractValuesProducer {
        public static final String PREFIX = "producer1_";

        @ProducerResult(producer = InitialProducer.class)
        private String initialProducerResult;

        @Override
        protected Map<String, Object> produce() {
            return Map.of(RESULT, PREFIX + initialProducerResult);
        }
    }

    @AllArgsConstructor
    static class InitialProducer extends AbstractValuesProducer {
        public final String initialValue;

        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(initialValue);
        }
    }
}
