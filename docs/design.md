# Design — Page Pulse

Minimal by intent: this is an audit *tool*, not a marketing page. The design goal is that
someone can paste a URL and read the result in under 5 seconds — clarity over decoration.

## Color palette
| Token | Hex | Usage |
|---|---|---|
| Background | `#f5f6fa` | Page background |
| Surface | `#ffffff` | Report card |
| Text primary | `#1a1a1a` | Headings, values |
| Text secondary | `#666666` | Subtitle, labels, URL line |
| Primary / action | `#2952e3` | Button, links, loading state |
| Primary disabled | `#9aa8f5` | Button while loading |
| Error | `#b3261e` on `#fdecea` | Error banner |
| Info | `#2952e3` on `#eef1ff` | Loading banner |

## Typography
- Font: `Inter` (system-ui fallback) — clean, highly legible at small sizes, good for a
  data-dense report card.
- Scale:
  - H1 (page title): `2rem`, weight 700 (default bold)
  - H2 (audited page's title): default heading size within `.report`
  - Metric value: `1.4rem`, weight 600
  - Metric label / subtitle / URL line: `0.8–1rem`, secondary color

## Layout
- Single column, max-width `640px`, centered — this is a focused tool, not a dashboard;
  no reason to sprawl wide on large screens.
- Metrics rendered as a `grid`, `auto-fit` with `minmax(120px, 1fr)` — so it reflows from a
  5-across row on desktop down to 2–3 across on mobile without a manual breakpoint.
- 8px-based spacing rhythm (`8px`, `12px`, `14px`, `20px`, `24px` — multiples/near-multiples
  of 8) for consistent visual rhythm without a full design-token system (overkill for a
  one-page tool).

## States (all styled explicitly — see rules.md)
- **Idle:** empty form, no report card, no banners.
- **Loading:** blue info banner, button disabled + relabeled "Auditing…".
- **Error:** red banner with a plain-language message, no report card shown.
- **Success:** report card fades in with page title, metrics grid, meta description.

## Interaction details
- Button disables during the request — prevents duplicate submissions on a slow fetch.
- Input has `required` + `aria-label` for basic accessibility without extra libraries.
- Footer credit line is permanent chrome, not tied to any state — always visible per the
  task's live-build requirement.

## Deliberately not done
No dark mode, no animation library, no icon set — each would add surface area without
changing whether the tool does its one job clearly. Worth naming as a scope decision if
asked in the interview, not a gap that was missed.
