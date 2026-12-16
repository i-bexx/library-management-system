package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * STATE DESIGN PATTERN (Zorunlu Desen 3):
 * Fiziksel kitap kopyasinin 5 durumdaki davranis ve gecis sozlesmesi.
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
