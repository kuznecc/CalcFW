package org.bober.calculation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bober.calculation.annotation.EmbeddedCalculatedPojo;
import org.bober.calculation.annotation.ProducerResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@ContextConfiguration(classes = {CalcFlowExecutorTest.DrumSetService.class, CalcFlowExecutor.class})
public class CalcFlowExecutorTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private CalcFlowExecutor sut;

    @DataProvider
    public static Object[][] cases() {
        return new Object[][] {
            {GuitaristDto.class, GuitaristDto.EXPECTED},
//            {DrummerDto.class, DrummerDto.EXPECTED},
            // {RockBandDto.class, RockBandDto.EXPECTED}, // todo: fix multi override on different branches
            //      adding overrides by field causes issues when few classes are providing overrides for the same field
            //          -->   need to use a `path to the field` as a key and match it
            //          here -> DependencyGraphUtil.detectsFieldValueProviderOverrides(...)
        };
    }

    @Test(dataProvider = "cases")
    public <T> void shouldBuildDto(Class<T> classToBuild, T expected) {
        List<T> actual = sut.produceClasses(classToBuild, List.of(Map.of()));
        assertThat(actual).containsExactly(expected);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RockBandDto {
        public static final RockBandDto EXPECTED = new RockBandDto(GuitaristDto.EXPECTED, DrummerDto.EXPECTED);

        @EmbeddedCalculatedPojo
        GuitaristDto guitarist;

        @EmbeddedCalculatedPojo
        DrummerDto drummer;
    }

    @AllArgsConstructor
    public static class DrummerDto {
        public static final DrummerDto EXPECTED =
                new DrummerDto(MusicalInstrumentDrums.RESULT_TO_RETURN.toUpperCase(), 180);

        @ProducerResult(producer =MusicalInstrumentDrums.class, exp = "toUpperCase()")
        String instrument;

        @ProducerResult(producer = DrummerHitsPerSecond.class, expAlias = "h", exp = "#h * 60")
        Integer hitsPerMinute;
    }

    @AllArgsConstructor
    public static class GuitaristDto {
        public static final GuitaristDto EXPECTED =
                new GuitaristDto(MusicalInstrumentGuitar.RESULT_TO_RETURN.toUpperCase(), GuitarEffectsPedal.BOSS_FX);

        @ProducerResult(producer = MusicalInstrumentGuitar.class, exp = "toUpperCase()")
        String instrument;

        @ProducerResult(producer = GuitarEffectsPedal.class, resultName = GuitarEffectsPedal.BOSS)
        String effectsPedal;
    }

    public static class DrumSetService {
        private UUID id;

        @PostConstruct
        public void init() {
            id = UUID.randomUUID();
        }
    }

    public static class DrummerHitsPerSecond extends AbstractValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(3);
        }
    }

    @Data
    public static class GuitarEffectsPedal extends AbstractValuesProducer {
        public static final String NORMAL = "Electro-Harmonix";
        public static final String BOSS = "boss";
        public static final String BOSS_FX = "LiKe A BOSS M100500";
        public static final String NORMAL_FX = "Electro-Harmonix B9";

        @Override
        protected Map<String, Object> produce() {
            return Map.of(NORMAL, NORMAL_FX, BOSS, BOSS_FX);
        }
    }

    public static class MusicalInstrumentGuitar extends AbstractValuesProducer implements MusicalInstrumentProducer {
        public static final String RESULT_TO_RETURN = "Guitar";

        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(RESULT_TO_RETURN);
        }
    }

    public static class MusicalInstrumentDrums extends AbstractValuesProducer implements MusicalInstrumentProducer {
        public static final String RESULT_TO_RETURN = "drums";

        @Autowired
        private DrumSetService drumSetService;

        @Override
        protected Map<String, Object> produce() {
            if (drumSetService == null || drumSetService.id == null) {
                throw new IllegalStateException("Spring bean '%s' isn't autowired or initialised."
                        .formatted(DrumSetService.class.getSimpleName()));
            }
            return wrapSingleResult(RESULT_TO_RETURN);
        }
    }

    public interface MusicalInstrumentProducer extends ValuesProducer {}
}
