package com.pagepulse.service;

import com.pagepulse.dto.AuditReport;
import com.pagepulse.exception.InvalidUrlException;
import com.pagepulse.exception.PageFetchException;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.SocketTimeoutException;

// CLASS: AuditService - the "service" layer in the controller -> service -> repository pattern
// you've been learning. There's no repository/database here since we don't persist anything,
// so the flow is just controller -> service. @Service registers this as a Spring bean so it
// can be @Autowired (dependency-injected) into the controller instead of us calling "new" on it.
@Service
public class AuditService {

    // CONSTANT: TIMEOUT_MS - how long we wait before giving up on a slow site.
    // Declared once here so both the connect-timeout and read-timeout stay in sync.
    private static final int TIMEOUT_MS = 8000;

    // METHOD: audit - the single public entry point of this service. Takes the raw URL string
    // from the request, returns a fully-built AuditReport, or throws one of our custom exceptions.
    public AuditReport audit(String rawUrl) {
        String normalizedUrl = validateAndNormalize(rawUrl);

        long start = System.currentTimeMillis();
        Connection.Response response = fetch(normalizedUrl);
        long elapsed = System.currentTimeMillis() - start;

        // VARIABLE: contentType - what the server says the response actually is.
        // We reject anything that isn't HTML instead of trying to parse a PDF or image as a page.
        String contentType = response.contentType();
        if (contentType == null || !contentType.toLowerCase().contains("html")) {
            throw new PageFetchException("URL did not return an HTML page (content-type: " + contentType + ")");
        }

        Document doc = parseDocument(response);
        return buildReport(normalizedUrl, response.statusCode(), elapsed, doc);
    }

    // METHOD: validateAndNormalize - checks the string is a syntactically valid URL and
    // defaults to https:// if the user typed a bare domain like "example.com".
    private String validateAndNormalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new InvalidUrlException("URL must not be blank");
        }

        // VARIABLE: candidate - the working copy we might prepend a scheme onto.
        String candidate = rawUrl.trim();
        if (!candidate.startsWith("http://") && !candidate.startsWith("https://")) {
            candidate = "https://" + candidate;
        }

        try {
            // Using URI first (modern, strict) then converting to URL both validates structure
            // AND gives us the object type Jsoup expects.
            URL url = URI.create(candidate).toURL();
            // A basic sanity check: reject anything without a real host, e.g. "https://"
            if (url.getHost() == null || url.getHost().isBlank()) {
                throw new InvalidUrlException("URL has no valid host: " + rawUrl);
            }
            return url.toString();
        } catch (IllegalArgumentException | MalformedURLException e) {
            throw new InvalidUrlException("'" + rawUrl + "' is not a valid URL");
        }
    }

    // METHOD: fetch - does the actual network call via Jsoup's connection builder.
    // Isolated into its own method so all the timeout/error translation logic lives in one place.
    private Connection.Response fetch(String url) {
        try {
            return Jsoup.connect(url)
                    .timeout(TIMEOUT_MS)
                    .followRedirects(true)
                    .ignoreContentType(true)   // don't let Jsoup itself reject non-HTML - we check manually for a clearer error message
                    .userAgent("Mozilla/5.0 (compatible; PagePulseBot/1.0; +https://digitalheroesco.com)")
                    .execute();
        } catch (SocketTimeoutException e) {
            throw new PageFetchException("Request to " + url + " timed out after " + TIMEOUT_MS + "ms", e);
        } catch (java.io.IOException e) {
            throw new PageFetchException("Could not reach " + url + ": " + e.getMessage(), e);
        }
    }

    // METHOD: parseDocument - hands the raw HTML body to Jsoup's parser, producing a
    // navigable Document object (basically a DOM tree we can query like the browser would).
    private Document parseDocument(Connection.Response response) {
        try {
            return response.parse();
        } catch (java.io.IOException e) {
            throw new PageFetchException("Fetched the page but could not parse its HTML", e);
        }
    }

    // METHOD: buildReport - walks the parsed Document and pulls out every metric the brief asks for.
    private AuditReport buildReport(String url, int status, long elapsedMs, Document doc) {
        // VARIABLE: title - Jsoup's built-in title() already trims and handles missing <title> as "".
        String title = doc.title();

        // VARIABLE: metaDescription - <meta name="description" content="..."> isn't a "field" Jsoup
        // exposes directly, so we select it by CSS selector and read its content attribute.
        Element metaTag = doc.selectFirst("meta[name=description]");
        String metaDescription = (metaTag != null) ? metaTag.attr("content") : "";

        // VARIABLE: h1Count - simple CSS selector count.
        int h1Count = doc.select("h1").size();

        // VARIABLE: imagesMissingAlt - LOOP over every <img> tag, counting ones with a
        // missing or empty alt attribute. hasAttr() checks presence; attr() would return "" either way,
        // so we need hasAttr() to also catch attributes that exist but are blank.
        Elements images = doc.select("img");
        int missingAlt = 0;
        for (Element img : images) {
            String alt = img.attr("alt");
            if (!img.hasAttr("alt") || alt.isBlank()) {
                missingAlt++;
            }
        }

        // VARIABLE: wordCount - take the visible text of the <body> (Jsoup strips tags for us),
        // split on whitespace, and count non-empty tokens.
        String bodyText = doc.body() != null ? doc.body().text() : "";
        int wordCount = bodyText.isBlank() ? 0 : bodyText.trim().split("\\s+").length;

        return new AuditReport(url, status, elapsedMs, title, metaDescription, h1Count, missingAlt, wordCount);
    }
}
