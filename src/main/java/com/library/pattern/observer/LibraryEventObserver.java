package com.library.pattern.observer;

/**
 * OBSERVER DESIGN PATTERN (Zorunlu Desen 4):
 * Kutuphane olaylarini dinleyen tum gozlemci siniflarin uyguladigi arayuz.
 */
public interface LibraryEventObserver {
    void onEvent(LibraryEvent event);
}
