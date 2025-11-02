package org.bober.calculation.impl;

import lombok.experimental.UtilityClass;
import org.bober.calculation.api.annotation.ProducerResult;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class SpELProcessor {

    private final static ExpressionParser parser = new SpelExpressionParser();

    private final static Map<String, Expression> cachedExpressions = new HashMap<>();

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
