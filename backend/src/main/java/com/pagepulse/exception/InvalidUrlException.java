package com.pagepulse.exception;

// CLASS: InvalidUrlException - a custom checked-off runtime exception. We throw this specifically
// when the string the user typed isn't even a well-formed URL (e.g. "not a url", "htp://typo").
// Extending RuntimeException means callers don't have to write try/catch everywhere up the chain -
// it bubbles up to our GlobalExceptionHandler automatically.
public class InvalidUrlException extends RuntimeException {

    // CONSTRUCTOR: takes a human-readable message that gets shown to the client in the error JSON.
    public InvalidUrlException(String message) {
        super(message);
    }
}
