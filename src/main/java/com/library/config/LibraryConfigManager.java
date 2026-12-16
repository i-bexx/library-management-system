package com.library.config;

import com.library.pattern.strategy.FineCalculationStrategy;
import com.library.pattern.strategy.FineStrategyRegistry;
import com.library.pattern.strategy.StandardDailyFineStrategy;

import java.math.BigDecimal;

/**
 * SINGLETON DESIGN PATTERN (Zorunlu Desen 1):
 * Kutuphane sistem ayarlarini (maksimum odunc kitap, odunc suresi, gunluk gecikme cezasi,
 * rezervasyon tutma suresi ve aktif ceza stratejisi) uygulama genelinde thread-safe tek bir
 * ornek uzerinden yonetir ve PostgreSQL 'system_settings' tablosuyla senkron tutar.
 */
public final class LibraryConfigManager {

    private static volatile LibraryConfigManager instance;

    private int maxLoanBooks = 3;
    private int loanDurationDays = 14;
    private BigDecimal dailyFineAmount = new BigDecimal("5.00");
    private int reservationHoldDays = 3;
    private String activeFineStrategy = StandardDailyFineStrategy.CODE;

    private LibraryConfigManager() {
    }

    public static LibraryConfigManager getInstance() {
        if (instance == null) {
            synchronized (LibraryConfigManager.class) {
                if (instance == null) {
                    instance = new LibraryConfigManager();
                }
            }
        }
        return instance;
    }

    public synchronized void applySettings(int maxLoanBooks, int loanDurationDays,
                                           BigDecimal dailyFineAmount, int reservationHoldDays,
                                           String activeFineStrategy) {
        if (maxLoanBooks < 1) {
            throw new IllegalArgumentException("Maksimum odunc kitap sayisi en az 1 olmalidir.");
        }
        if (loanDurationDays < 1) {
            throw new IllegalArgumentException("Odunc suresi en az 1 gun olmalidir.");
        }
        if (dailyFineAmount == null || dailyFineAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Gunluk gecikme cezasi 0 veya pozitif olmalidir.");
        }
        if (reservationHoldDays < 1) {
            throw new IllegalArgumentException("Rezervasyon tutma suresi en az 1 gun olmalidir.");
        }
        this.maxLoanBooks = maxLoanBooks;
        this.loanDurationDays = loanDurationDays;
        this.dailyFineAmount = dailyFineAmount;
        this.reservationHoldDays = reservationHoldDays;
        this.activeFineStrategy = FineStrategyRegistry.getByCode(activeFineStrategy).getStrategyCode();
    }

    public synchronized void resetToDefaults() {
        applySettings(3, 14, new BigDecimal("5.00"), 3, StandardDailyFineStrategy.CODE);
    }

    public int getMaxLoanBooks() {
        return maxLoanBooks;
    }

    public int getLoanDurationDays() {
        return loanDurationDays;
    }

    public BigDecimal getDailyFineAmount() {
        return dailyFineAmount;
    }

    public int getReservationHoldDays() {
        return reservationHoldDays;
    }

    public String getActiveFineStrategyCode() {
        return activeFineStrategy;
    }

    public FineCalculationStrategy getFineStrategy() {
        return FineStrategyRegistry.getByCode(activeFineStrategy);
    }
}
