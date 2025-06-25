package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.api.annotation.ProducerResultCollection;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProducerResultCollectionTestCase extends CalcFlowTestCase<ProducerResultCollectionTestCase.TestCase> {

    private static final String FIRST_GROUP = "first_group";
    private static final String SECOND_GROUP = "second_group";
    private static final Integer VAL_1_1 = 3;
    private static final Integer VAL_1_2 = 5;
    private static final Integer VAL_2_1 = 7;
    private static final Integer VAL_2_2 = 7;

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<List<? extends AbstractValuesProducer>> getInitialContext() {
        return List.of(
                List.<AbstractValuesProducer>of(new InitialProducer(FIRST_GROUP, VAL_1_1)),
                List.<AbstractValuesProducer>of(new InitialProducer(FIRST_GROUP, VAL_1_2)),
                List.<AbstractValuesProducer>of(new InitialProducer(SECOND_GROUP, VAL_2_1)),
                List.<AbstractValuesProducer>of(new InitialProducer(SECOND_GROUP, VAL_2_2))
        );
    }

    @Override
    public List<TestCase> getExpected() {
        List<Integer> listAll = List.of(VAL_1_1, VAL_1_2, VAL_2_1, VAL_2_2);
        Set<Integer> setAll = new HashSet<>(listAll);
        List<Integer> listGroup1 = List.of(VAL_1_1, VAL_1_2);
        List<Integer> listGroup2 = List.of(VAL_2_1, VAL_2_2);
        Set<Integer> setGroup1 = Set.of(VAL_1_1, VAL_1_2);
        Set<Integer> setGroup2 = new HashSet<>(List.of(VAL_2_1, VAL_2_2));
        return List.of(
                new TestCase(listAll, setAll, listGroup1, setGroup1, VAL_1_1),
                new TestCase(listAll, setAll, listGroup1, setGroup1, VAL_1_2),
                new TestCase(listAll, setAll, listGroup2, setGroup2, VAL_2_1),
                new TestCase(listAll, setAll, listGroup2, setGroup2, VAL_2_2)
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
        @ProducerResultCollection(
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE)
        )
        private List<Integer> listAll;

        @ProducerResultCollection(
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE)
        )
        private Set<Integer> setAll;

        @ProducerResultCollection(
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE),
                having = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.GROUP_ID)
        )
        private List<Integer> listGroup;

        @ProducerResultCollection(
                result = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE),
                having = @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.GROUP_ID)
        )
        private Set<Integer> setGroup;

        @ProducerResult(producer = InitialProducer.class, resultName = InitialProducer.VALUE)
        private Integer initialProducerValue;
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
