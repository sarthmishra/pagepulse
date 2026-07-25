# Architecture — Page Pulse

## Tech stack
| Layer | Choice | Why |
|---|---|---|
| Backend | Java 17, Spring Boot 3.3 | Matches what's currently being learned; four-layer pattern applies cleanly |
| HTML fetch + parse | Jsoup 1.17 | One library for both HTTP fetch and DOM-style parsing, with timeout support built in |
| Frontend | React + Vite | Fast dev loop, matches prior project experience |
| Backend host | Render (free tier) | Straightforward Spring Boot deploys, no card required |
| Frontend host | Vercel or Netlify | Zero-config static/SPA hosting |

## Request flow
```
Browser (React form)
   │  POST /api/audit  { "url": "..." }
   ▼
AuditController          ← HTTP boundary only, no logic
   │  @Valid checks url isn't blank
   ▼
AuditService.audit()
   │  1. validateAndNormalize()  → InvalidUrlException if malformed
   │  2. fetch()                 → PageFetchException if unreachable/timeout
   │  3. content-type check      → PageFetchException if not HTML
   │  4. parseDocument()         → Jsoup Document
   │  5. buildReport()           → walks the DOM, builds AuditReport
   ▼
AuditReport (DTO) ──► JSON response, 200
      or
Exception ──► GlobalExceptionHandler ──► {error, status} JSON, 400/502/500
```

No database, no repository layer — every request is stateless, so the standard
controller → service → repository → database chain stops one layer early at the service.

## Folder structure

### Backend (`pagepulse/`)
```
src/main/java/com/pagepulse/
  PagepulseApplication.java     entry point
  controller/
    AuditController.java        HTTP boundary
  service/
    AuditService.java           fetch + parse + build report
  dto/
    AuditRequest.java           incoming { url }
    AuditReport.java            outgoing report shape
  exception/
    InvalidUrlException.java
    PageFetchException.java
    ErrorResponse.java          outgoing { error, status } shape
    GlobalExceptionHandler.java catches everything, never lets a raw 500 leak
src/test/java/com/pagepulse/service/
  AuditServiceTest.java         happy path + 2 failure cases
src/main/resources/
  application.properties
```

### Frontend (`pagepulse-frontend/`)
```
src/
  main.jsx        mounts <App /> into #root
  App.jsx          form, fetch call, loading/error/success states, Metric subcomponent
  index.css        all styling (single-file, see design.md)
index.html
```

## API contract
See `README.md` in the backend repo for the full request/response JSON — kept there
instead of duplicated here so there's one source of truth developers actually read.

## Deployment notes
- Backend needs `PORT` env var respected if Render assigns one dynamically — confirm
  `server.port=${PORT:8080}` in `application.properties` before deploying.
- Frontend needs `VITE_API_BASE` pointed at the deployed backend URL, set as a build-time
  env var on Vercel/Netlify, not hardcoded.
- CORS is currently wide open (`@CrossOrigin(origins = "*")`) for dev speed — fine for a
  take-home task, would be tightened to the actual frontend origin in a real product (see
  `rules.md`).
