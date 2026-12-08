package ro.ubb.map.retea.service;

import ro.ubb.map.retea.domain.CererePrietenie;
import ro.ubb.map.retea.exceptions.EntityNotFoundException;
import ro.ubb.map.retea.exceptions.RepositoryException;
import ro.ubb.map.retea.exceptions.ServiceException;
import ro.ubb.map.retea.exceptions.ValidationException;
import ro.ubb.map.retea.util.event.EntityChangeEvent;
import ro.ubb.map.retea.util.observer.Observable;

import java.util.List;

/**
 * Business logic for friend requests. A friendship is saved only when the receiver approves a request.
 * Observers are notified after every successful send or answer.
 */
public interface CererePrietenieService extends Observable<EntityChangeEvent<CererePrietenie>> {

    /**
     * Sends a {@code PENDING} friend request.
     *
     * @param from the id of the sender
     * @param to   the id of the receiver
     * @return the saved request, with its generated id
     * @throws ValidationException     if an id is null or the sender is the receiver
     * @throws EntityNotFoundException if a user does not exist
     * @throws ServiceException        if the users are already friends, or a {@code PENDING} request
     *                                 already exists between them (in either direction)
     * @throws RepositoryException     if the storage cannot be accessed
     */
    CererePrietenie trimiteCerere(Long from, Long to);

    /**
     * Answers a request. Only the receiver can answer, and only once. On approval the friendship is
     * saved first, so a request is never {@code APPROVED} without the friendship.
     *
     * @param idCerere the id of the request
     * @param idUser   the id of the user that answers
     * @param accepta  true to approve the request, false to reject it
     * @return the request with its new status
     * @throws ValidationException     if an id is null
     * @throws EntityNotFoundException if the request does not exist
     * @throws ServiceException        if {@code idUser} is not the receiver, or the request was already answered
     * @throws RepositoryException     if the storage cannot be accessed
     */
    CererePrietenie raspunde(Long idCerere, Long idUser, boolean accepta);

    /**
     * Returns the requests received by a user, with any status, oldest first.
     *
     * @param idUser the id of the receiver
     * @return the requests; empty if there are none
     * @throws ValidationException     if the id is null
     * @throws EntityNotFoundException if the user does not exist
     * @throws RepositoryException     if the storage cannot be accessed
     */
    List<CererePrietenie> getCereriPrimite(Long idUser);
}
