package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * Rezervasyon icin ayrilmis (RESERVED) durumu.
 */
public class ReservedState implements BookCopyState {

    @Override
    public void loan(BookCopy copy) {
        copy.setState(new LoanedState());
    }

    @Override
    public void returnCopy(BookCopy copy, boolean hasPendingReservation) {
        throw new IllegalStateException("Rezerve edilmis kopya oduncte degil, iade alinamaz.");
    }

    @Override
    public void reserve(BookCopy copy) {
        throw new IllegalStateException("Bu kopya zaten bir rezervasyon icin ayrilmis.");
    }

    @Override
    public void cancelReservation(BookCopy copy, boolean hasNextReservation) {
        if (hasNextReservation) {
            copy.setState(new ReservedState());
        } else {
            copy.setState(new AvailableState());
        }
    }

    @Override
    public void markDamaged(BookCopy copy) {
        copy.setState(new DamagedState());
    }

    @Override
    public void markLost(BookCopy copy) {
        copy.setState(new LostState());
    }

    @Override
    public void restoreToShelf(BookCopy copy) {
        copy.setState(new AvailableState());
    }

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.RESERVED;
    }
}
