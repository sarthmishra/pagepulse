# Rules — Page Pulse

## Libraries: use
- **Spring Boot starters** (`web`, `validation`) — don't hand-roll what the starter already
  gives you (JSON serialization, embedded server, bean validation wiring).
- **Jsoup** for anything touching HTML — fetching or parsing. Don't mix in a second HTTP
  client (e.g. `RestTemplate`/`WebClient`) just for the fetch step; Jsoup's `.execute()`
  already gives status code, headers, and body in one round trip.
- **JUnit 5 + Spring Boot's built-in test starter** — no need for Mockito here since
  `AuditService` has no dependencies of its own to mock.

## Libraries: avoid
- **Lombok** — skipped deliberately. It saves typing getters/constructors, but it also hides
  the exact mechanics (constructor injection, immutability) that are actively being learned
  right now. Fine to introduce later once the underlying pattern is second nature.
- **A second JSON library** (e.g. Gson) — Jackson ships with Spring Boot's web starter
  already; adding another just for style creates two ways to do the same thing.
- **Any HTML-scraping shortcut that skips validation** — e.g. blindly regex-matching `<title>`
  out of raw text. Jsoup's DOM parsing exists specifically so this project doesn't need to.

## Error handling conventions
- Every checked failure mode gets its **own exception type**, not a generic
  `RuntimeException("something broke")`. If you can't name what went wrong, you can't decide
  the right HTTP status for it.
- **All exception → JSON translation lives in `GlobalExceptionHandler`.** Controllers and
  services never build an error response by hand — they just throw.
- **Status code mapping is fixed and documented:**
  - `400` — the request itself is bad (blank/malformed URL)
  - `502` — the request is fine, but the *target* site failed (timeout, unreachable, non-HTML)
  - `500` — unanticipated — should be rare, and if one shows up during testing, it means a
    new exception type is probably needed, not that the catch-all should quietly absorb it
- **Never let a raw stack trace reach the client.** The catch-all `Exception` handler exists
  specifically to guarantee this, per the task's "never a crash" requirement.

## Frontend conventions
- Every async call has all four states handled: idle, loading, error, success. No state
  should ever be ambiguous (e.g. an empty screen that could mean "loading" or "failed").
- No hardcoded backend URL — always `VITE_API_BASE`, defaulting to localhost for dev.
- Keep it a single component (`App.jsx`) plus one tiny subcomponent (`Metric`) until there's
  an actual second page or a rerender-performance problem — don't split files preemptively.

## Naming conventions
- DTOs are named for their direction: `AuditRequest` in, `AuditReport`/`ErrorResponse` out.
  Never reuse one class for both a request and a response shape, even if the fields overlap.
- Exceptions are named for the failure, not the layer that throws them
  (`InvalidUrlException`, not `ServiceException`).

## What "done" looks like for a task
- Compiles/builds clean.
- Every documented failure mode has been manually triggered and produces the documented
  status + message.
- README's API contract matches the actual code, not an earlier draft of it.
