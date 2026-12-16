package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * STATE DESIGN PATTERN (Required Pattern 3):
 * Contract defining behavior and legal transitions across all 5 physical book copy states.
 */
public interface BookCopyState {

    void loan(BookCopy copy);

    void returnCopy(BookCopy copy, boolean hasPendingReservation);

    void reserve(BookCopy copy);

    void cancelReservation(BookCopy copy, boolean hasNextReservation);

    void markDamaged(BookCopy copy);

    void markLost(BookCopy copy);

    void restoreToShelf(BookCopy copy);

    CopyStatus getStatus();
}
