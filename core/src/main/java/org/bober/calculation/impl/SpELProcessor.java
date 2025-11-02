package org.bober.calculation.impl;

import lombok.experimental.UtilityClass;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class SpELProcessor {

    private final static ExpressionParser parser = new SpelExpressionParser();

    private final static Map<String, Expression> cachedExpressions = new HashMap<>();

    public static boolean isItSpelOnFieldDetected(Field field) {
        ProducerResult vpr = field.getAnnotation(ProducerResult.class);
        return vpr != null && vpr.producer() != null && vpr.resultName() != null
                && vpr.exp() != null && !vpr.exp().equals(ProducerResult.NO_EXPRESSION);
    }

    public static Object evaluateSpelExpression(Field field, Map producersCtx) {
        if (!isItSpelOnFieldDetected(field) && producersCtx == null) {
            return null;
        }

        ProducerResult vpr = field.getAnnotation(ProducerResult.class);
        ValuesProducer producer = (ValuesProducer) producersCtx.get(vpr.producer());
        Object result = producer.getResult().get(vpr.resultName());

        if (result == null) {
            return null;
        }

        return evaluateSpelExpression(vpr.expAlias(), result, vpr.exp());
    }

    public static Object evaluateSpelExpression(String alias, Object object, String expression) {
        if (alias.equals(ProducerResult.NO_EXP_ALIAS)) {
            return getExpression(expression).getValue(object);
        }

        var spelCtx = new StandardEvaluationContext();
        spelCtx.setVariable(alias, object);
        return getExpression(expression).getValue(spelCtx);
    }

    private static Expression getExpression(String expression) {
        if (!cachedExpressions.containsKey(expression)) {
            cachedExpressions.put(expression, parser.parseExpression(expression));
        }
        return cachedExpressions.get(expression);
    }
}
