package ro.ubb.map.retea.service;

import ro.ubb.map.retea.domain.Prietenie;
import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.exceptions.RepositoryException;
import ro.ubb.map.retea.exceptions.ServiceException;
import ro.ubb.map.retea.exceptions.ValidationException;

import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.observer.Observable;
import ro.ubb.map.retea.util.paging.Page;

import java.util.List;

/**
 * Business logic for friendships: add and delete, with the related checks.
 * Observers are notified after every successful add or delete.
 */
public interface PrietenieService extends Observable<EntityChangeEvent<Prietenie>> {

    /**
     * Adds a friendship (1-2 is the same as 2-1).
     *
     * @param id1 the first user
     * @param id2 the second user
     * @return the added friendship
     * @throws ValidationException     if an id is null or id1 equals id2
     * @throws EntityNotFoundException if a user does not exist
     * @throws ServiceException        if the friendship already exists
     */
    Prietenie adaugaPrietenie(Long id1, Long id2);

    /**
     * Deletes a friendship.
     *
     * @param id1 the first user
     * @param id2 the second user
     * @return the deleted friendship
     * @throws ValidationException     if an id is null
     * @throws EntityNotFoundException if the friendship does not exist
     */
    Prietenie stergePrietenie(Long id1, Long id2);

    /**
     * Returns all the friendships.
     *
     * @return the list of friendships
     */
    List<Prietenie> getPrietenii();

    /**
     * Returns one page of the friends of a user, ordered by the id of the friend.
     * A user without friends, or a page after the last one, gives an empty page with the real total.
     *
     * @param userId     the id of the user
     * @param pageNumber the number of the page, counted from 0
     * @param pageSize   the maximum number of friends on a page
     * @return the friends on the page and the total number of friends
     * @throws IllegalArgumentException      if {@code pageNumber} is negative or {@code pageSize} is not positive
     * @throws EntityNotFoundException       if the user does not exist
     * @throws UnsupportedOperationException if the friendships are not stored in a paging repository (not DATABASE)
     * @throws RepositoryException           if the storage cannot be read
     */
    Page<Utilizator> getPrieteniPage(Long userId, int pageNumber, int pageSize);
}
