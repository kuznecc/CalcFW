package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.api.annotation.ProducerResultMap;

import java.util.List;
import java.util.Map;

public class ProducerResultMapTestCase extends CalcFlowTestCase<ProducerResultMapTestCase.TestCase> {

    private static final String FIRST_GROUP = "first_group";
    private static final String SECOND_GROUP = "second_group";
    private static final Integer VAL_1_1 = 13;
    private static final Integer VAL_1_2 = 15;
    private static final Integer VAL_2_1 = 17;
    private static final Integer VAL_2_2 = 17;
    private static final int ID_1 = 1;
    private static final int ID_2 = 2;
    private static final int ID_3 = 3;
    private static final int ID_4 = 4;

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<List<? extends AbstractValuesProducer>> getInitialContext() {
        return List.of(
                List.<AbstractValuesProducer>of(new InitialProducer(ID_1, FIRST_GROUP, VAL_1_1)),
                List.<AbstractValuesProducer>of(new InitialProducer(ID_2, FIRST_GROUP, VAL_1_2)),
                List.<AbstractValuesProducer>of(new InitialProducer(ID_3, SECOND_GROUP, VAL_2_1)),
                List.<AbstractValuesProducer>of(new InitialProducer(ID_4, SECOND_GROUP, VAL_2_2))
        );
    }

    @Override
    public List<TestCase> getExpected() {
        Map<Integer, Integer> mapAll = Map.of(ID_1, VAL_1_1, ID_2, VAL_1_2, ID_3, VAL_2_1, ID_4, VAL_2_2);
        Map<Integer, Integer> mapGroup1 = Map.of(ID_1, VAL_1_1, ID_2, VAL_1_2);
        Map<Integer, Integer> mapGroup2 = Map.of(ID_3, VAL_2_1, ID_4, VAL_2_2);
        return List.of(
                new TestCase(mapAll, mapGroup1, ID_1, VAL_1_1),
                new TestCase(mapAll, mapGroup1, ID_2, VAL_1_2),
                new TestCase(mapAll, mapGroup2, ID_3, VAL_2_1),
                new TestCase(mapAll, mapGroup2, ID_4, VAL_2_2)
        );
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of(InitialProducer.class);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @ProducerResultMap(
                groupBy = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.ID),
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE)
        )
        private Map<Integer, Integer> mapAll;

        @ProducerResultMap(
                groupBy = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.ID),
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE),
                having = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.GROUP_ID)
        )
        private Map<Integer, Integer> mapGroup;

        @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.ID)
        private Integer id;

        @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE)
        private Integer initialProducerValue;
    }

    @AllArgsConstructor
    static class InitialProducer extends AbstractValuesProducer {
        public static final String ID = "id";
        public static final String GROUP_ID = "group_id";
        public static final String VALUE = "value";

        public final Integer id;
        public final String groupId;
        public final Integer value;

        @Override
        protected Map<String, Object> produce() {
            return Map.of(
                    ID, id,
                    GROUP_ID, groupId,
                    VALUE, value
            );
        }
    }
}
