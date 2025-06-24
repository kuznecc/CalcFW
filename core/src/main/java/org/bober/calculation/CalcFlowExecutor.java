package org.bober.calculation;

import lombok.RequiredArgsConstructor;
import org.bober.calculation.impl.CalculationFlowBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CalcFlowExecutor {

    private final ApplicationContext springAppCtx;

    public <T> List<T> produceClasses(Class<T> dtoClass, List<Map<Class<?>, Object>> initialCalcContextsForBranches) {
        return CalculationFlowBuilder.buildClasses(dtoClass, springAppCtx, initialCalcContextsForBranches);
    }
}
