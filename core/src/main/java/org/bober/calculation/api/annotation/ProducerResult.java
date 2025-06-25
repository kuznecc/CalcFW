package org.bober.calculation.api.annotation;

import org.bober.calculation.api.ValuesProducer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Value Producer result reference
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.ANNOTATION_TYPE})
public @interface ProducerResult {
    String NO_EXPRESSION = "noExpression";
    String NO_EXP_ALIAS = "noExpressionAlias";

    Class<? extends ValuesProducer> producer();

    String resultName() default ValuesProducer.RESULT;

    /**
     * Spring SPELL expression that will be applied to the producer result before assigning of it to the field
     */
    String exp() default NO_EXPRESSION;

    /**
     * Custom alias that may be used within spell expression to reference to the producer result
     */
    String expAlias() default NO_EXP_ALIAS;

    @Deprecated
    boolean required() default true;
}