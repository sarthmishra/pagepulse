# PRD — Page Pulse

## What it is
A web tool that takes any URL and returns a quick technical/SEO audit of that page: HTTP
status, response time, title, meta description, H1 count, images missing alt text, and word
count. Built as the SDE task for the Digital Heroes internship qualification.

## Why it exists (targeted users)
Two audiences, in order of who this was actually built for:
1. **Digital Heroes evaluators** — the immediate reader. They need to see correctness, clean
   error handling, and clear API design within a few minutes of poking at it.
2. **A hypothetical real user** — a marketer, small-business owner, or developer who wants a
   fast sanity check on a page (their own, a competitor's, a client's) without installing
   anything or reading a full Lighthouse report.

Designing for audience 2 honestly is what makes the submission read as a real product
instead of a checkbox exercise for audience 1 — that's the judgment call driving most of the
UX decisions below.

## Core features (must-have, in scope)
- Submit a URL, get back a structured report (see `architecture.md` for the exact contract).
- Handle three failure modes distinctly and never crash: malformed input, unreachable/timed
  out target, non-HTML response.
- A frontend that shows loading / empty / error / success states — no dead air, no silent
  failure.
- Deployed publicly, with the required Digital Heroes footer credit line.

## Explicitly out of scope (v1)
- User accounts, saved history, or a database — every audit is stateless and one-shot.
- Full Lighthouse-style scoring (performance budgets, accessibility tree, etc.) — this is a
  fast surface-level check, not a replacement for Lighthouse.
- Crawling multiple pages of a site — single URL in, single report out.

## Success criteria
Maps directly to the task's scoring rubric:
- **Correctness & error handling (40%)** — three exception paths are distinct and tested.
- **Code quality & structure (35%)** — controller/service/dto/exception layering, no logic in
  the controller.
- **API design (25%)** — one predictable endpoint, one predictable error shape.

Task B adds: test coverage on the parsing logic, a README a stranger could onboard from, and
a Loom that shows genuine self-critique, not just a demo.

## Non-functional requirements
- Response time budget: reject/timeout a fetch after 8s rather than hang.
- The API must return a *consistent* JSON error shape (`{error, status}`) for every failure
  mode, so the frontend never has to special-case parsing.
