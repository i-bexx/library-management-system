package com.library.pattern.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * OBSERVER DESIGN PATTERN (Subject / Publisher):
 * Dispatches domain events to all subscribed LibraryEventObserver components with loose coupling.
 */
public class LibraryEventManager {

    private final List<LibraryEventObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(LibraryEventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(LibraryEventObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(LibraryEvent event) {
        if (event == null) {
            return;
        }
        for (LibraryEventObserver observer : observers) {
            observer.onEvent(event);
        }
    }

    public int getObserverCount() {
        return observers.size();
    }
}
