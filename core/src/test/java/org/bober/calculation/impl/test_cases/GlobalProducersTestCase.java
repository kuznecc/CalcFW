package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.GlobalValueProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.api.annotation.ProducerResultCollection;
import org.bober.calculation.impl.AbstractValuesProducer;

import java.util.List;
import java.util.Map;

public class GlobalProducersTestCase extends CalcFlowTestCase<GlobalProducersTestCase.TestCase> {

    private static final String FIRST_GROUP = "first_group";
    private static final String SECOND_GROUP = "second_group";
    private static final Integer VAL_1_1 = 3;
    private static final Integer VAL_1_2 = 5;
    private static final Integer VAL_2_1 = 7;
    private static final Integer VAL_2_2 = 9;

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<List<? extends ValuesProducer>> getInitialContexts() {
        return List.of(
                List.of(new InitialProducer(FIRST_GROUP, VAL_1_1)),
                List.of(new InitialProducer(FIRST_GROUP, VAL_1_2)),
                List.of(new InitialProducer(SECOND_GROUP, VAL_2_1)),
                List.of(new InitialProducer(SECOND_GROUP, VAL_2_2))
        );
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(
                new TestCase(VAL_1_1 + VAL_1_2, VAL_1_1),
                new TestCase(VAL_1_1 + VAL_1_2, VAL_1_2),
                new TestCase(VAL_2_1 + VAL_2_2, VAL_2_1),
                new TestCase(VAL_2_1 + VAL_2_2, VAL_2_2)
        );
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(InitialProducer.class, GlobalProducer.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @ProducerResult(producer = GlobalProducer.class)
        private Integer globalProducerResult;
        @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE)
        private Integer initialProducerValue;
    }

    @Data
    @EqualsAndHashCode(callSuper=false)
    @GlobalValueProducer(having = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.GROUP_ID))
    static class GlobalProducer extends AbstractValuesProducer {
        @ProducerResultCollection(
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE),
                having = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.GROUP_ID)
        )
        private List<Integer> groupValues;

        @Override
        protected Map<String, Object> produce() {
            Integer sum = groupValues.stream().reduce(0, Integer::sum);
            return Map.of(RESULT, sum);
        }
    }

    @AllArgsConstructor
    static class InitialProducer extends AbstractValuesProducer {
        public static final String GROUP_ID = "group_id";
        public static final String VALUE = "value";

        public final String groupId;
        public final Integer value;

        @Override
        protected Map<String, Object> produce() {
            return Map.of(
                    GROUP_ID, groupId,
                    VALUE, value
            );
        }
    }
}
