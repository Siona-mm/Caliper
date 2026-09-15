# Caliper Dashboard — Design & Implementation Spec
**Purpose:** ground-truth reference for an AI coding agent (Codex) so it implements the approved design exactly, instead of reinterpreting or "redesigning" it. Feed this file to Codex alongside the three reference screenshots. Save it as `AGENTS.md` (or `DESIGN.md` referenced from `AGENTS.md`) at the repo root — Codex CLI reads `AGENTS.md` automatically at the start of every session, so this becomes standing context it can't "forget" partway through a task.

---

## 0. Locked decisions (do not re-litigate these)

| Decision point | Chosen | Rejected |
|---|---|---|
| Overview concept | Combine "portfolio-focused overview" + "macro-scenario comparison" | Either concept alone |
| Navigation | **Sidebar**, fixed left, ~240px | Top nav bar |
| Customer detail | **Full page** (`/customers/:id`) | Modal/popup |
| Data | Real Caliper fields (see §5) mapped into the existing layout | Redesigning layout around the data |
| Cross-filtering | Clicking a segment (e.g. "Approve") in the main distribution chart filters the rest of the dashboard to that cohort | Independent, unlinked charts |

Reference screenshots and what each one locks in:
- `call_VJ...png` → **Portfolio Overview**, sidebar nav, combined concept, real data. This is the primary layout target for the main dashboard.
- `call_yic...png` → **Customer Detail**, full page. This is the layout target for the detail route.
- `call_YGO...png` → superseded top-nav concept. Useful only for two things Codex should still borrow: the **Attention Queue table columns** (Risk Band + Reason columns) and the **Scenario Stress mini-list** in the macro panel — everything else (top nav, layout shell, color scheme) is superseded by `call_VJ`.

If Codex is ever unsure which of two screenshots to follow, **`call_VJ` and `call_yic` win**; `call_YGO` only supplies the two data-presentation ideas named above.

---

## 1. Design tokens

Colors below were sampled directly from the reference PNGs (pixel-picked, not guessed). Treat them as a strong starting point, not gospel — before finalizing, have Codex (or you) open the reference images in an image tool and confirm any token it's about to rely on heavily (e.g. the exact brand gradient). Do not let Codex invent replacement colors "because they look nicer."

### 1.1 Color palette

```css
:root {
  /* Brand */
  --caliper-logo-gradient-start: #F97316; /* orange */
  --caliper-logo-gradient-end:   #2563EB; /* blue — logo mark is an orange→blue diagonal split */

  /* Neutrals */
  --color-bg-app:        #FAFAFA;  /* page background, very light warm gray */
  --color-bg-surface:    #FFFFFF;  /* cards, sidebar, table rows */
  --color-border:        #ECEEF2;  /* card borders, dividers, table row separators */
  --color-text-heading:  #282C58;  /* navy — page titles, card titles, big KPI numbers */
  --color-text-body:     #454971;  /* secondary/muted navy-gray — labels, captions */
  --color-text-muted:    #8A8FA3;  /* tertiary — timestamps, helper text */

  /* Status semantics (used consistently across risk band, recommendation, KPI icons) */
  --color-approve:        #0A783D;  /* solid green — bars, "Approve" label */
  --color-approve-bg:     #E9F6EF;  /* light green — icon chip / badge background */
  --color-review:         #F67A01;  /* solid orange/amber — bars, "Review" label */
  --color-review-bg:      #FDF5EE;  /* light orange — icon chip / badge background */
  --color-reject:         #DC0B07;  /* solid red — bars, "Reject" label */
  --color-reject-bg:      #FCEEEE;  /* light red/pink — icon chip / badge background */
  --color-critical:       #E84E4D;  /* solid red-orange — "Critical" solid badges */
  --color-info:            #2563EB; /* blue — "Average Macro-Adjusted PD" icon, links, active nav */
  --color-info-bg:         #ECF3FF;

  /* Sidebar */
  --color-sidebar-bg:          #FAF9FA;
  --color-sidebar-active-bg:   #EDF3FC;  /* background behind the active nav row */
  --color-sidebar-active-text: #2563EB;
  --color-sidebar-text:        #454971;
}
```

### 1.2 Typography
- Font family: system sans-serif stack (Inter/SF/Segoe fallback chain reads correctly against the screenshots — do not introduce a display/serif font).
- Page title (e.g. "Customer 25054", "Risk Triage Dashboard"): ~28–32px, 700 weight, `--color-text-heading`.
- Card/section title (e.g. "Current Recommendation Distribution"): ~16–18px, 600 weight, `--color-text-heading`.
- KPI big number: ~28–32px, 700 weight, `--color-text-heading`.
- KPI label / caption: ~13px, 500 weight, `--color-text-body`.
- Table header: ~13px, 600 weight, uppercase-off, `--color-text-body`, sits on a hairline `--color-border` bottom rule, not a filled background.
- Table cell: ~14px, 400/500 weight.

### 1.3 Spacing, radius, elevation
- Base spacing unit: 4px. Card padding ≈ 24px. Gap between KPI cards / grid cards ≈ 16–20px.
- Border radius: small and consistent — **8px** for cards, **6px** for buttons/badges/inputs, and **full (pill)** for status badges. The active navigation row uses a flat full-width highlight with a blue left-side indicator, not a pill.
- Shadows: minimal to none. Cards are distinguished by a 1px `--color-border` outline, not drop shadow. If any shadow is used it should be a barely-visible `0 1px 2px rgba(16,24,40,0.04)` — do not let Codex add Material-style heavy shadows.
- Borders: 1px solid `--color-border` everywhere; no heavier borders.

### 1.4 Iconography
- Line icons (not filled), ~20px, sitting inside a 40px rounded-square/circle chip colored with the matching `-bg` token (e.g. red triangle-alert icon inside `--color-reject-bg`).
- Status dots (Critical/Review/Approve/Reject in tables) are small solid-color circles (~8px) using the solid semantic color, placed left of the label text.

---

## 2. Global layout

```
┌───────────┬──────────────────────────────────────────────────────────────┐
│           │  Top bar: [Portfolio ▾]         [date]  [search]  [🔔] [avatar▾] │
│  Sidebar  ├──────────────────────────────────────────────────────────────┤
│  (fixed,  │  Page content (scrolls independently of sidebar)             │
│  240px)   │                                                              │
│           │                                                              │
└───────────┴──────────────────────────────────────────────────────────────┘
```

- **Sidebar** (`--color-sidebar-bg`, fixed width ~240px, full viewport height): logo + wordmark at top; nav items with icon + label; active item gets a full-width `--color-sidebar-active-bg` row, `--color-sidebar-active-text`, and a blue left-side indicator; a hairline divider precedes the bottom footer, which contains Settings only. Account/profile controls live only in the top-right application bar.
- **Top bar**: portfolio selector dropdown (left), then a right-aligned cluster of date display, global search input, notification bell (with unread-count badge when >0), and user avatar/menu. This bar belongs to the content area, not the sidebar — it does not repeat the sidebar's nav.
- **Content area**: max-width fluid, consistent outer padding (~32px), vertical rhythm of ~24px between sections.
- Sidebar nav items (in order, matching `call_VJ`): Portfolio Overview, Customers, Macro Scenarios, Models, Monitoring, Reports — then a divider — Settings at the bottom. Do not duplicate the top-bar account menu in the sidebar.

---

## 3. Page inventory

| Route | Screenshot ref | Contents |
|---|---|---|
| `/` (Portfolio Overview) | `call_VJ` | KPI row → Recommendation Distribution (stacked bar) + Current Macro panel → Scenario Impact Comparison (5 cards) + High-Risk Customer Watchlist |
| `/customers/:id` | `call_yic` | Header (name, risk badge, recommendation badge, prev/next nav) → 6-stat summary row → Customer Information + Macro Adjustment (two-column) → Scenario Analysis (4 cards) |
| `/customers` | not shown | List/table view feeding into `/customers/:id`; reuse the watchlist table component full-width with pagination (see `call_YGO`'s "Showing 1–10 of 25,000" pattern for pagination affordances) |
| `/macro-scenarios`, `/models`, `/monitoring`, `/reports`, `/settings` | not shown | Out of scope for this pass — stub with nav working and an empty-state placeholder; do not let Codex invent full designs for these |

---

## 4. Component specs

### 4.1 KPI card row (Portfolio Overview, top)
6 cards, equal width, single row (wraps on narrow viewports): Total Customers, Average Macro-Adjusted PD, Critical, Review, Approve, Reject. Each card: icon chip (top-left) → label (small, muted) → big number → subtext (e.g. "13.2% of portfolio", colored to match status where the metric is a status count, plain gray for the neutral ones).

### 4.2 Current Recommendation Distribution
- Section header with a small ⓘ info icon and a download icon, top-right. Do not include a "View by: Number of Customers / % of Portfolio" dropdown; the count and percentage are already both shown together in each column header.
- Three column headers above the bar (Approve / Review / Reject) each showing count + percentage, colored with the solid semantic color.
- Next to each segment's percentage, show a small period-over-period delta: a trend arrow (▲/▼/—) plus a signed percentage-point value (for example, "+0.4pp"), comparing the current snapshot to the immediately prior snapshot for that same segment.
  - "Prior snapshot" means the most recent `macro_snapshot_date` strictly earlier than the current snapshot.
  - Color the delta green when the segment is trending toward safety (Approve share up, or Reject share down), red when it is trending toward risk (Approve share down, or Reject share up), and neutral gray for Review or a ~0 change.
  - Keep the delta visually secondary—smaller and lighter than the main percentage, like a footnote rather than a competing number.
  - If there is no prior snapshot to compare against, omit the delta for that segment rather than showing "0.0pp" or an error state. Do not seed synthetic historical snapshots to force a delta to display.
- Single horizontal 100%-stacked bar in the three semantic colors, proportional to segment size.
- A 0–100% axis ruler below the bar.
- **This bar is the primary cross-filter trigger** — see §6.

### 4.3 Current Macro panel
Key/value grid (2 columns): Snapshot Date, Macro Regime (as a colored pill, e.g. green "Favorable" / amber "Tightening"), Macro Score (top-right, large, colored), Macro Multiplier, Unemployment Rate (U3), GDP Growth (YoY), Inflation (YoY), Fed Funds Rate, Yield Curve (10Y–2Y). One-line descriptive caption under the regime pill (e.g. "Tailwinds present with low risk.").

### 4.4 Scenario Impact Comparison
Row of scenario cards (5 in `call_VJ`: Current Macro, Baseline, Recovery, Mild Stress, Severe Stress; 4 in `call_yic`'s per-customer version). Each card: colored top accent bar matching scenario tone (blue/gray neutral, green favorable, orange mild, red severe) → scenario name + one-line subtitle → big PD% number in that scenario's color → mini decision-composition breakdown (3 rows: colored dot + label + count, right-aligned).

### 4.5 High-Risk Customer Watchlist / Attention Queue
Table, columns: Customer ID, Age, Credit Limit, Adjusted PD, (Risk Band — dot + label), Recommendation (colored pill/link), Reason (short free text, from `call_YGO`). Sortable column header caret on Adjusted PD. "View all" link top-right on the dashboard widget version; full pagination controls on the standalone `/customers` list view.

### 4.6 Customer Detail page (`call_yic`)
- Breadcrumb (`Customers / Customer {id}`) then H1 `Customer {id}` with a risk badge and a recommendation badge inline, and Previous/Next Customer + Back to Customers controls top-right.
- 6-stat row: Base Default Probability, Macro-Adjusted PD, PD Change (Macro) (with up/down arrow + direction word), Adjusted Recommendation (as badge), Actual Default Next Month, Predicted Default.
- Two side-by-side cards: **Customer Information** (Customer ID, Sex Code, Actual Default Next Month, Age, Education Code, Predicted Default, Credit Limit, Marriage Code) and **Macro Adjustment** (table: Base vs Current-Macro vs Change, rows = Macro Regime, Macro Score, Macro Multiplier, Default Probability, Risk Band, Recommendation), snapshot-dated in the card header.
- **Scenario Analysis** row: 4 cards (Baseline, Recovery, Mild Stress, Severe Stress), each with PD% and a "Change vs. Current" delta in green (improvement) or red (worsening).

---

## 5. Data model / field mapping

Map UI labels to underlying fields exactly like this — don't let Codex rename or restructure fields to "clean them up":

**Customer record**
| UI label | Field |
|---|---|
| Customer ID | `customer_id` |
| Age | `age` |
| Sex Code | `sex_code` |
| Education Code | `education_code` |
| Marriage Code | `marriage_code` |
| Credit Limit | `credit_limit` |
| Base Default Probability | `base_default_probability` |
| Macro-Adjusted PD | `macro_adjusted_pd` |
| PD Change (Macro) | derived: `macro_adjusted_pd - base_default_probability` |
| Risk Band | `risk_band` (enum: Critical / Review / Approve — note: watch the wording collision between "Review" as a *risk band* and "Review" as a *recommendation*; keep them as distinct fields even though the label text matches) |
| Recommendation | `recommendation` (enum: Approve / Review / Reject) |
| Reason | `reason` (free text) |
| Actual Default Next Month | `actual_default_next_month` |
| Predicted Default | `predicted_default` |

**Macro snapshot**
| UI label | Field |
|---|---|
| Snapshot Date | `macro_snapshot_date` |
| Macro Regime | `macro_regime` |
| Macro Score | `macro_score` |
| Macro Multiplier | `macro_multiplier` |
| Unemployment Rate (U3) | `unemployment_rate` |
| GDP Growth (YoY) | `gdp_growth_yoy` |
| Inflation (YoY) | `inflation_yoy` |
| Fed Funds Rate | `fed_funds_rate` |
| Yield Curve (10Y–2Y) | `yield_curve_10y_2y` |

**Scenario result** (one row per scenario per customer, or aggregated per portfolio)
| UI label | Field |
|---|---|
| Scenario name | `scenario_name` (Current Macro / Baseline / Recovery / Mild Stress / Severe Stress) |
| PD under scenario | `scenario_adjusted_pd` |
| Change vs current | derived: `scenario_adjusted_pd - macro_adjusted_pd` |
| Decision composition | `approve_count`, `review_count`, `reject_count` (portfolio-level) |

---

## 6. Cross-filtering behavior (exact spec — implement literally)

1. Clicking a segment of the Recommendation Distribution bar (or its column header) sets a global `activeCohortFilter = 'approve' | 'review' | 'reject' | null`.
2. When set, every other data-driven widget on the Portfolio Overview page (Scenario Impact cards, High-Risk Watchlist, KPI subtext percentages) re-computes against only customers whose `recommendation` matches the filter. The Current Macro panel does **not** filter (it's a portfolio-level macro snapshot, not a customer aggregate).
3. The active segment gets a visual "selected" treatment (e.g. slightly darker fill or a border ring); the other two segments dim to ~60% opacity.
4. Clicking the same segment again clears the filter (toggle, not one-way).
5. Show a small dismissible filter chip near the page title, e.g. "Filtered: Approve ✕", so the state is never invisible.
6. This filter is client-side/UI state only unless the dataset is too large to filter client-side — if the customer set is large (matches "30,000 customers" scale in the screenshots), the filter should trigger a server query with the same `recommendation` predicate rather than filtering an already-fetched full dataset in the browser.

---

## 7. Working protocol — do not one-shot this

This is a **stop-and-check** build, not an autonomous one. Codex should treat every phase in §7 as its own turn, not run through all of them back-to-back because it "has enough context to keep going."

Explicit rules for Codex to follow:
- **Implement exactly one phase from §7, then stop.** Do not start the next phase in the same response/turn, even if the path forward seems obvious.
- **After finishing a phase, report back before touching anything else:** what you built, which files changed, which §9 checklist items you believe pass, and anything you weren't sure about while building it (a color, a field, a layout call you had to interpret).
- **Ask, don't assume, whenever you hit one of these:** the reference screenshots don't show a state (loading/empty/error, a hover/focus state, a breakpoint), a data field doesn't cleanly map to §5, an interaction isn't fully specified in §6, or you're tempted to add something (a feature, a color, a shadow, a component) that isn't named anywhere in this doc. Pause and ask a specific question — don't pick the "reasonable default" and move on silently.
- **Never silently reinterpret a locked decision from §0.** If something seems to conflict with §0 (e.g. it looks like a modal would be easier than the full page), say so and ask rather than quietly doing what's easier.
- **No drive-by refactors.** If you notice something in the existing codebase you think should change outside the current phase's scope, name it and ask — don't fix it inline.
- Small, reviewable diffs per phase are the goal — if a phase still feels big, ask whether to split it further before starting.

## 7a. Build order for Codex (one phase per turn — see the protocol above)

1. **Tokens & shell** — set up the CSS variables/Tailwind theme extension from §1, the sidebar+topbar shell from §2, and routing stubs for §3. No real data yet — static placeholder content is fine.
2. **Portfolio Overview: KPI row + Distribution bar** — wire to real customer data; no cross-filter yet.
3. **Portfolio Overview: Macro panel + Scenario cards** — wire to macro snapshot + scenario tables.
4. **High-Risk Watchlist widget + `/customers` full list** — table component, sorting, pagination.
5. **Cross-filtering** — implement §6 exactly; verify with the toggle behavior explicitly.
6. **Customer Detail full page** — `/customers/:id`, all sections from §4.6, prev/next navigation wired to actual adjacent records (not just id±1 if IDs aren't sequential).
7. **Polish pass** — empty states, loading states, error states, responsive behavior at tablet width (sidebar collapses to icons-only or a drawer — pick one and be consistent).

---

## 8. Guardrails — tell Codex this explicitly, verbatim if useful

- Do not redesign the layout, spacing, or color scheme "for improvement." Match the reference screenshots and this spec. If something is genuinely ambiguous, flag it and ask rather than inventing a resolution.
- Do not invent new colors outside the token list in §1.1. If a new semantic state is needed that isn't covered, ask before adding a color.
- Do not skip loading/empty/error states — but do not gold-plate them either; a simple, on-brand version is enough.
- Do not merge the "Risk Band = Review" and "Recommendation = Review" concepts into one field — they are computed differently and can disagree.
- Every phase in §7 should end in something visually diffable against the reference screenshot before starting the next phase — don't let multiple phases get combined into one giant unreviewed commit.
- If real data volume (30k customers) makes a client-side operation slow, say so and propose a server-side approach rather than silently shipping something that will fall over in production.

---

## 9. Acceptance checklist (use per phase)

- [ ] Sidebar width, active-item styling, and item order match §2
- [ ] Card corner radius, border, and padding match §1.3
- [ ] Status colors used consistently (same green/orange/red everywhere a given status appears — badges, bars, dots, KPI subtext)
- [ ] KPI row shows correct counts/percentages that sum correctly (Critical+Review+Approve+Reject counts reconcile with Total Customers where applicable)
- [ ] Distribution bar segment widths are proportional to real percentages, not fixed
- [ ] Cross-filter toggles on/off, dims unselected segments, shows a dismissible chip, and correctly narrows the watchlist + scenario cards
- [ ] Customer Detail page reachable from the watchlist row click, and Prev/Next actually moves between real adjacent customer records
- [ ] No fields renamed or restructured relative to §5
