package org.bober.calculation;

import lombok.RequiredArgsConstructor;
import org.bober.calculation.api.ValuesProducer;
import org.bober.calculation.impl.CalculationFlowBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * A Spring-managed service that serves as the main entry point for executing
 * calculation flows.
 */
@Service
@RequiredArgsConstructor
public class CalcFlowExecutor {

    private final ApplicationContext springAppCtx;

    /**
     * Executes a calculation flow for multiple calc ctx branches, producing a list of DTOs.
     *
     * @param dtoClass                       The target DTO class to populate by each calc ctx branch.
     * @param initialCalcContextsForBranches A list of initial contexts for each execution branch.
     * @return A list of populated DTOs, one for each calc ctx branch.
     */
    public <T> List<T> produce(Class<T> dtoClass, List<List<? extends ValuesProducer>> initialCalcContextsForBranches) {
        return CalculationFlowBuilder.buildClasses(dtoClass, springAppCtx, initialCalcContextsForBranches);
    }

    public <T> T produceOne(Class<T> dtoClass, List<? extends ValuesProducer> initialCalcContexts) {
        return produce(dtoClass, List.of(initialCalcContexts)).getFirst();
    }
}
