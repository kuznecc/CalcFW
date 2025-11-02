
package org.bober.calculation.performance;

import org.bober.calculation.CalcFlowExecutor;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.openjdk.jmh.annotations.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static java.util.Collections.singletonMap;

public class Benchmark_SimpleDto {

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    @Warmup(iterations = 4)
    @Fork(1)
    public Object recursion() {
        var springAppCtx = new AnnotationConfigApplicationContext();
        springAppCtx.refresh();
        var calcFlowExecutor = new CalcFlowExecutor(springAppCtx);
        return calcFlowExecutor.produceOne(Dto.class, List.of());
    }

    public static class Dto {
        @ProducerResult(producer = Producer.class)
        public String producerResult;
    }

    public static class Producer implements ValuesProducer {
        @ProducerResult(producer = Producer1.class)
        public String externalResult;

        @Override
        public Map<String, Object> getResult() {
            return singletonMap(RESULT, (Object) externalResult);
        }
    }

    public static class Producer1 implements ValuesProducer {
        @ProducerResult(producer = Producer2.class)
        public String externalResult;

        @Override
        public Map<String, Object> getResult() {
            return singletonMap(RESULT, (Object) externalResult);
        }
    }

    public static class Producer2 implements ValuesProducer {
        @ProducerResult(producer = Producer3.class)
        public String externalResult;

        @Override
        public Map<String, Object> getResult() {
            return singletonMap(RESULT, (Object) externalResult);
        }
    }

    public static class Producer3 implements ValuesProducer {
        @ProducerResult(producer = Producer4.class)
        public String externalResult;

        @Override
        public Map<String, Object> getResult() {
            return singletonMap(RESULT, (Object) externalResult);
        }
    }

    public static class Producer4 implements ValuesProducer {
        @Override
        public Map<String, Object> getResult() {
            return singletonMap(RESULT, "value");
        }
    }

}
