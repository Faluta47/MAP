package ro.ubb.map.retea.gui;

import ro.ubb.map.retea.util.paging.Page;
import ro.ubb.map.retea.util.paging.Pageable;

import java.util.List;

/**
 * Keeps the current page number of a paged list shown in a window and reloads it from a service.
 * It has no JavaFX dependency: the controller only shows what it returns. After a change in the data
 * (for example a delete) a current page that no longer exists is replaced by the last page.
 *
 * @param <T> the type of the elements
 */
public class Pager<T> {
    private final int pageSize;
    private final PageSource<T> source;
    private int pageNumber;
    private int totalPages = 1;

    /** Loads one page of elements, usually by calling a service. */
    @FunctionalInterface
    public interface PageSource<T> {
        /**
         * Loads a page.
         *
         * @param pageable the requested page
         * @return the elements of the page and the total number of elements
         */
        Page<T> load(Pageable pageable);
    }

    /**
     * Creates a pager on the first page.
     *
     * @param pageSize the maximum number of elements on a page; must be positive
     * @param source   where the pages come from
     * @throws IllegalArgumentException if {@code pageSize} is not positive
     */
    public Pager(int pageSize, PageSource<T> source) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Marimea paginii trebuie sa fie pozitiva: " + pageSize + ".");
        }
        this.pageSize = pageSize;
        this.source = source;
    }

    /**
     * Loads the current page again. If the list became shorter and the current page is past the end,
     * the last page is loaded instead.
     *
     * @return the elements of the page to show
     */
    public List<T> reload() {
        Page<T> page = source.load(new Pageable(pageNumber, pageSize));
        totalPages = Math.max(1, page.getTotalPages(pageSize));
        if (pageNumber >= totalPages) {
            pageNumber = totalPages - 1;
            page = source.load(new Pageable(pageNumber, pageSize));
        }
        return page.getElementsOnPage();
    }

    /**
     * Moves to the next page, if there is one, and loads it.
     *
     * @return the elements of the page to show
     */
    public List<T> next() {
        if (hasNext()) {
            pageNumber++;
        }
        return reload();
    }

    /**
     * Moves to the previous page, if there is one, and loads it.
     *
     * @return the elements of the page to show
     */
    public List<T> previous() {
        if (hasPrevious()) {
            pageNumber--;
        }
        return reload();
    }

    /**
     * Tells whether a page exists after the current one, as of the last load.
     *
     * @return true if there is a next page
     */
    public boolean hasNext() {
        return pageNumber + 1 < totalPages;
    }

    /**
     * Tells whether a page exists before the current one.
     *
     * @return true if there is a previous page
     */
    public boolean hasPrevious() {
        return pageNumber > 0;
    }

    /**
     * Returns the text shown under the table.
     *
     * @return {@code "Pagina x din y"}, where y is at least 1
     */
    public String label() {
        return "Pagina " + (pageNumber + 1) + " din " + totalPages;
    }
}
