package org.bober.calculation;

import org.bober.calculation.api.CalcContextBuilder;
import org.bober.calculation.impl.CalcContextBuilderParallelRecursion;
import org.bober.calculation.impl.CalcContextBuilderRecursion;
import org.bober.calculation.impl.test_cases.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class OldImplsTest {

    private static List<? extends CalcContextBuilder> legacyCtxBuilders = List.of(
            new CalcContextBuilderRecursion(),
            new CalcContextBuilderParallelRecursion()
//            new CalcContextBuilderGraph()
    );

    private static List<? extends CalcFlowTestCase<?>> testCases = List.of(
            new ProducerResultTestCase(),
            new ProducerResultWithSpellTestCase(),
            new DtoClassInheritanceTestCase(),
            new ProducerResultWithInitialCtxTestCase(),
            new ProducerResultTypesTestCase(),
            new AutowireSpringBeanTestCase()
    );

    @DataProvider
    public static Object[][] cases() {
        return legacyCtxBuilders.stream()
                .flatMap(builder -> testCases.stream()
                        .map(testCase -> new Object[]{builder, testCase}))
                .toArray(Object[][]::new);
    }

    @Test(dataProvider = "cases")
    @SuppressWarnings("unchecked")
    public <T> void shouldBuild(CalcContextBuilder builder, CalcFlowTestCase<T> testCaseClazz) {
        var springApplicationCtx = new AnnotationConfigApplicationContext(testCaseClazz.getInitialSpringConfig());

        List<T> actual = testCaseClazz.getInitialContexts().stream()
                .map(ctx -> {
                    Map<Class, Object> ctxMap = new HashMap<>();
                    for (Object obj : ctx) {
                        ctxMap.put(obj.getClass(), obj);
                    }
                    return builder.buildClass(testCaseClazz.getTargetClass(), springApplicationCtx, ctxMap);
                })
                .toList();

        assertThat(actual).containsExactlyInAnyOrderElementsOf(testCaseClazz.getExpected());
    }

}
