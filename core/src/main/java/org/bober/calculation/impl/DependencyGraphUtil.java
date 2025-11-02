package org.bober.calculation.impl;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Stream;

import static java.util.function.Predicate.not;

@UtilityClass
class DependencyGraphUtil {

    private static final String CANT_BE_PROCESSED_ERR = "can`t be processed with calculation framework.";

    private static final Map<Class<?>, List<Class<?>>> classDependenciesCache = new HashMap<>();

    /**
     * Returns a list of field value provider classes involved in targetClass instance building process.
     * The list is ordered by the value providers initialization sequence.
     */
    public static List<Class<?>> getReversedRelationGraph(Class<?> clazz) {
        if (!classDependenciesCache.containsKey(clazz)) {
            List<Class<?>> dependencies = makeRelatedValueProducersSequence(clazz);
            classDependenciesCache.put(clazz, dependencies);
        }

        return classDependenciesCache.get(clazz);
    }

    private static List<Class<?>> makeRelatedValueProducersSequence(Class<?> clazz) {
        if (Object.class.equals(clazz)) {
            return List.of();
        }

        var dependencies = new LinkedHashSet<Class<?>>();

        extractProducerTypes(clazz).forEach(producerType -> {
            List<Class<?>> producerTypeDependencies = makeRelatedValueProducersSequence(producerType);
            dependencies.addAll(producerTypeDependencies);
            dependencies.add(producerType);
        });

        List<Field> classFields = FieldUtils.getAllFieldsList(clazz);
        for (Field field : classFields) {
            List<Class<?>> producersBelow = extractProducerTypes(field);
            producersBelow.forEach(producerType -> {
                validateCalcFrameworkAnnotationConflicts(field);

                List<Class<?>> producerTypeDependencies = makeRelatedValueProducersSequence(producerType);
                dependencies.addAll(producerTypeDependencies);
                dependencies.add(producerType);
            });
        }
        if (dependencies.stream().anyMatch(Class::isInterface)) {
            throw new IllegalStateException(clazz.getSimpleName() + " refers to interface instead of producer class.");
        }

        return List.copyOf(dependencies);
    }

    private static List<Class<?>> extractProducerTypes(Class<?> clazz) {
        if (clazz.isAnnotationPresent(GlobalValueProducer.class)) {
            var havingProducer = clazz.getAnnotation(GlobalValueProducer.class).having().producer();

            if (!ValuesProducer.class.equals(havingProducer)) {
                return List.of(havingProducer);
            }
        }
        return List.of();
    }

    private static List<Class<?>> extractProducerTypes(Field field) {
        if (field.isAnnotationPresent(EmbeddedPojo.class)) {
            return List.of(field.getType());
        }
        Class<?> producer = null;
        if (field.isAnnotationPresent(ProducerResult.class)) {
            producer = field.getAnnotation(ProducerResult.class).producer();
        }
        Class<?> havingProducer = null;
        Class<?> resultPojo = null;
        if (field.isAnnotationPresent(ProducerResultCollection.class)) {
            ProducerResultCollection prc = field.getAnnotation(ProducerResultCollection.class);
            producer = prc.result().producer();
            havingProducer = prc.having().producer();
            resultPojo = prc.resultPojo();
            validateAssignedPojoType(field, resultPojo);
        }
        Class<?> groupByPojo = null;
        Class<?> groupByProducer = null;
        if (field.isAnnotationPresent(ProducerResultMap.class)) {
            var prm = field.getAnnotation(ProducerResultMap.class);
            producer = prm.value().producer();
            havingProducer = prm.having().producer();
            groupByPojo = prm.keyPojo();
            validateAssignedPojoType(field, groupByPojo);
            groupByProducer = prm.key().producer();
        }
        return Stream.of(producer, resultPojo, havingProducer, groupByProducer, groupByPojo)
                .filter(Objects::nonNull)
                .filter(not(ValuesProducer.class::equals))
                .toList();
    }

    private static void validateAssignedPojoType(Field field, Class<?> groupByPojo) {
        if (!groupByPojo.isInterface() && ValuesProducer.class.isAssignableFrom(groupByPojo)) {
            throw new IllegalStateException(
                    ("Producer has been assigned as a PoJo. Field [%s.%s] " + CANT_BE_PROCESSED_ERR)
                            .formatted(field.getDeclaringClass().getSimpleName(), field.getName()));
        }
    }

    private static void validateCalcFrameworkAnnotationConflicts(Field field) {
        if (field.isAnnotationPresent(ProducerResult.class)
                && field.getDeclaringClass().isAnnotationPresent(GlobalValueProducer.class)) {
            var targetProducer = field.getAnnotation(ProducerResult.class).producer();
            if (!targetProducer.isAnnotationPresent(GlobalValueProducer.class)) {
                throw new IllegalStateException(("Global value producer should import results or from another "
                                + "global producer or from all calc context branches. Field [%s.%s] "
                                + CANT_BE_PROCESSED_ERR)
                        .formatted(field.getDeclaringClass().getSimpleName(), field.getName()));
            }
        }
        if (field.isAnnotationPresent(ProducerResultCollection.class)
                && !(field.getType().isAssignableFrom(List.class)
                        || field.getType().isAssignableFrom(Set.class))) {
            throw new IllegalStateException(("Imported values from all calc context branches "
                            + "should be assigned to List or Set. field [%s.%s] " + CANT_BE_PROCESSED_ERR)
                    .formatted(field.getDeclaringClass().getSimpleName(), field.getName()));
        }
        if (Modifier.isStatic(field.getModifiers())) {
            throw new IllegalStateException(("Static field [%s.%s] " + CANT_BE_PROCESSED_ERR)
                    .formatted(field.getDeclaringClass().getSimpleName(), field.getName()));
        }
        if (Modifier.isFinal(field.getModifiers())) {
            throw new IllegalStateException(("Final field [%s.%s] " + CANT_BE_PROCESSED_ERR)
                    .formatted(field.getDeclaringClass().getSimpleName(), field.getName()));
        }
        if (Autowired.class.isAssignableFrom(field.getType())) {
            throw new IllegalStateException(("Spring managed field [%s.%s] " + CANT_BE_PROCESSED_ERR)
                    .formatted(field.getDeclaringClass().getSimpleName(), field.getName()));
        }
    }

}
