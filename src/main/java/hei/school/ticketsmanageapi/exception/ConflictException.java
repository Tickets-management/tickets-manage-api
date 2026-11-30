package hei.school.ticketsmanageapi.exception;

/** Opération impossible dans l'état actuel des données (stock épuisé, réservation déjà annulée...) : 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
