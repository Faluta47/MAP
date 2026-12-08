package ro.ubb.map.retea.domain;

import java.time.LocalDateTime;

/**
 * A friend request sent by a user to another user. The friendship exists only after the receiver
 * approves the request.
 */
public class CererePrietenie extends Entity<Long> {
    private final Long from;
    private final Long to;
    private StatusCerere status;
    private final LocalDateTime date;

    /**
     * Creates a {@code PENDING} request dated now (without fractions of a second).
     *
     * @param from the id of the sender
     * @param to   the id of the receiver
     */
    public CererePrietenie(Long from, Long to) {
        this(from, to, StatusCerere.PENDING, LocalDateTime.now().withNano(0));
    }

    /**
     * Creates a request. Null values are kept as they are, so that the validator can reject them.
     *
     * @param from   the id of the sender
     * @param to     the id of the receiver
     * @param status the state of the request
     * @param date   the date the request was sent
     */
    public CererePrietenie(Long from, Long to, StatusCerere status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the id of the sender.
     *
     * @return the id of the user that sent the request
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Returns the id of the receiver.
     *
     * @return the id of the user that can answer the request
     */
    public Long getTo() {
        return to;
    }

    /**
     * Returns the state of the request.
     *
     * @return the current status
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * Sets the state of the request.
     *
     * @param status the new status
     */
    public void setStatus(StatusCerere status) {
        this.status = status;
    }

    /**
     * Returns the date the request was sent.
     *
     * @return the date of the request
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Returns a readable form of the request.
     *
     * @return a readable form of the request
     */
    @Override
    public String toString() {
        return from + " -> " + to + " [" + status + "] (" + date + ")";
    }
}
