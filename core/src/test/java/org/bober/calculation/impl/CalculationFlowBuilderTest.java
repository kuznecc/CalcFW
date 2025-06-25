package org.bober.calculation.impl;

import org.bober.calculation.impl.test_cases.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;

public class CalculationFlowBuilderTest {

    @DataProvider
    public static Object[][] cases() {
        return new Object[][]{
                {new ProducerResultTestCase()},
                {new ProducerResultWithSpellTestCase()},
                {new DtoClassInheritanceTestCase()},
                {new ProducerResultWithInitialCtxTestCase()},
                {new ProducerResultTypesTestCase()},
                {new EmbeddedPojoTestCase()},
                {new CalcCtxWithSiblingBranchesTestCase()},
                {new GlobalProducersTestCase()},
                {new ProducerResultCollectionTestCase()},
                {new ProducerResultMapTestCase()},
                {new AutowireSpringBeanTestCase()},
        };
    }

    @Test(dataProvider = "cases")
    public <T> void shouldBuild(CalcFlowTestCase<T> testCaseClazz) {
        var springApplicationCtx = new AnnotationConfigApplicationContext(testCaseClazz.getInitialSpringConfig());

        List<Map<Class<?>, Object>> initialCtx = testCaseClazz.getInitialContext().stream()
                .map(ctx -> {
                    Map<Class<?>, Object> ctxMap = ctx.stream().collect(toMap(Object::getClass, it -> it));
                    return ctxMap;
                })
                .toList();

        List<T> actual = CalculationFlowBuilder.buildClasses(testCaseClazz.getTargetClass(), springApplicationCtx, initialCtx);
        assertThat(actual).containsExactlyInAnyOrderElementsOf(testCaseClazz.getExpected());
    }

}
