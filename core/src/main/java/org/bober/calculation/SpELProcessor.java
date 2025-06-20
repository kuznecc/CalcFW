package org.bober.calculation;

import org.bober.calculation.annotation.ProducerResult;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;


public class SpELProcessor {

    private static ExpressionParser parser = new SpelExpressionParser();

    private static Map<String, Expression> cachedExpressions = new HashMap<>();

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

        return vpr.expAlias().equals(ProducerResult.NO_EXP_ALIAS)
                ? evaluateSpelExpression(result, vpr.exp())
                : evaluateSpelExpression(vpr.expAlias(), result, vpr.exp());
    }

    public static Object evaluateSpelExpression(Object obj, String expression) {
        return getExpression(expression).getValue(obj);
    }

    public static Object evaluateSpelExpression(String alias, Object object, String expression) {
        StandardEvaluationContext spelCtx = new StandardEvaluationContext();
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
