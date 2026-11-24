package ro.ubb.map.retea.util.paging;

/**
 * Describes the page requested from a repository: which page (counted from 0) and how many elements it has.
 * The values are checked once, in the constructor, so a {@code Pageable} that exists is always valid.
 */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    /**
     * Creates the request of a page.
     *
     * @param pageNumber the number of the page, counted from 0
     * @param pageSize   the maximum number of elements on a page
     * @throws IllegalArgumentException if {@code pageNumber} is negative or {@code pageSize} is not positive
     */
    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Numarul paginii nu poate fi negativ: " + pageNumber + ".");
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Marimea paginii trebuie sa fie pozitiva: " + pageSize + ".");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    /**
     * Returns the number of the page.
     *
     * @return the page number, counted from 0
     */
    public int getPageNumber() {
        return pageNumber;
    }

    /**
     * Returns the maximum number of elements on a page.
     *
     * @return the page size, always positive
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Returns how many elements come before the first element of the page ({@code pageNumber * pageSize}).
     * It is computed as a {@code long}, so it does not overflow for large page numbers.
     *
     * @return the offset of the page
     */
    public long getOffset() {
        return (long) pageNumber * pageSize;
    }
}
