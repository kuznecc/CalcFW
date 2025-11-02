package org.bober.calculation;

import lombok.*;
import lombok.experimental.UtilityClass;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.*;
import org.bober.calculation.impl.AbstractValuesProducer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CalcFlowExecutorTest {

    private AnnotationConfigApplicationContext springAppCtx;
    private CalcFlowExecutor calcFlowExecutor;

    @BeforeClass
    public void beforeClass() {
        springAppCtx = new AnnotationConfigApplicationContext();
        springAppCtx.refresh();
        calcFlowExecutor = new CalcFlowExecutor(springAppCtx);
    }

    @Test
    public void shouldWork_SimpleFlow() {
        var actual = calcFlowExecutor.produceOne(SimpleTest.TestDto.class, List.of());
        assertThat(actual).isEqualTo(SimpleTest.EXPECTED);
    }

    @Test
    public void shouldWork_SiblingBranches() {
        var actual = calcFlowExecutor.produce(SiblingCase.TestDto.class, SiblingCase.INITIAL_CONTEXTS);
        assertThat(actual).isEqualTo(SiblingCase.EXPECTED);
    }

    @UtilityClass
    static class SiblingCase {

        public static final List<List<? extends ValuesProducer>> INITIAL_CONTEXTS = List.of(
                List.of(new SiblingCase.RegionUserDataProvider("UA", List.of(
                        new SiblingCase.UserTransactionDto(1, 3),
                        new SiblingCase.UserTransactionDto(2, 4),
                        new SiblingCase.UserTransactionDto(3, 5)
                ))),
                List.of(new SiblingCase.RegionUserDataProvider("US", List.of(
                        new SiblingCase.UserTransactionDto(5, 7),
                        new SiblingCase.UserTransactionDto(6, 1)
                ))),
                List.of(new SiblingCase.RegionUserDataProvider("DE", List.of(
                        new SiblingCase.UserTransactionDto(7, 9),
                        new SiblingCase.UserTransactionDto(8, 8),
                        new SiblingCase.UserTransactionDto(9, 2)
                ))));

        private static final Map<String, Integer> EXPECTED_AMOUNT_BY_COUNTRY = Map.of("UA", 12, "US", 8, "DE", 19);
        
        public static final List<TestDto> EXPECTED = List.of(
                new SiblingCase.TestDto("UA", 3, 12, 8, EXPECTED_AMOUNT_BY_COUNTRY),
                new SiblingCase.TestDto("US", 2, 8, 8, EXPECTED_AMOUNT_BY_COUNTRY),
                new SiblingCase.TestDto("DE", 3, 19, 8, EXPECTED_AMOUNT_BY_COUNTRY)
        );

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        static class TestDto {
            @ProducerResult(producer = RegionUserDataProvider.class, resultName = RegionUserDataProvider.COUNTRY_CODE)
            String countryCode;
            @ProducerResult(producer = CountryUserStatsProvider.class, resultName = CountryUserStatsProvider.QTY)
            Integer countryUsersQty;
            @ProducerResult(producer = CountryUserStatsProvider.class, resultName = CountryUserStatsProvider.AMOUNT)
            Integer countryUsersAmount;
            @ProducerResult(producer = GlobalUserQtyProvider.class)
            Integer globalUsersQty;
            @ProducerResultMap(
                    key = @ProducerResult(producer = RegionUserDataProvider.class, resultName = RegionUserDataProvider.COUNTRY_CODE),
                    value = @ProducerResult(producer = CountryUserStatsProvider.class, resultName = CountryUserStatsProvider.AMOUNT)
            )
            Map<String, Integer> totalUserAmountsByCountry;
        }

        @GlobalValueProducer
        static class GlobalUserQtyProvider extends AbstractValuesProducer {

            @ProducerResultCollection(
                    result = @ProducerResult(producer = RegionUserDataProvider.class, resultName = RegionUserDataProvider.USER_TRANSACTIONS)
            )
            List<List<UserTransactionDto>> allCountryUserTransactions;

            @Override
            protected Map<String, Object> produce() {
                Integer userQty = allCountryUserTransactions.stream()
                        .mapToInt(List::size)
                        .sum();
                return wrapSingleResult(userQty);
            }
        }

        @GlobalValueProducer(having = @ProducerResult(producer = RegionUserDataProvider.class, resultName = RegionUserDataProvider.COUNTRY_CODE))
        static class CountryUserStatsProvider extends AbstractValuesProducer {
            public static final String QTY = "qty";
            public static final String AMOUNT = "amount";

            @ProducerResultCollection(
                    having = @ProducerResult(producer = RegionUserDataProvider.class, resultName = RegionUserDataProvider.COUNTRY_CODE),
                    result = @ProducerResult(producer = RegionUserDataProvider.class, resultName = RegionUserDataProvider.USER_TRANSACTIONS)
            )
            List<List<UserTransactionDto>> allCountryUserTransactions;

            @Override
            protected Map<String, Object> produce() {
                Integer totalUserQty = allCountryUserTransactions.stream()
                        .mapToInt(List::size)
                        .sum();
                Integer totalTxAmount = allCountryUserTransactions.stream()
                        .flatMap(List::stream)
                        .mapToInt(UserTransactionDto::getTxAmount)
                        .sum();
                return Map.of(QTY, totalUserQty, AMOUNT, totalTxAmount);
            }
        }

        @RequiredArgsConstructor
        static class RegionUserDataProvider extends AbstractValuesProducer {

            public static final String COUNTRY_CODE = "countryCode";

            public static final String USER_TRANSACTIONS = "userTransactions";
            private final String countryCode;

            private final List<UserTransactionDto> userTransactions;
            @Override
            protected Map<String, Object> produce() {
                return Map.of(COUNTRY_CODE, countryCode, USER_TRANSACTIONS, userTransactions);
            }

        }
        @Value
        static class UserTransactionDto {
            int userId;
            Integer txAmount;
        }

    }

    @UtilityClass
    static class SimpleTest {
        public static final TestDto EXPECTED = new TestDto(
                SimpleTest.ProducerA.RESULT,
                SimpleTest.ProducerC.RESULT,
                new SimpleTest.EmbeddedTestPojo(SimpleTest.ProducerB.RESULT, SimpleTest.ProducerC.RESULT),
                42
        );

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        static class TestDto {
            @ProducerResult(producer = ProducerA.class)
            String aResult;
            @ProducerResult(producer = ProducerC.class)
            String cResult;
            @EmbeddedPojo
            EmbeddedTestPojo embeddedTestPojo;
            @org.springframework.beans.factory.annotation.Value("#{40+2}") // Spring SpEL expression
            Integer springSpellResult;
        }

        static class ProducerA extends AbstractValuesProducer {
            public static final String RESULT = "producer A result";

            @Override
            protected Map<String, Object> produce() {
                return wrapSingleResult(RESULT);
            }
        }

        static class ProducerB extends AbstractValuesProducer {
            public static final String RESULT = "producer A result";

            @Override
            protected Map<String, Object> produce() {
                return wrapSingleResult(RESULT);
            }
        }

        static class ProducerC extends AbstractValuesProducer {
            private static final String OWN_RESULT = "producer C result";
            public static final String RESULT = String.join(",", ProducerA.RESULT, ProducerB.RESULT, ProducerC.OWN_RESULT);

            @Override
            protected Map<String, Object> produce() {
                return wrapSingleResult(RESULT);
            }
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        static class EmbeddedTestPojo {
            @ProducerResult(producer = ProducerB.class)
            String bResult;
            @ProducerResult(producer = ProducerC.class)
            String cResult;
        }
    }
}