package org.bober.calculation.impl;

import static org.testng.Assert.*;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.bober.calculation.ValuesProducer;
import org.bober.calculation.annotation.EmbeddedCalculatedPojo;
//import org.bober.calculation.annotation.PrepareValuesProducer;
import org.bober.calculation.annotation.ProducerResult;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class DependencyGraphUtilTest {

    @DataProvider
    public static Object[][] cases() {
        return new Object[][] {
                {Object.class, List.of()},
                {DtoLvl1.class, List.of(Producer1.class)},
                {DtoWithSimpleComposition.class, List.of(Producer1.class, DtoLvl1.class, Producer2.class)},
        };
    }

    @Test(dataProvider = "cases")
    public void shouldCreateReversedDependencyGraph(Class<?> clazz, List<Class<?>> expected) {
        List<Class<?>> actual = DependencyGraphUtil.getReversedRelationGraph(clazz);
        assertThat(actual).isEqualTo(expected);
    }


    static class DtoWithSimpleComposition {
        @EmbeddedCalculatedPojo
        DtoLvl1 dtoLvl1;

        @ProducerResult(producer = Producer2.class)
        String providerValue;
    }

    static class DtoLvl1 {
        public static final DtoLvl1 SHOULD_BE_IGNORED_WHILE_GRAPH_BUILDING = new DtoLvl1();

        @ProducerResult(producer = Producer1.class)
        String providerValue;
    }

    static class Producer2 implements ValuesProducer {
        @Override
        public Map<String, Object> getResult() {
            return Map.of(ValuesProducer.RESULT, "producer2_result");
        }
    }

    static class Producer1 implements ValuesProducer {
        @Override
        public Map<String, Object> getResult() {
            return Map.of(ValuesProducer.RESULT, "producer1_result");
        }
    }

}
