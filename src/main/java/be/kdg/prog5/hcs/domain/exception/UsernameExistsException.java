package be.kdg.prog5.hcs.domain.exception;

public class UsernameExistsException extends RuntimeException {
    public UsernameExistsException(String message) {
        super(message);
    }

    public UsernameExistsException() {
        super("Username already exists");
    }
}
