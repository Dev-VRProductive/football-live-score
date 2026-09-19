---
name: footkick-backend-workers
description: Guides the architecture, endpoint caching behaviors, and cron schedules of FootKick's Cloudflare Worker backend.
---

# FootKick Cloudflare Worker Backend Architecture

This skill documents the structure, caching strategies, and cron execution rules for the FootKick
Cloudflare Workers backend (located in `/Users/dipesh.saini/format11`).

---

## 1. Fixture Router Worker (`format11-worker-fixtures`)

Handles caching logic for the `fixtures` telemetry API to minimize external API costs and reduce
response latency.

### 1.1 Dual-Layer Caching (L1 Edge + L2 KV)

* **L1 Cache (Edge Pop Memory)**: Uses Cloudflare's native `caches.default` to cache request matches
  directly at the edge pop.
* **L2 Cache (Global KV)**: Uses the `NOTIFICATIONS` KV namespace (`env.NOTIFICATIONS.get(kvKey)`)
  for global persistence across edge POPs with a `86400` TTL expiration.

### 1.2 Cache Invalidation / TTL Rules (`getCacheDuration`)

* **Live Match / In-Progress Queries**: TTL = `60` seconds.
* **Historical Queries**: TTL = `86400` seconds (1 day).
* **Relative Active Dates (Today, Yesterday, Tomorrow)**: TTL = `60` seconds.

---

## 2. Live Match Cron Worker (`format11-cron-live-matches`)

Handles live event delta tracking and Firebase Cloud Messaging (FCM) notifications.

### 2.1 Wrangler Cron Trigger Schedule

* Scheduled via Wrangler to execute **every 1 minute**:
  ```ts
  async scheduled(controller: ScheduledController, env: Env, ctx: ExecutionContext): Promise<void> {
    if (now.getUTCMinutes() % 1 === 0) {
      ctx.waitUntil(notifyLiveMatches(env, ctx));
    }
  }
  ```

### 2.2 Event Notification Dispatch

* Checks `fixtures?live=all` for active matches.
* Derives active match status shifts (e.g. goals, red cards, VAR decisions) and batches pushes to
  FCM using generated JWT credentials (`SignJWT`, `importPKCS8`).
