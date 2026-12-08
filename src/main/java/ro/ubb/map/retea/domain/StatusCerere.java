package ro.ubb.map.retea.domain;

/**
 * The state of a {@link CererePrietenie}. A request starts as {@code PENDING} and is answered once.
 */
public enum StatusCerere {
    /** Sent, not answered yet. */
    PENDING,
    /** Accepted by the receiver; the friendship was saved. */
    APPROVED,
    /** Refused by the receiver. */
    REJECTED
}
