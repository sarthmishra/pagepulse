package com.pagepulse.dto;

import jakarta.validation.constraints.NotBlank;

// CLASS: AuditRequest - a DTO (Data Transfer Object). Its only job is to shape the JSON
// the frontend sends in, e.g. {"url": "https://example.com"}. Nothing else touches this.
public class AuditRequest {

    // FIELD: url - the raw string the client typed in.
    // @NotBlank - Bean Validation annotation: Spring rejects the request with a 400 automatically
    // if url is null, empty, or just whitespace, before it ever reaches our controller logic.
    @NotBlank(message = "url must not be blank")
    private String url;

    // CONSTRUCTOR: no-args constructor. Spring's Jackson library needs this to build the object
    // when it deserializes incoming JSON into an AuditRequest instance.
    public AuditRequest() {
    }

    public AuditRequest(String url) {
        this.url = url;
    }

    // GETTER/SETTER: Jackson (and anyone else) reads/writes the private field through these.
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
