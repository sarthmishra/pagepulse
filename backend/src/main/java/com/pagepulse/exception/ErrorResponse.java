package com.pagepulse.exception;

// CLASS: ErrorResponse - a small DTO just for error JSON, e.g. {"error": "...", "status": 400}.
// Keeping this separate from AuditReport means success and failure responses never get confused.
public class ErrorResponse {
    private String error;
    private int status;

    public ErrorResponse(String error, int status) {
        this.error = error;
        this.status = status;
    }

    public String getError() { return error; }
    public int getStatus() { return status; }
}
