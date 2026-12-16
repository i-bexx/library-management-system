package com.library.pattern.observer;

/**
 * OBSERVER DESIGN PATTERN (Required Pattern 4):
 * Interface implemented by all observers listening to library domain events.
 */
public interface LibraryEventObserver {
    void onEvent(LibraryEvent event);
}
