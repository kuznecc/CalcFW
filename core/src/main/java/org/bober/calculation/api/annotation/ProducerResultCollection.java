package org.bober.calculation.api.annotation;

import org.bober.calculation.api.ValuesProducer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a collection of a value producer results.
 * Annotated fields should expect List of Set.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ProducerResultCollection {

    /**
     * Declaration of the value producer results to be collected
     */
    ProducerResult result() default @ProducerResult(producer = ValuesProducer.class);

    /**
     * Declaration of the PoJo to be collected
     */
    Class<?> resultPojo() default ValuesProducer.class;

    /**
     * *optional*
     * Constrains the list of calc ctx branches that will provide a value to the final collection.
     * Only calc ctx branches with the same value of the specified value producer will be considered.
     */
    ProducerResult having() default @ProducerResult(producer = ValuesProducer.class);
}
