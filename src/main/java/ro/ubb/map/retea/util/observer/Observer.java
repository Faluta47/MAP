package ro.ubb.map.retea.util.observer;

import ro.ubb.map.retea.util.event.Event;

/**
 * Receives the events of an Observable (e.g. a window that refreshes its table).
 *
 * @param <E> - type of the events
 */
public interface Observer<E extends Event> {

    /**
     * @param event - what happened in the Observable
     */
    void update(E event);
}
