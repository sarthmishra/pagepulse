package com.pagepulse.exception;

// CLASS: PageFetchException - thrown when the URL is well-formed but something went wrong
// actually reaching it or reading it: connection timeout, DNS failure, or the response
// wasn't HTML (e.g. it was a PDF or an image). This is a DIFFERENT failure mode from
// InvalidUrlException, so we give it its own type - that lets GlobalExceptionHandler
// (and future code) react differently to "bad input" vs "network/content problem".
public class PageFetchException extends RuntimeException {

    public PageFetchException(String message) {
        super(message);
    }

    // CONSTRUCTOR OVERLOAD: this version also takes the original underlying exception (the "cause"),
    // e.g. the raw java.net.SocketTimeoutException. Keeping the cause preserves the full stack trace
    // for debugging, even though we show the client a clean, simple message.
    public PageFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
