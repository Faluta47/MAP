package ro.ubb.map.retea.util.observer;

import ro.ubb.map.retea.util.event.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * The observer list written once; a service extends this class
 * and only calls notifyObservers(...) after each change.
 *
 * @param <E> - type of the events
 */
public class ObservableImpl<E extends Event> implements Observable<E> {
    private final List<Observer<E>> observers = new ArrayList<>();

    @Override
    public void addObserver(Observer<E> observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer<E> observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(E event) {
        // iterate a copy: an observer may unsubscribe while it is notified (e.g. it closes its window)
        new ArrayList<>(observers).forEach(o -> o.update(event));
    }
}
