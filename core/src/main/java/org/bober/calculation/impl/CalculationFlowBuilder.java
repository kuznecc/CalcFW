package org.bober.calculation.impl;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.api.annotation.GlobalValueProducer;
import org.bober.calculation.api.annotation.ProducerResult;
import org.springframework.context.ApplicationContext;

import java.util.List;
import java.util.Objects;

@Slf4j
@UtilityClass
public class CalculationFlowBuilder {

    public static <T> List<T> buildClasses(
            Class<T> targetDtoClass,
            ApplicationContext springCtx,
            List<List<? extends ValuesProducer>> initialStateForSiblingCalcContext) {
        List<CalcContext> siblingContexts =
                initialStateForSiblingCalcContext.stream().map(CalcContext::new).toList();

        List<Class<?>> dependenciesReversedSequence = DependencyGraphUtil.getReversedRelationGraph(targetDtoClass);

        for (Class<?> producerClass : dependenciesReversedSequence) {

            for (CalcContext targetContext : siblingContexts) {
                if (targetContext.contains(producerClass)) {
                    continue;
                }

                Object instance = makeInstance(producerClass, springCtx, targetContext, siblingContexts);

                if (producerClass.isAnnotationPresent(GlobalValueProducer.class)) {
                    var gvp = producerClass.getAnnotation(GlobalValueProducer.class);
                    siblingContexts.stream()
                            .filter(siblingCtx -> assertHavingProducerResultMatch(targetContext, siblingCtx, gvp))
                            .forEach(ctx -> ctx.put(instance));
                } else {
                    targetContext.put(instance);
                }
            }
        }

        return siblingContexts.stream()
                .map(branchCtx -> makeInstance(targetDtoClass, springCtx, branchCtx, siblingContexts))
                .toList();
    }

    private static boolean assertHavingProducerResultMatch(
            CalcContext one, CalcContext other, GlobalValueProducer gvp) {
        ProducerResult having = gvp.having();
        if (having.producer().isInterface()) {
            return true;
        }
        var thisResult = one.getProducerResult(having.producer(), having.resultName(), having.exp(), having.expAlias());
        var siblingResult =
                other.getProducerResult(having.producer(), having.resultName(), having.exp(), having.expAlias());
        return Objects.equals(thisResult, siblingResult);
    }

    @SneakyThrows
    private static <T> T makeInstance(
            Class<T> clazz, ApplicationContext springCtx, CalcContext calcCtx, List<CalcContext> siblingContexts) {
        T instance = instantiateBean(clazz, springCtx);
        calcCtx.injectDependencies(instance, siblingContexts);
        return instance;
    }

    private static <T> T instantiateBean(Class<T> targetDtoClass, ApplicationContext springCtxForBeansInitialisation) {
        var beanFactory = springCtxForBeansInitialisation.getAutowireCapableBeanFactory();
        T bean = beanFactory.createBean(targetDtoClass);
        beanFactory.autowireBean(bean);
        return bean;
    }
}
