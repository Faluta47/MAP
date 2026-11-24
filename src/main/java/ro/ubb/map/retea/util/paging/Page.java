package ro.ubb.map.retea.util.paging;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One page of results: the elements on the page and the total number of elements of the whole query.
 * The page keeps its own copy of the list, so it does not depend on a database cursor or connection.
 *
 * @param <E> the type of the elements
 */
public class Page<E> {
    private final List<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * Creates a page.
     *
     * @param elementsOnPage        the elements of the page (copied); cannot be null
     * @param totalNumberOfElements the number of elements on all the pages
     * @throws IllegalArgumentException if the list is null or the total is negative
     */
    public Page(List<E> elementsOnPage, int totalNumberOfElements) {
        if (elementsOnPage == null) {
            throw new IllegalArgumentException("Lista elementelor nu poate fi null.");
        }
        if (totalNumberOfElements < 0) {
            throw new IllegalArgumentException("Totalul nu poate fi negativ: " + totalNumberOfElements + ".");
        }
        this.elementsOnPage = Collections.unmodifiableList(new ArrayList<>(elementsOnPage));
        this.totalNumberOfElements = totalNumberOfElements;
    }

    /**
     * Returns the elements on this page.
     *
     * @return an unmodifiable list, empty for a page after the last one
     */
    public List<E> getElementsOnPage() {
        return elementsOnPage;
    }

    /**
     * Returns the number of elements on all the pages.
     *
     * @return the total number of elements
     */
    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }

    /**
     * Computes how many pages are needed for the total, for a given page size.
     *
     * @param pageSize the maximum number of elements on a page; must be positive
     * @return {@code (total + pageSize - 1) / pageSize}, which is 0 when there are no elements
     * @throws IllegalArgumentException if {@code pageSize} is not positive
     */
    public int getTotalPages(int pageSize) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Marimea paginii trebuie sa fie pozitiva: " + pageSize + ".");
        }
        return (int) (((long) totalNumberOfElements + pageSize - 1) / pageSize);
    }
}
