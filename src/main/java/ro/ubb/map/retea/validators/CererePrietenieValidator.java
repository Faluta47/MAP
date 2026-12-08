package ro.ubb.map.retea.validators;

import ro.ubb.map.retea.domain.CererePrietenie;
import ro.ubb.map.retea.exceptions.ValidationException;

/**
 * Validator for {@link CererePrietenie}: both users, the status and the date are set, and nobody
 * sends a request to themselves. The existence of the users is checked by the service and by the
 * foreign keys of the database.
 */
public class CererePrietenieValidator implements Validator<CererePrietenie> {

    /**
     * Validates the request and gathers all the errors in a single message.
     *
     * @param c the request to validate
     * @throws ValidationException if a field is missing or the sender is also the receiver
     */
    @Override
    public void validate(CererePrietenie c) {
        StringBuilder erori = new StringBuilder();
        if (c.getFrom() == null) {
            erori.append("Expeditorul nu poate fi null. ");
        }
        if (c.getTo() == null) {
            erori.append("Destinatarul nu poate fi null. ");
        }
        if (c.getFrom() != null && c.getFrom().equals(c.getTo())) {
            erori.append("Nu poti trimite o cerere de prietenie catre tine insuti. ");
        }
        if (c.getStatus() == null) {
            erori.append("Statusul cererii nu poate fi null. ");
        }
        if (c.getDate() == null) {
            erori.append("Data cererii nu poate fi null. ");
        }
        if (erori.length() > 0) {
            throw new ValidationException(erori.toString().trim());
        }
    }
}
