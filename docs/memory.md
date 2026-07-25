# Memory — Page Pulse

Running log of decisions, state, and open questions. Updated at the end of each working
session so context never has to be rebuilt from scratch.

---

## 2026-07-24 — Session 1

**Context:** Digital Heroes internship SDE task kit received. Role confirmed as Software
Development (SDE), Task A (build "Page Pulse" URL auditor) + Task B (tests, README, Loom).
Deadline: 25 July 2026.

**Decisions made:**
- Stack: Spring Boot backend (deliberate choice — currently learning it, wanted the practice
  over defaulting to the faster/familiar Node route) + React/Vite frontend.
- No database — every request is stateless, so the layer chain stops at
  controller → service (no repository).
- Two custom exception types (`InvalidUrlException` 400, `PageFetchException` 502) instead
  of one generic error, so failure modes map to distinct, meaningful status codes.
- Jsoup chosen over a separate HTTP client + parser combo — one library does both jobs.
- Lombok deliberately skipped — priority is understanding constructor injection and
  boilerplate right now, not hiding it.

**Built this session:**
- Full backend: `PagepulseApplication`, `AuditController`, `AuditService`, DTOs
  (`AuditRequest`, `AuditReport`), exceptions (`InvalidUrlException`, `PageFetchException`,
  `ErrorResponse`, `GlobalExceptionHandler`), `application.properties`.
- `AuditServiceTest` — happy path + 2 failure cases (garbage URL, unreachable host).
- Full frontend: Vite + React app, single `App.jsx` with 4 explicit UI states, `index.css`.
- `README.md` covering setup, API contract, 3 design decisions.
- This documentation set (prd/architecture/rules/phases/design/memory).

**Verified:**
- Frontend: `npm install` + `npm run build` both succeeded in the build sandbox.
- Backend: **not yet compiled** — Maven Central isn't reachable from the sandbox network, so
  compilation needs to happen locally in IntelliJ. Code was reviewed by hand for import/type
  correctness but this is not the same guarantee as a real build.

**Open questions / next session:**
- Does the backend actually compile in IntelliJ? (Phase 3, first thing to check.)
- Render vs. another free host for the backend — Render was the default assumption, not yet
  confirmed against current free-tier limits.
- Repo structure: one monorepo with `backend/`/`frontend/` subfolders, or two repos? Leaning
  monorepo for a single task submission, not yet finalized.

**Not yet started:** Phases 3–6 (local integration test, deploy, Task B recording, repo +
submission).
