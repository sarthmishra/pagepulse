# Page Pulse

A small tool that audits any URL: paste a link, get back HTTP status, response time, title,
meta description, H1 count, images missing alt text, and word count.

Built for the Digital Heroes SDE internship qualification task.

**Live demo:** https://pagepulse-jdtd.onrender.com (backend) · https://pagepulse-dj6sv4o44-sarth-s-team.vercel.app (frontend)
**Loom walkthrough:** _(add link once recorded)_

## Structure

```
backend/    Java 17 + Spring Boot 3.3 + Jsoup — fetches and parses the page, exposes /api/audit
frontend/   React + Vite — single-page form that calls the backend and renders the report
docs/       Project planning docs: PRD, architecture, rules, phases, design system, session log
```

## Quick start

```bash
# Backend (runs on :8081 by default — see backend/src/main/resources/application.properties)
cd backend
mvn spring-boot:run

# Frontend (runs on :5173, needs a .env pointing at the backend — see frontend/README section below)
cd frontend
echo "VITE_API_BASE=http://localhost:8081" > .env
npm install
npm run dev
```

Full API contract and design decisions: [`backend/README.md`](backend/README.md).
Full planning docs: [`docs/`](docs).

## AI usage note

Built with Claude for scaffolding the Spring Boot layer structure, the Jsoup integration, and
debugging local setup issues (port conflicts, a stale dev-server process, a Safari-specific
error-handling bug). Architecture decisions, the actual extraction logic, UI design, and this
project's documentation set were reviewed and directed throughout — see `docs/memory.md` for
a session-by-session log of what was built and why.
