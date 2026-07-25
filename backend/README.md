# Page Pulse

A small tool that audits any URL: fetches the page and reports HTTP status, response time,
title, meta description, H1 count, images missing alt text, and word count.

Built for the Digital Heroes SDE internship task.

## Stack

- **Backend:** Java 17, Spring Boot 3.3, Jsoup (HTTP fetch + HTML parsing)
- **Frontend:** React + Vite

## Setup

### Backend
```
cd pagepulse
mvn spring-boot:run
```
Runs on `http://localhost:8080`.

### Frontend
```
cd pagepulse-frontend
npm install
npm run dev
```
Runs on `http://localhost:5173`. If your backend runs somewhere other than
`localhost:8080`, set `VITE_API_BASE` in a `.env` file.

## API Contract

### `POST /api/audit`

Request body:
```json
{ "url": "https://example.com" }
```

Success response `200`:
```json
{
  "url": "https://example.com",
  "httpStatus": 200,
  "responseTimeMs": 214,
  "title": "Example Domain",
  "metaDescription": "",
  "h1Count": 1,
  "imagesMissingAlt": 0,
  "wordCount": 28
}
```

Error responses:
- `400` — malformed URL or blank input (`InvalidUrlException` / validation failure)
- `502` — URL is well-formed but unreachable, times out, or isn't HTML (`PageFetchException`)
- `500` — anything unanticipated, caught by the global fallback handler

Error body shape:
```json
{ "error": "message here", "status": 400 }
```

### `GET /api/health`
Returns `200 OK` with a plain-text body. Used to confirm the server is up.

## Design Decisions

1. **Two exception types instead of one generic error.** `InvalidUrlException` (bad input,
   400) and `PageFetchException` (network/content problem, 502) are kept separate because
   they mean different things to the client — one says "fix what you typed," the other says
   "the target site is the problem, not you." A `@RestControllerAdvice` global handler
   converts both into consistent JSON instead of leaking stack traces, with a catch-all
   `Exception` handler as a last line of defense so the API never crashes on an unhandled case.

2. **Jsoup instead of a hand-rolled HTTP client + HTML parser.** Jsoup does the fetch and
   the DOM-style parsing in one library with built-in timeout support, which kept the service
   layer focused on *what* to extract rather than *how* to fetch and tokenize HTML. The
   trade-off is an extra dependency, but for a tool whose entire job is "fetch and read HTML,"
   that's the right call.

3. **Content-type is checked manually rather than left to Jsoug's default rejection.**
   `ignoreContentType(true)` is set so a non-HTML response (a PDF, an image) doesn't throw a
   generic Jsoup exception — instead the service checks the content-type itself and throws a
   `PageFetchException` with a message that says exactly what went wrong. This makes the "not
   HTML" failure mode explicit and testable rather than an implicit library quirk.

## Testing note

`AuditServiceTest` hits real public URLs (`example.com` and a deliberately invalid domain)
rather than mocking the HTTP layer. For a tool whose main job *is* talking to arbitrary real
websites, this gives higher-confidence tests for a small time cost. In a larger production
codebase I'd add a mocked-server test layer (e.g. WireMock) alongside these so the suite
doesn't depend on network access or example.com staying up.

## What I'd change with another day

Add a request-level rate limiter/cache so repeatedly auditing the same URL doesn't refetch
it every time, and stream partial results to the frontend instead of waiting for the full
report (useful for slow pages).

## AI usage note

Used Claude to scaffold the Spring Boot layer structure and Jsoup integration quickly, and
to sanity-check the exception-handling design. I decided the split between InvalidUrlException
and PageFetchException, wrote the actual extraction logic in AuditService, chose the specific
metrics/edge cases to test, and wrote this README and the frontend UI myself.
