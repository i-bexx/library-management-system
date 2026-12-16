package com.library.pattern.strategy;

import java.math.BigDecimal;

/**
 * STRATEGY DESIGN PATTERN (Additional Pattern 1):
 * Enables switching overdue fine calculation policies at runtime.
 */
public interface FineCalculationStrategy {

    BigDecimal calculateFine(int lateDays, BigDecimal dailyRate);

    String getStrategyCode();

    String getDisplayName();
}
