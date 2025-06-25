package org.bober.calculation.impl;

import org.bober.calculation.impl.test_cases.*;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DependencyGraphUtilTest {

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
    public void shouldCreateReversedDependencyGraph(CalcFlowTestCase<?> testCaseClazz) {
        List<Class<?>> actual = DependencyGraphUtil.getReversedRelationGraph(testCaseClazz.getTargetClass());
        assertThat(actual).isEqualTo(testCaseClazz.expectedDependenciesList());
    }

}
