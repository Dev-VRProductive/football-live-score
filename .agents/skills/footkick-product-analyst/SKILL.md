---
name: footkick-product-analyst
description: Reviews features, UI/UX consistency, telemetry/analytics tracking, and product requirements for FootKick.
---

# FootKick Product & Feature Specifications

This document serves as the guide for functional features, ads monetization systems, real-time sync
systems, analytics schemas, and UI/UX standards in the FootKick ecosystem (Android client and
Cloudflare Workers). Use this guide to review product implementations.

---

## 1. Feature Specifications

FootKick covers a wide suite of sports score delivery capabilities:

* **Matches**: Live score updates, lineups (starting XI, substitutes, coaches, formations),
  statistical charts (possession, shots, cards, fouls), and Head-to-Head (H2H) history.
* **Leagues**: Country categories, league header configurations, standings tables, top scorers list,
  and promotion/relegation zones.
* **Players & Teams**: Career profiles, current transfers history, squad listings, team schedules,
  and home venue details.
* **Odds & Predictions**: Live match predictions and odds. Access to premium predictions is gated
  behind rewarded ad completions.
* **Favorites**: User selection bookmarks that prioritize fixtures, news, or league statistics
  throughout the application dashboard.
* **News & Highlights**: Integrated text article lists and Youtube match highlight integrations.

---

## 2. Ads Monetization & Mediation System

FootKick utilizes a dual-tier Ad config and mediation pipeline to maximize revenue and ensure ad
rendering fail-safes.

### 2.1 Placements & Mediators Schema

* **Placements**: Named locations throughout the app UI (e.g., `MATCH_LISTING_AD_UNIT`,
  `H2H_LISTING_AD_UNIT`, `HOME_AD_UNIT`).
* **Mediators**: Providers configured for a placement (e.g. Unity Ads, Google AdMob).

```json
{
  "placements": {
    "home_ad_unit": {
      "key": "home_ad_unit",
      "ad_type": "BANNER",
      "refresh_rate": 30,
      "mediators": [
        {
          "id": "med_admob_001",
          "mediator_name": "ADMOB",
          "unit_id": "ca-app-pub-3940256099942544/6300978111",
          "role": "PRIMARY",
          "priority": 1,
          "is_bidding": false
        },
        {
          "id": "med_unity_002",
          "mediator_name": "UNITY",
          "unit_id": "unity_placement_home",
          "role": "FALLBACK",
          "priority": 2,
          "is_bidding": true
        }
      ]
    }
  }
}
```

### 2.2 Sync Lifecycle

1. The app executes `syncAdUnits()` in repositories during sync triggers.
2. The repository calls the centralized network source (`getAdsConfig()`).
3. If successful, configurations are saved to the Room database (`FootKickDatabase.adUnitDao()`).
4. If sync fails, standard hardcoded defaults are injected (`saveFallbackAdUnits()`) to ensure zero
   blank spots in the app.

---

## 3. Real-Time Telemetry & Notification Engine

Real-time score alerts leverage Cloudflare Worker crons coordinated with the client app:

```
  +------------------+
  |  Sports API      |
  +--------+---------+
           | (Every 1 min)
           v
  +------------------+           +---------------+
  |  CF Cron Worker  +---------->+  Global L2 KV | (Checks for delta)
  +--------+---------+           +---------------+
           | (State Shift Alert)
           v
  +------------------+
  |  Firebase FCM    |
  +--------+---------+
           | (Push Notification)
           v
  +------------------+
  |  FootKick App    |
  +------------------+
```

### 3.1 Live Notification Process

1. A cron worker running every 1 minute on Cloudflare Workers queries live fixtures
   (`fixtures?live=all`).
2. The worker extracts state deltas (e.g., Goal, Yellow/Red Card, VAR, Full-time status) by checking
   current values against historical edge caches (L2 global KV store).
3. If a delta is discovered, a Firebase FCM push notification payload is formatted and sent.
4. The FootKick client app parses incoming payloads via `FirebaseMessagingWorker` and shows a system
   notification or triggers a widget sync query (`getWidgetDetail()`).

---

## 4. Telemetry Logging Standard

Verify that any feature addition or rewrite incorporates analytics hooks via
`AnalyticsHelper.logEvent(event)`:

### 4.1 Log Event Properties

* **Event Type**: Define the event classification (e.g., `AnalyticsEvent.Types.COMMON_ACTION`).
* **Parameters**: Key-value list specifying actions and contextual attributes.

```kotlin
analyticsHelper.logEvent(
    AnalyticsEvent(
        type = AnalyticsEvent.Types.COMMON_ACTION,
        params = listOf(
            AnalyticsEvent.Param(
                key = AnalyticsEvent.ParamKeys.ACTION,
                value = AnalyticsEvent.Action.MATCH_CALENDAR
            )
        )
    )
)
```

---

## 5. UI/UX & Polish Rules

* **System Theme Integration**: Never use absolute color values (`Color.Red`, `#FF0000`). Bind
  layouts to Compose theme wrappers (`MaterialTheme.colorScheme.primary`, etc.) to support light and
  dark theme toggling.
* **Loading States**: Always design elegant skeletons or Lottie animations for loading
  configurations.
* **Lottie Animations**: Use `lottie-compose` to declare Lottie animations stored in `res/raw/`.
  Control keyframes and loop bounds properly.
