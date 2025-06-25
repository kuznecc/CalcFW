package org.bober.calculation.impl;

import org.bober.calculation.impl.test_cases.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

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

        List<T> actual = CalculationFlowBuilder.buildClasses(testCaseClazz.getTargetClass(), springApplicationCtx, testCaseClazz.getInitialContexts());

        assertThat(actual).containsExactlyInAnyOrderElementsOf(testCaseClazz.getExpected());
    }

}
