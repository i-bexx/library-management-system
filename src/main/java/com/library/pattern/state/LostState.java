package com.library.pattern.state;

import com.library.model.book.BookCopy;
import com.library.model.enums.CopyStatus;

/**
 * Kayip (LOST) durumu.
 * Bulunup rafa geri konmadikca odunc verilemez veya rezerve edilemez.
 */
public class LostState implements BookCopyState {

    @Override
    public void loan(BookCopy copy) {
        throw new IllegalStateException("Kayip olarak isaretlenmis kopya odunc verilemez.");
    }

    @Override
    public void returnCopy(BookCopy copy, boolean hasPendingReservation) {
        throw new IllegalStateException("Kayip kopya once bulunup rafa geri konmalidir.");
    }

    @Override
    public void reserve(BookCopy copy) {
        throw new IllegalStateException("Kayip kopya rezervasyon icin ayrilamaz.");
    }

    @Override
    public void cancelReservation(BookCopy copy, boolean hasNextReservation) {
        throw new IllegalStateException("Kayip kopya uzerinde aktif rezervasyon yok.");
    }

    @Override
    public void markDamaged(BookCopy copy) {
        throw new IllegalStateException("Kayip kopya once bulunmalidir.");
    }

    @Override
    public void markLost(BookCopy copy) {
        throw new IllegalStateException("Bu kopya zaten kayip durumunda.");
    }

    @Override
    public void restoreToShelf(BookCopy copy) {
        copy.setState(new AvailableState());
    }

    @Override
    public CopyStatus getStatus() {
        return CopyStatus.LOST;
    }
}
