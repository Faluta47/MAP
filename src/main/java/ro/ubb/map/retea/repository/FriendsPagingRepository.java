package ro.ubb.map.retea.repository;

import ro.ubb.map.retea.domain.Utilizator;
import ro.ubb.map.retea.exceptions.RepositoryException;
import ro.ubb.map.retea.util.paging.Page;
import ro.ubb.map.retea.util.paging.Pageable;

/**
 * Paged access to the friends of a user. It is separate from {@link PagingRepository} because the result
 * is a page of users built from the friendships, so it does not fit {@code PagingRepository<Tuple, Prietenie>}.
 * Services depend on this interface, not on the concrete database repository.
 */
public interface FriendsPagingRepository {

    /**
     * Returns one page of the friends of a user, ordered by the id of the friend.
     * A page after the last one, or a user without friends, gives an empty page (with the real total).
     * The existence of the user is not checked here.
     *
     * @param userId   the id of the user; cannot be null
     * @param pageable the requested page; cannot be null
     * @return the friends on the page and the total number of friends of the user
     * @throws IllegalArgumentException if {@code userId} or {@code pageable} is null
     * @throws RepositoryException      if the persistent storage cannot be read
     */
    Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable);
}
