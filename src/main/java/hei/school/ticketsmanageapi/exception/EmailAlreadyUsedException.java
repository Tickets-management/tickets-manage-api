package hei.school.ticketsmanageapi.exception;

public class EmailAlreadyUsedException extends RuntimeException {
    public EmailAlreadyUsedException(String email) {
        super("The email " + email + " is already used by another account");
    }
}
