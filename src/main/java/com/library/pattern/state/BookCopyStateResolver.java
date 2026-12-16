package com.library.pattern.state;

import com.library.model.enums.CopyStatus;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Maps a persisted CopyStatus enum value from the database to its corresponding BookCopyState instance.
 */
public final class BookCopyStateResolver {

    private static final Map<CopyStatus, Supplier<BookCopyState>> STATE_MAP = new EnumMap<>(CopyStatus.class);

    static {
        STATE_MAP.put(CopyStatus.AVAILABLE, AvailableState::new);
        STATE_MAP.put(CopyStatus.LOANED, LoanedState::new);
        STATE_MAP.put(CopyStatus.RESERVED, ReservedState::new);
        STATE_MAP.put(CopyStatus.DAMAGED, DamagedState::new);
        STATE_MAP.put(CopyStatus.LOST, LostState::new);
    }

    private BookCopyStateResolver() {
    }

    public static BookCopyState fromStatus(CopyStatus status) {
        Supplier<BookCopyState> supplier = STATE_MAP.get(status);
        if (supplier == null) {
            throw new IllegalArgumentException("Bilinmeyen kopya durumu: " + status);
        }
        return supplier.get();
    }
}
