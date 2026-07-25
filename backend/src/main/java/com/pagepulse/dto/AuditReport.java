package com.pagepulse.dto;

// CLASS: AuditReport - the DTO we send BACK to the client. Every field here becomes a key
// in the JSON response because Jackson turns public getters into JSON fields automatically.
public class AuditReport {

    // FIELDS: each one is a piece of data the task brief explicitly asks for.
    private String url;
    private int httpStatus;
    private long responseTimeMs;
    private String title;
    private String metaDescription;
    private int h1Count;
    private int imagesMissingAlt;
    private int wordCount;

    // CONSTRUCTOR: builds a fully-populated report in one call. The service layer uses this
    // once it has fetched and parsed the page, instead of calling 8 setters one by one.
    public AuditReport(String url, int httpStatus, long responseTimeMs, String title,
                        String metaDescription, int h1Count, int imagesMissingAlt, int wordCount) {
        this.url = url;
        this.httpStatus = httpStatus;
        this.responseTimeMs = responseTimeMs;
        this.title = title;
        this.metaDescription = metaDescription;
        this.h1Count = h1Count;
        this.imagesMissingAlt = imagesMissingAlt;
        this.wordCount = wordCount;
    }

    // GETTERS: no setters needed here - once a report is built, it shouldn't change (immutable-ish).
    public String getUrl() { return url; }
    public int getHttpStatus() { return httpStatus; }
    public long getResponseTimeMs() { return responseTimeMs; }
    public String getTitle() { return title; }
    public String getMetaDescription() { return metaDescription; }
    public int getH1Count() { return h1Count; }
    public int getImagesMissingAlt() { return imagesMissingAlt; }
    public int getWordCount() { return wordCount; }
}
