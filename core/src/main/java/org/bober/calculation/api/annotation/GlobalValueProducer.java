package org.bober.calculation.api.annotation;

import org.bober.calculation.api.ValuesProducer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This annotation claims that several calc cxt branches will share the same instance of ValueProvider.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface GlobalValueProducer {

    /**
     * *optional*
     * Calc ctx branches that have the same value of the specified value producer will get the same instance.
     */
    ProducerResult having() default @ProducerResult(producer = ValuesProducer.class);
}
