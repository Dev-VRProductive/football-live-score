---
name: analytics-docs-sync
description: Automated synchronization protocol enforcing single source of truth analytics documentation across FootKick Android Kotlin, Format Web, central events-registry.json, and the Format Admin Events Catalog.
---

# `analytics-docs-sync` — Telemetry & Analytics Auto-Sync Skill

Welcome to `analytics-docs-sync`. This skill defines the mandatory protocol for maintaining real-time alignment between telemetry implementations in Android (`FootKick`), Web (`format11-website`), and the Format Admin telemetry documentation.

---

## 1. The Strict Auto-Sync Mandate

> [!IMPORTANT]
> **Zero Documentation Drift Mandate:**
> Whenever any telemetry tracking event, parameter key, or action enum is added, modified, renamed, or deprecated in either:
> 1. The Android Kotlin codebase (`core/analytics/src/main/java/com/football/score/app/analytics/AnalyticsEvent.kt`, `AnalyticsHelperImpl.kt`, or feature modules), or
> 2. The Format Web codebase (`src/lib/gtag.ts` or component event handlers)
>
> The AI agent **MUST IMMEDIATELY and AUTOMATICALLY update**:
> 1. The central event registry: `/Users/dipesh.saini/format11/format11-admin/src/data/events-registry.json`
> 2. Verify and recompile the Events Catalog view in `format11-admin`.

---

## 2. Telemetry Architecture & Implementation Map

Format operates a dual-stream client telemetry pipeline:

```
                  ┌──────────────────────────────────────────────┐
                  │          FootKick Android App                │
                  │   (AnalyticsHelperImpl.kt - Dual Stream)     │
                  └───────────────┬──────────────────────────────┘
                                  │
                  ┌───────────────┴───────────────┐
                  ▼                               ▼
       ┌──────────────────────┐        ┌──────────────────────┐
       │ Firebase (GA4)       │        │ Mixpanel Ingestion   │
       │ logEvent(event.type) │        │ mixpanel.track()     │
       └──────────┬───────────┘        └──────────┬───────────┘
                  │                               │
                  └───────────────┬───────────────┘
                                  ▼
                  ┌───────────────────────────────┐
                  │ Cloudflare News Worker        │
                  │ GET /analytics (Proxy & Cache)│
                  └───────────────┬───────────────┘
                                  ▼
                  ┌───────────────────────────────┐
                  │ Format Admin Portal           │
                  │ - Live Monitor & Country Geo  │
                  │ - Event Funnels & Velocity    │
                  │ - Events Catalog (Registry)   │
                  │ - Developer System Logs       │
                  └───────────────────────────────┘
```

### Core Implementation References:
- **Event Constants:** `com.football.analytics.AnalyticsEvent.Types` in `FootKick: core/analytics/src/main/java/com/football/score/app/analytics/AnalyticsEvent.kt`
- **Parameter Constants:** `com.football.analytics.AnalyticsEvent.ParamKeys`
- **Action Constants:** `com.football.analytics.AnalyticsEvent.Action`
- **Dual-Stream Dispatcher:** `com.football.analytics.AnalyticsHelperImpl` (`firebaseAnalytics.logEvent` + `mixpanel.track`)
- **Central Registry:** `format11-admin/src/data/events-registry.json`
- **Catalog View:** `format11-admin/src/components/analytics/EventsCatalogView.tsx`

---

## 3. Standard Event Schema Specification

Every event in `events-registry.json` must conform strictly to the following schema:

```json
{
  "id": "string (unique snake_case identifier matching event.type)",
  "name": "string (event name as logged over the wire)",
  "platform": "'Firebase' | 'Mixpanel' | 'Both'",
  "category": "Navigation & Screens | Engagement & Discovery | Favorites & Personalization | Polls & Community | Media & Highlights | Settings & Preferences | Lifecycle & Permissions | Acquisition & Marketing | System & Diagnostics",
  "description": "Clear human-readable description of when and why the event triggers",
  "codeReference": "Fully qualified Kotlin/TypeScript symbol (e.g. com.football.analytics.AnalyticsEvent.Types.SCREEN_VIEW)",
  "sourceFile": "Relative filepath to source code (e.g. FootKick: core/analytics/src/main/java/com/football/score/app/analytics/AnalyticsEvent.kt)",
  "parameters": [
    {
      "key": "Parameter key string (max 40 chars for GA4 compliance)",
      "type": "String | Number | Boolean | Enum",
      "required": true,
      "example": "Representative sample value",
      "description": "Validation constraints, allowed enum values, or composite structure"
    }
  ],
  "status": "'Active' | 'Deprecated' | 'Planned'",
  "lastUpdated": "YYYY-MM-DD"
}
```

---

## 4. Trigger Conditions & Step-by-Step Procedure

### When modifying Android Kotlin:
1. **Analyze Change:** Inspect git diff or edits in `AnalyticsEvent.kt` or `AnalyticsHelperImpl.kt`.
2. **Update Registry:** Open `format11-admin/src/data/events-registry.json`:
   - If adding a new event: Append new entry with all parameter specs, types, and references.
   - If adding/altering a parameter: Update the `parameters` list of the respective event.
   - If renaming an event: Update `name`, `id`, and add a note in `description`.
   - Update `lastUpdated` date to the current date.
3. **Verify Admin Compile:** Run `npm run build` in `format11-admin` to ensure type-checking and bundling pass with zero errors.

### Parameter Limits & Guardrails:
- **Key Length:** Maximum 40 characters (Firebase GA4 limit enforced in `AnalyticsHelperImpl.kt:40`).
- **Value Length:** Maximum 100 characters (`extra.value.take(100)`).
- **Naming Convention:** Prefix app-specific events with `f11_` (e.g. `f11_screen_view`, `f11_poll_action`).

---

## 5. Verification Checklist

Before completing any task touching analytics:
- [ ] Central registry `src/data/events-registry.json` updated.
- [ ] Parameters, types, and example values validated.
- [ ] Code reference points to active symbol in codebase.
- [ ] `format11-admin` builds cleanly (`npm run build` exits 0).
