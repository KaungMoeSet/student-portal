package org.manulife.studentportal.exception;

public class InvalidPasswordResetException extends RuntimeException {

    public InvalidPasswordResetException(String message) {
        super(message);
    }
}
