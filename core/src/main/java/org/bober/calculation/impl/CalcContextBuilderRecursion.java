package org.bober.calculation.impl;

import org.bober.calculation.CalcContextBuilder;
import org.bober.calculation.CalcFlowException;
import org.bober.calculation.ContextBuilderUtil;
import org.bober.calculation.ValuesProducer;
import org.bober.calculation.annotation.ProducerResult;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// todo: do we need to process @PrepareValuesProducer on @ValuesProducerResult
// todo: add caching of dto and producers structure to eliminate redundant on fields iteration
// todo: ? add loggers ?
@Deprecated
public class CalcContextBuilderRecursion implements CalcContextBuilder {

    @Override
    public <T> T buildClass(Class<T> clazz, ApplicationContext springAppCtx, Map<Class, Object> preparedProducersCtx) {
        Map<Class, Object> producersCtx = preparedProducersCtx != null ? preparedProducersCtx : new HashMap<>();

        try {
            instantiateClassesRecursivelyAndWireResults(clazz, springAppCtx, producersCtx);
        } catch (CalcFlowException e) {
            String msg = String.format("Error due building class %s", clazz.getName());
            throw new RuntimeException(msg, e);
        }

        return (T) producersCtx.get(clazz);
    }

    private void instantiateClassesRecursivelyAndWireResults(Class clazz, ApplicationContext springAppCtx,
                                                             Map<Class, Object> ctx)
            throws CalcFlowException {
        if (ctx.containsKey(clazz)) {
            return;
        }

        Object instance;
        try {
            instance = ContextBuilderUtil.makeNewInstance(clazz, springAppCtx);
            List<Field> classFieldsWithRespectToParents = ContextBuilderUtil.fetchClassFields(clazz);
            for (Field field : classFieldsWithRespectToParents) {
                if (field.isAnnotationPresent(ProducerResult.class)) {
                    Class<? extends ValuesProducer> producerClass = field.getAnnotation(ProducerResult.class).producer();

                    instantiateClassesRecursivelyAndWireResults(producerClass, springAppCtx, ctx);

                    ContextBuilderUtil.passProducerResultToField(instance, field, ctx);
                }
            }
        } catch (CalcFlowException e) {
            String msg = String.format("instantiation %s", clazz.getName());
            throw new CalcFlowException(msg,e);
        }

        ContextBuilderUtil.putInstanceToCtx(instance, ctx);
    }




}
