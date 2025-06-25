package org.bober.calculation.api.annotation;

import org.bober.calculation.api.ValuesProducer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares grouped of a value producer results collection by provider result or PoJo.
 * Annotated fields should expect Map.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ProducerResultMap {

    /**
     * Declaration of the value producer results to be collected
     */
    ProducerResult result();

    /**
     * Declaration of the value producer results that will be used as GroupingBy parameter.
     */
    ProducerResult groupBy() default @ProducerResult(producer = ValuesProducer.class);

    /**
     * Declaration of the PoJo that will be used as GroupingBy parameter.
     */
    Class<?> groupByPojo() default ValuesProducer.class;

    /**
     * *optional*
     * Constrains the list of calc ctx branches that will provide a value to the final collection.
     * Only calc ctx branches with the same value of the specified value producer will be considered.
     */
    ProducerResult having() default @ProducerResult(producer = ValuesProducer.class);
}
