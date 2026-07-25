# Phases — Page Pulse

(Filename is `phases.md` — kept the natural spelling so it sorts sensibly next to the others.)

## Phase 1 — Backend scaffold ✅ done
- Maven project, four-layer structure, DTOs, custom exceptions, global handler.
- `AuditService` fetch + parse + report logic.
- **Status:** code written, not yet compiled locally (Maven Central unreachable from the
  build sandbox — needs a run in IntelliJ to confirm it builds clean).

## Phase 2 — Frontend scaffold ✅ done
- Vite + React app, single-page form, all 4 UI states, styled.
- **Status:** `npm install` + `npm run build` both verified clean.

## Phase 3 — Local integration test ⬜ next
- Run backend (`mvn spring-boot:run`) and frontend (`npm run dev`) side by side.
- Manually trigger all three error paths: blank URL, garbage string, unreachable domain,
  non-HTML URL (e.g. a direct PDF link) — confirm each returns the right status + message.
- Fix any compile errors IntelliJ surfaces that the sandbox couldn't catch.

## Phase 4 — Deploy ⬜
- Backend → Render: connect repo, confirm `server.port=${PORT:8080}`, deploy, verify
  `/api/health`.
- Frontend → Vercel/Netlify: set `VITE_API_BASE` to the live backend URL, deploy.
- Confirm the footer credit line renders and links out correctly on the live deploy.

## Phase 5 — Task B: tests, README, self-critique ⬜
- Run `AuditServiceTest` locally, confirm all 3 pass against the live/local backend.
- Review README against the actual deployed contract — update anything that drifted.
- Record the Loom: live demo + one deliberately-triggered error state + one honest thing
  you'd change with more time.

## Phase 6 — Repo + submission ⬜
- Push backend + frontend to one public GitHub repo (suggest `backend/` and `frontend/`
  subfolders, one root README linking to both).
- Google Drive folder named `SDE_SarthMishra`, set to "anyone with the link," containing:
  live URLs, repo link, Loom link.
- Follow @realshreyanshsingh, then DM the Drive link.

## How this file gets used
Check a box mentally (or literally edit this file) as each phase closes. `memory.md` is
where the *decisions and reasoning* behind each phase get logged — this file just tracks
sequence and status.
