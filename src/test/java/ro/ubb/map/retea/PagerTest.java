package ro.ubb.map.retea;

import org.junit.jupiter.api.Test;
import ro.ubb.map.retea.gui.Pager;
import ro.ubb.map.retea.util.paging.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The page navigation of the windows, without JavaFX. */
class PagerTest {
    private final List<Integer> data = new ArrayList<>(IntStream.rangeClosed(1, 7).boxed().toList());
    private final Pager<Integer> pager = new Pager<>(3, p -> new Page<>(
            data.stream().skip(p.getOffset()).limit(p.getPageSize()).toList(), data.size()));

    @Test
    void navigatesThroughThePages() {
        assertEquals(List.of(1, 2, 3), pager.reload());
        assertEquals("Pagina 1 din 3", pager.label());
        assertFalse(pager.hasPrevious());
        assertEquals(List.of(4, 5, 6), pager.next());
        assertEquals(List.of(7), pager.next());
        assertFalse(pager.hasNext());
        assertEquals(List.of(7), pager.next());
        assertEquals(List.of(4, 5, 6), pager.previous());
    }

    @Test
    void goesBackToTheLastPageWhenTheCurrentOneDisappears() {
        pager.reload();
        pager.next();
        pager.next();
        data.remove(6);
        assertEquals(List.of(4, 5, 6), pager.reload());
        assertEquals("Pagina 2 din 2", pager.label());
    }

    @Test
    void emptyListShowsPageOneOfOne() {
        data.clear();
        assertTrue(pager.reload().isEmpty());
        assertEquals("Pagina 1 din 1", pager.label());
        assertFalse(pager.hasNext());
    }

    @Test
    void rejectsNonPositivePageSize() {
        assertThrows(IllegalArgumentException.class, () -> new Pager<Integer>(0, p -> new Page<>(List.of(), 0)));
    }
}
