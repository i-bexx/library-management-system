package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * Loaned (LOANED) state.
 * Cannot be loaned again; on return transitions to RESERVED if a reservation is pending, otherwise AVAILABLE.
 */
public class LoanedState implements BookCopyState {

    @Override
    public void loan(BookCopy copy) {
        throw new IllegalStateException("Oduncte olan bir kopya baska bir uyeye tekrar odunc verilemez.");
    }

    @Override
    public void returnCopy(BookCopy copy, boolean hasPendingReservation) {
        if (hasPendingReservation) {
            copy.setState(new ReservedState());
        } else {
            copy.setState(new AvailableState());
        }
    }

    @Override
    public void reserve(BookCopy copy) {
        throw new IllegalStateException("Oduncte olan kopya dogrudan rezerve ayrilamaz; iade edildiginde ayrilir.");
    }

    @Override
    public void cancelReservation(BookCopy copy, boolean hasNextReservation) {
        throw new IllegalStateException("Oduncte olan kopya rezerve durumunda degil.");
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
        throw new IllegalStateException("Oduncteki kopya once iade alinmadan rafa koyulamaz.");
    }

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.LOANED;
    }
}
