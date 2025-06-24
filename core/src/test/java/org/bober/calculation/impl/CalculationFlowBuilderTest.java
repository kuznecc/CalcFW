package org.bober.calculation.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.bober.calculation.ValuesProducer;
import org.bober.calculation.annotation.EmbeddedCalculatedPojo;
import org.bober.calculation.annotation.ProducerResult;
import org.bober.calculation.annotation.ProducerResultCollection;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CalculationFlowBuilderTest {

    @DataProvider
    public static Object[][] cases() {
        return new Object[][] {
            {DtoLvl1.class, DtoLvl1.EXPECTED},
            {DtoWithSimpleComposition.class, DtoWithSimpleComposition.EXPECTED},
            {DtoWithProducerWithNestedDto.class, DtoWithProducerWithNestedDto.EXPECTED},
        };
    }

    @Test(dataProvider = "cases")
    public <T> void shouldBuild(Class<T> classToBuild, T expected) {
        var springApplicationCtx = new AnnotationConfigApplicationContext();
        springApplicationCtx.refresh();

        List<T> actual = CalculationFlowBuilder.buildClasses(classToBuild, springApplicationCtx, List.of(Map.of()));
        assertThat(actual).containsExactly(expected);
    }

    @Test
    public void siblingContextsShouldBuild() {
        var springApplicationCtx = new AnnotationConfigApplicationContext();
        springApplicationCtx.refresh();

        var actual = CalculationFlowBuilder.buildClasses(
                DtoWithSiblingContestsAwareness.class, springApplicationCtx, List.of(Map.of(), Map.of()));

        var expected = List.of(
                new DtoWithSiblingContestsAwareness(
                        Producer1.RESULT_VALUE,
                        List.of(SpecificProducer2.RESULT_VALUE, SpecificProducer2.RESULT_VALUE),
                        Set.of(SpecificProducer2.RESULT_VALUE)),
                new DtoWithSiblingContestsAwareness(
                        Producer1.RESULT_VALUE,
                        List.of(SpecificProducer2.RESULT_VALUE, SpecificProducer2.RESULT_VALUE),
                        Set.of(SpecificProducer2.RESULT_VALUE)));

        assertThat(actual).isEqualTo(expected);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class DtoWithSiblingContestsAwareness {
        @ProducerResult(producer = ProducerWithDto.class)
        String valueFromSpecificProducer1;

        @ProducerResultCollection(result = @ProducerResult(producer = SpecificProducer2.class))
        List<String> valueFromSpecificProducerList;

        @ProducerResultCollection(result = @ProducerResult(producer = SpecificProducer2.class))
        Set<String> valueFromSpecificProducerSet;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class DtoWithProducerWithNestedDto {
        public static final DtoWithProducerWithNestedDto EXPECTED =
                new DtoWithProducerWithNestedDto(Producer1.RESULT_VALUE, Producer2.RESULT_VALUE);

        @ProducerResult(producer = ProducerWithDto.class)
        String valueFromSpecificProducer1;

        @ProducerResult(producer = Producer2.class)
        String valueFromSpecificProducer2;
    }

    static class ProducerWithDto implements ValuesProducer {
        public void init() {}

        @EmbeddedCalculatedPojo
        NestedDto nestedDto;

        @Override
        public Map<String, Object> getResult() {
            return Map.of(RESULT, nestedDto.valueFromProducer1);
        }
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class NestedDto {
        @ProducerResult(producer = Producer1.class)
        String valueFromProducer1;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class DtoWithSimpleComposition {
        public static final DtoWithSimpleComposition EXPECTED =
                new DtoWithSimpleComposition(DtoLvl1.EXPECTED, Producer2.RESULT_VALUE);

        @EmbeddedCalculatedPojo
        DtoLvl1 dtoLvl1;

        @ProducerResult(producer = Producer2.class)
        String providerValue;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class DtoLvl1 {
        public static final DtoLvl1 EXPECTED = new DtoLvl1(Producer1.RESULT_VALUE);

        @ProducerResult(producer = Producer1.class)
        String providerValue;
    }

    static class SpecificProducer2 extends AbstractProducer {
        public static final String RESULT_VALUE = "SpecificProducer2";

        public SpecificProducer2() {
            super(RESULT_VALUE);
        }
    }

    @RequiredArgsConstructor
    static class AbstractProducer implements ValuesProducer {
        final String valueToReturn;

        @Override
        public Map<String, Object> getResult() {
            return Map.of(ValuesProducer.RESULT, valueToReturn);
        }
    }

    static class Producer2 implements ValuesProducer {
        public static final String RESULT_VALUE = "producer2_result";

        @Override
        public Map<String, Object> getResult() {
            return Map.of(ValuesProducer.RESULT, RESULT_VALUE);
        }
    }

    static class Producer1 implements ValuesProducer {

        public static final String RESULT_VALUE = "producer1_result";

        @Override
        public Map<String, Object> getResult() {
            return Map.of(ValuesProducer.RESULT, RESULT_VALUE);
        }
    }
}
