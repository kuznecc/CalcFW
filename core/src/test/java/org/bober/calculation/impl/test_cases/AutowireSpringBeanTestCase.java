package org.bober.calculation.impl.test_cases;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;

import java.util.List;

public class AutowireSpringBeanTestCase extends CalcFlowTestCase<AutowireSpringBeanTestCase.TestCase> {

    public static final String TEST_BEAN_NAME = "test bean name";
    public static final String TEST_SPRING_VALUE = "test spring value";

    @Override
    public Class<TestCase> getTargetClass() {
        return TestCase.class;
    }

    @Override
    public List<TestCase> getExpected() {
        return List.of(new TestCase(TEST_SPRING_VALUE));
    }

    @Override
    public List<Class<?>> expectedDependenciesList() {
        return List.of();
    }

    @Override
    public List<List<? extends AbstractValuesProducer>> getInitialContext() {
        return List.of(List.of());
    }

    @Override
    public Class<?> getInitialSpringConfig() {
        return TestSpringConfig.class;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TestCase {
        @Autowired
        @Qualifier(TEST_BEAN_NAME)
        private String autowiredSpringBean;
    }

    static class TestSpringConfig {
        @Bean(name = TEST_BEAN_NAME)
        public String testSpringBean() {
            return TEST_SPRING_VALUE;
        }
    }

}
