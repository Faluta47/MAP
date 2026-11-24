package ro.ubb.map.retea.repository;

import ro.ubb.map.retea.domain.Entity;
import ro.ubb.map.retea.exceptions.RepositoryException;
import ro.ubb.map.retea.util.paging.Page;
import ro.ubb.map.retea.util.paging.Pageable;

/**
 * A {@link Repository} that can also return its entities one page at a time. The paging is done by the
 * storage (in SQL), not by loading everything and cutting the list in Java.
 *
 * @param <ID> the type of the id
 * @param <E>  the type of the entity
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * Returns one page of entities, ordered by id.
     * A page after the last one is not an error: it is an empty page that still has the real total.
     *
     * @param pageable the requested page; cannot be null
     * @return the elements of the page and the total number of entities
     * @throws IllegalArgumentException if {@code pageable} is null
     * @throws RepositoryException      if the persistent storage cannot be read
     */
    Page<E> findAllOnPage(Pageable pageable);
}
