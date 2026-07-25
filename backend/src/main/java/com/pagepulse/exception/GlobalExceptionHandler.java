package com.pagepulse.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// CLASS: GlobalExceptionHandler - this is the piece that guarantees "never a crash".
// @RestControllerAdvice makes Spring apply the methods below to EVERY controller in the app,
// intercepting exceptions before they'd otherwise turn into a raw 500 stack trace.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // METHOD: handleInvalidUrl - catches InvalidUrlException specifically.
    // @ExceptionHandler wires this method to that exception type: whenever it's thrown
    // anywhere in a controller, Spring routes it here instead of letting it crash the request.
    @ExceptionHandler(InvalidUrlException.class)
    public ResponseEntity<ErrorResponse> handleInvalidUrl(InvalidUrlException ex) {
        ErrorResponse body = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value());
        return ResponseEntity.badRequest().body(body);
    }

    // METHOD: handlePageFetch - catches network/content failures (timeout, non-HTML, unreachable host).
    // We use 502 Bad Gateway: it correctly signals "the problem is the upstream site, not our API".
    @ExceptionHandler(PageFetchException.class)
    public ResponseEntity<ErrorResponse> handlePageFetch(PageFetchException ex) {
        ErrorResponse body = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_GATEWAY.value());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }

    // METHOD: handleValidation - catches the automatic @NotBlank failure from AuditRequest.
    // MethodArgumentNotValidException is what Spring throws when @Valid fails on a request body.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "Invalid request"
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        ErrorResponse body = new ErrorResponse(message, HttpStatus.BAD_REQUEST.value());
        return ResponseEntity.badRequest().body(body);
    }

    // METHOD: handleAnythingElse - the safety net. ANY exception we didn't anticipate lands here
    // instead of leaking a raw stack trace to the client. This is what makes "never a crash" true.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAnythingElse(Exception ex) {
        ErrorResponse body = new ErrorResponse(
                "Something went wrong while processing your request.",
                HttpStatus.INTERNAL_SERVER_ERROR.value());
        return ResponseEntity.internalServerError().body(body);
    }
}
