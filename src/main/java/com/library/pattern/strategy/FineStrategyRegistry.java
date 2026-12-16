package com.library.pattern.strategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves registered fine calculation strategies by their strategy code.
 */
public final class FineStrategyRegistry {

    private static final Map<String, FineCalculationStrategy> STRATEGIES = new LinkedHashMap<>();

    static {
        register(new StandardDailyFineStrategy());
        register(new ProgressiveFineStrategy());
        register(new GracePeriodFineStrategy());
    }

    private FineStrategyRegistry() {
    }

    private static void register(FineCalculationStrategy strategy) {
        STRATEGIES.put(strategy.getStrategyCode(), strategy);
    }

    public static FineCalculationStrategy getByCode(String code) {
        if (code == null || !STRATEGIES.containsKey(code)) {
            return STRATEGIES.get(StandardDailyFineStrategy.CODE);
        }
        return STRATEGIES.get(code);
    }

    public static List<FineCalculationStrategy> getAll() {
        return List.copyOf(STRATEGIES.values());
    }
}
