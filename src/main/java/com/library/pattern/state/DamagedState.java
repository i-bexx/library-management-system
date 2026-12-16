package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * Damaged (DAMAGED) state.
 * Cannot be loaned or reserved until repaired and restored to the shelf.
 */
public class DamagedState implements BookCopyState {

    @Override
    public void loan(BookCopy copy) {
        throw new IllegalStateException("Hasarli kopya odunc verilemez.");
    }

    @Override
    public void returnCopy(BookCopy copy, boolean hasPendingReservation) {
        throw new IllegalStateException("Hasarli kopya oduncte degil.");
    }

    @Override
    public void reserve(BookCopy copy) {
        throw new IllegalStateException("Hasarli kopya rezervasyon icin ayrilamaz.");
    }

    @Override
    public void cancelReservation(BookCopy copy, boolean hasNextReservation) {
        throw new IllegalStateException("Hasarli kopya uzerinde aktif rezervasyon yok.");
    }

    @Override
    public void markDamaged(BookCopy copy) {
        throw new IllegalStateException("Bu kopya zaten hasarli durumunda.");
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
        return CopyStatus.DAMAGED;
    }
}
