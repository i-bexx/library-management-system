package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * On-shelf / Available (AVAILABLE) state.
 */
public class AvailableState implements BookCopyState {

    @Override
    public void loan(BookCopy copy) {
        copy.setState(new LoanedState());
    }

    @Override
    public void returnCopy(BookCopy copy, boolean hasPendingReservation) {
        throw new IllegalStateException("Bu kopya zaten rafta/mevcut durumda, iade edilemez.");
    }

    @Override
    public void reserve(BookCopy copy) {
        copy.setState(new ReservedState());
    }

    @Override
    public void cancelReservation(BookCopy copy, boolean hasNextReservation) {
        throw new IllegalStateException("Rafta bulunan kopya uzerinde aktif rezervasyon yok.");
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
        throw new IllegalStateException("Bu kopya zaten rafta/mevcut durumda.");
    }

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.AVAILABLE;
    }
}
