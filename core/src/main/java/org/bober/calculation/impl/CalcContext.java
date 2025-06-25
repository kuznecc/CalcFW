package org.bober.calculation.impl;

import lombok.SneakyThrows;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.bober.calculation.api.exception.CalcFlowException;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.EmbeddedCalculatedPojo;
import org.bober.calculation.api.annotation.ProducerResult;
import org.bober.calculation.api.annotation.ProducerResultCollection;
import org.bober.calculation.api.annotation.ProducerResultMap;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;
import static org.bober.calculation.impl.SpELProcessor.evaluateSpelExpression;

class CalcContext {

    private final Map<Class<?>, Object> ctxMap;

    public CalcContext(Map<Class<?>, Object> initialCtx) {
        this.ctxMap = new HashMap<>(initialCtx);
    }

    public boolean contains(Class<?> clazz) {
        return ctxMap.containsKey(clazz);
    }

    public <T> T get(Class<T> clazz) {
        return tryGet(clazz).orElseThrow(() -> new IllegalStateException("An instance of " + clazz + " was not found"));
    }

    public <T> Optional<T> tryGet(Class<T> clazz) {
        return Optional.ofNullable(ctxMap.get(clazz)).map(clazz::cast);
    }

    public <T extends ValuesProducer> Object getProducerResult(
            Class<T> clazz, String resultName, String exp, String expAlias) {
        T producerInstance = get(clazz);
        return getValueProviderResult(producerInstance, resultName, exp, expAlias);
    }

    public void injectDependencies(Object objectToInject, List<CalcContext> siblingContexts) throws CalcFlowException {
        List<Field> classFieldsWithRespectToParents = FieldUtils.getAllFieldsList(objectToInject.getClass());

        for (Field field : classFieldsWithRespectToParents) {
            injectValueToField(objectToInject, field, siblingContexts);
        }
    }

    private void injectValueToField(Object instance, Field field, List<CalcContext> siblingCalcContexts)
            throws CalcFlowException {
        Object newFieldValue;

        try {
            if (field.isAnnotationPresent(EmbeddedCalculatedPojo.class)) {
                newFieldValue = getEmbeddedPojoValue(field, this);
            } else if (field.isAnnotationPresent(ProducerResult.class)) {
                newFieldValue = getProducerResultValue(field, this);
            } else if (field.isAnnotationPresent(ProducerResultCollection.class)) {
                newFieldValue = getProducerResultValueCollection(field, this, siblingCalcContexts);
            } else if (field.isAnnotationPresent(ProducerResultMap.class)) {
                newFieldValue = getProducerResultValueMap(field, this, siblingCalcContexts);
            } else {
                return;
            }
        } catch (Exception e) {
            throw new CalcFlowException("Can't prepare a value for a field " + field, e);
        }

        assignValueToField(instance, field, newFieldValue);
    }

    private static Object getProducerResultValueMap(
            Field field, CalcContext thisContext, List<CalcContext> siblingContexts) {
        var vpm = field.getAnnotation(ProducerResultMap.class);
        ProducerResult result = vpm.result();

        Predicate<CalcContext> havingPredicate = makeHavingPredicate(field, thisContext);
        Predicate<Object> distinctProducerInstancesPredicate = distinctInstancesPredicate();

        Map<Object, Object> map = siblingContexts.stream()
                .filter(havingPredicate)
                .map(ctx -> Pair.of(
                        producerResultMapKeyFunction(field, vpm).apply(ctx), (ValuesProducer) ctx.get(result.producer())))
                .filter(pair -> distinctProducerInstancesPredicate.test(pair.getValue()))
                .collect(toMap(
                        Pair::getKey,
                        pair -> getValueProviderResult(
                                pair.getValue(), result.resultName(), result.exp(), result.expAlias())));
        return map;
    }

    private static Function<CalcContext, Object> producerResultMapKeyFunction(Field field, ProducerResultMap vpm) {
        if (!vpm.groupByPojo().isInterface()) {
            return branchCxt -> branchCxt.get(vpm.groupByPojo());
        }
        var keyProducerType = vpm.groupBy().producer();
        return branchCxt -> {
            var keyProducer = (ValuesProducer) branchCxt.get(keyProducerType);
            return getValueProviderResult(keyProducer, vpm.groupBy().resultName(), null, null);
        };
    }

    @SneakyThrows
    private static Predicate<Object> distinctInstancesPredicate() {
        var objectHashMethod = Object.class.getMethod("hashCode");
        var seen = new HashSet<>();
        return producer -> {
            Object rawObjectHash = ReflectionUtils.invokeMethod(objectHashMethod, producer);
            return seen.add(rawObjectHash);
        };
    }

    private static Object getProducerResultValueCollection(
            Field field, CalcContext thisContext, List<CalcContext> siblingContexts) {
        var vpc = field.getAnnotation(ProducerResultCollection.class);

        Predicate<CalcContext> havingPredicate = makeHavingPredicate(field, thisContext);
        Predicate<Object> distinctProducerInstancesPredicate = distinctInstancesPredicate();

        Stream<Object> resultsStream;
        if (!vpc.resultPojo().isInterface()) {
            resultsStream = siblingContexts.stream()
                    .filter(havingPredicate)
                    .<Object>map(branchCxt -> branchCxt.get(vpc.resultPojo()))
                    .filter(distinctProducerInstancesPredicate);
        } else {
            ProducerResult result = vpc.result();
            resultsStream = siblingContexts.stream()
                    .filter(havingPredicate)
                    .map(branchCxt -> (ValuesProducer) branchCxt.get(result.producer()))
                    .filter(distinctProducerInstancesPredicate)
                    .map(producerFromBranch -> getValueProviderResult(
                            producerFromBranch, result.resultName(), result.exp(), result.expAlias()));
        }

        if (field.getType().isAssignableFrom(List.class)) {
            return resultsStream.toList();
        }
        if (field.getType().isAssignableFrom(Set.class)) {
            return resultsStream.collect(Collectors.toUnmodifiableSet());
        }
        throw new RuntimeException("Unsupported expected type: " + field.getType());
    }

    private static Predicate<CalcContext> makeHavingPredicate(Field field, CalcContext thisContext) {
        ProducerResult havingAnnotation;

        if (field.isAnnotationPresent(ProducerResultCollection.class)) {
            var vpc = field.getAnnotation(ProducerResultCollection.class);
            havingAnnotation = vpc.having();
        } else if (field.isAnnotationPresent(ProducerResultMap.class)) {
            var vpm = field.getAnnotation(ProducerResultMap.class);
            havingAnnotation = vpm.having();
        } else {
            return x -> true;
        }

        if (havingAnnotation.producer().isInterface()) {
            return x -> true;
        }

        var havingProducer = (ValuesProducer) thisContext.get(havingAnnotation.producer());
        var expectedHavingValue = getValueProviderResult(havingProducer, havingAnnotation.resultName(), null, null);

        return ctx -> {
            var ctxProducer = (ValuesProducer) ctx.get(havingAnnotation.producer());
            var ctxProducerResult = ctxProducer.getResult().get(havingAnnotation.resultName());
            return expectedHavingValue.equals(ctxProducerResult);
        };
    }

    private static Object getProducerResultValue(Field field, CalcContext targetContext) {
        ProducerResult vpr = field.getAnnotation(ProducerResult.class);
        var valuesProducer = (ValuesProducer) targetContext.get(vpr.producer());
        return getValueProviderResult(valuesProducer, vpr.resultName(), vpr.exp(), vpr.expAlias());
    }

    private static Object getEmbeddedPojoValue(Field field, CalcContext targetContext) {
        return targetContext.get(field.getType());
    }

    private static void assignValueToField(Object instance, Field field, Object newFieldValue)
            throws CalcFlowException {
        try {
            if (!field.canAccess(instance)) {
                field.setAccessible(true);
            }

            field.set(instance, newFieldValue);
        } catch (IllegalAccessException e) {
            String msg = String.format("Can't assign a new value to the field %s.%s. Value to assign : %s"
                    .formatted(instance.getClass().getSimpleName(), field.getName(), newFieldValue));
            throw new CalcFlowException(msg, e);
        }
    }

    private static Object getValueProviderResult(
            ValuesProducer producer, String resultName, String exp, String expAlias) {
        if (!producer.getResult().containsKey(resultName)) {
            String producerClass = producer.getClass().getSimpleName();
            throw new IllegalStateException(
                    "An instance of " + producerClass + " doesn't contain result with name " + resultName);
        }
        var resultValue = producer.getResult().get(resultName);
        return getValueProviderResult(resultValue, exp, expAlias);
    }

    private static Object getValueProviderResult(Object value, String expr, String expAlias) {
        var hasNoSpellExpression = ProducerResult.NO_EXPRESSION.equals(expr) || expr == null;

        return hasNoSpellExpression ? value : evaluateSpelExpression(expAlias, value, expr);
    }

    public void put(Object value) {
        ctxMap.put(value.getClass(), value);
    }
}
