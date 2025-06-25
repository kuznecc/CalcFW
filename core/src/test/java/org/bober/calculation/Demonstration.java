package org.bober.calculation;


import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.impl.AbstractValuesProducer;

import java.util.HashMap;
import java.util.Map;

@Deprecated
public class Demonstration {

    public static void main(String[] args) throws Exception {
        CalcFlow flow = CalcFlow.recursive();
        GuitaristDto guitarist = flow.produceClass(GuitaristDto.class);
        DrummerDto drummer = flow.produceClass(DrummerDto.class);
        System.out.println();
    }


    public static class DrummerDto {
        @ProducerResult(producer = MusicalInstrumentDrums.class, exp = "toUpperCase()")
        String instrument;

        @ProducerResult(producer = DrummerHitsPerSecond.class, expAlias = "h", exp = "#h * 60")
        Integer hitsPerMinute;
    }


    public static class GuitaristDto {
        @ProducerResult(producer = MusicalInstrumentGuitar.class, exp = "toUpperCase()")
        String instrument;

        @ProducerResult(producer = GuitarEffectsPedal.class, resultName = GuitarEffectsPedal.BOSS)
        String effectsPedal;
    }

    public static class DrummerHitsPerSecond extends AbstractValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult(3);
        }
    }

    public static class GuitarEffectsPedal extends AbstractValuesProducer {
        public static final String ELECTRO_HARMONIX = "Electro-Harmonix";
        public static final String BOSS = "boss";

        @Override
        protected Map<String, Object> produce() {
            HashMap<String, Object> result = new HashMap<>();
            result.put(ELECTRO_HARMONIX, "Electro-Harmonix B9");
            result.put(BOSS, "LiKe A BOSS M100500");
            return result;
        }
    }


    public static class MusicalInstrumentGuitar extends AbstractValuesProducer implements ValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult("Guitar");
        }
    }


    public static class MusicalInstrumentDrums extends AbstractValuesProducer implements ValuesProducer {
        @Override
        protected Map<String, Object> produce() {
            return wrapSingleResult("drums");
        }
    }

}
