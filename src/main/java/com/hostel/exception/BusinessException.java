package com.hostel.exception;

/**
 * Thrown when a business rule is broken, e.g. "This room is already full".
 * The controller shows the message to the user on the same form.
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
