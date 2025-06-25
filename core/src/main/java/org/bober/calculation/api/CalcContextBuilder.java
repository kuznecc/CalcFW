package org.bober.calculation.api;

import java.util.Map;

import org.springframework.context.ApplicationContext;

@Deprecated
public interface CalcContextBuilder {
    <T> T buildClass(Class<T> clazz, ApplicationContext springAppCtx, Map<Class, Object> preparedProducersCtx);
}
