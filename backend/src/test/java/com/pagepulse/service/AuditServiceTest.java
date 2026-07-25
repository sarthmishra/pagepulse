package com.pagepulse.service;

import com.pagepulse.dto.AuditReport;
import com.pagepulse.exception.InvalidUrlException;
import com.pagepulse.exception.PageFetchException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// CLASS: AuditServiceTest - unit tests for the parsing/fetching logic.
// These hit real public URLs, which is a reasonable trade-off for a fast take-home task,
// but note it in your README as a design decision (see the note in README.md).
class AuditServiceTest {

    // OBJECT: service - a fresh instance for each test, created directly (no Spring context needed
    // since AuditService has no dependencies of its own - this keeps the tests fast).
    private final AuditService service = new AuditService();

    // TEST 1: happy path - a well-known, stable page should return a populated, sane report.
    @Test
    void audit_returnsPopulatedReport_forValidHtmlPage() {
        AuditReport report = service.audit("https://example.com");

        assertEquals(200, report.getHttpStatus());
        assertNotNull(report.getTitle());
        assertFalse(report.getTitle().isBlank());
        assertTrue(report.getWordCount() > 0);
        assertTrue(report.getResponseTimeMs() >= 0);
    }

    // TEST 2: failure case - malformed input should throw InvalidUrlException, not crash.
    @Test
    void audit_throwsInvalidUrlException_forGarbageInput() {
        assertThrows(InvalidUrlException.class, () -> service.audit("this is not a url at all!!"));
    }

    // TEST 3: failure case - a domain that can't resolve should throw PageFetchException
    // (network/content failure), not InvalidUrlException (which is only for malformed syntax).
    @Test
    void audit_throwsPageFetchException_forUnreachableHost() {
        assertThrows(PageFetchException.class,
                () -> service.audit("https://this-domain-does-not-exist-pagepulse-test.invalid"));
    }
}
