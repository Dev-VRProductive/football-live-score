---
name: footkick-product-researcher
description: Conducts research on football app trends, features, and design patterns, and analyzes how FootKick can adopt them.
---

# FootKick Product Research & Ideation Guidelines

This skill guides the research workflow, market trend analysis, and UI/UX design comparison to help
identify improvements for the FootKick application. Use this guide whenever analyzing feature
requests or suggesting design upgrades.

---

## 1. Product Research Workflow

To investigate what is happening in the sports app ecosystem, follow this workflow:

1. **Information Retrieval (Web Search)**:
    - Prioritize querying current industry standards (e.g., "sports app design trends 2026", "FotMob
      features", "SofaScore UI UX updates").
    - Search for specific technical/product features: Lockscreen widgets, live activities, real-time
      analytics graphs, AI summaries, fantasy/gaming integrations.
2. **Competitor Benchmarking**:
    - Compare FootKick against key competitors: **FotMob**, **Sofascore**, **OneFootball**, and
      **Flashscore**.
    - Review how they display player heatmaps, match statistics, odds indicators, and prediction
      interfaces.
3. **Synthesis**:
    - Classify findings into: **Core Feature Upgrades**, **Aesthetics & UI/UX Design**, and
      **Engagement/Gamification**.

---

## 2. Analysis Framework for FootKick

When suggesting improvements, compare the proposed trend against FootKick's existing modules:

| Feature / Design Domain | Existing FootKick State                           | Industry Trend / Opportunity                                                                         | Actionable Suggestion                                                                                                       |
|:------------------------|:--------------------------------------------------|:-----------------------------------------------------------------------------------------------------|:----------------------------------------------------------------------------------------------------------------------------|
| **Real-time widgets**   | Basic widget updates inside `MatchUpdateWorker`.  | Dynamic Live Activities, persistent lockscreen scoreboard ticker.                                    | Implement Glances/AppWidgets that leverage real-time FCM streams for instant widget updates without polling.                |
| **Visual Statistics**   | Text/list stats inside `FixtureStats`.            | Heatmaps, player radar graphs, passing networks, xG (Expected Goals) progression charts.             | Introduce a Canvas-based passing network visualizer or radar performance chart inside `:feature:player`.                    |
| **Gamification**        | Basic user poll vote recording in `MatchUseCase`. | Prediction leagues, fantasy integration, virtual fan badges, real-time live match chat/reactions.    | Expand the poll system into a localized prediction leaderboard where users earn points for correct score predictions.       |
| **Visual Aesthetics**   | Standard Material 3 design system colors.         | Sleek dark modes with glassmorphic cards, team-colored accent headers, smooth goal micro-animations. | Update `:core:designsystem` to support team-based dynamic theme accents that color the toolbar based on active match teams. |

---

## 3. Interaction & Ideation Flow

When answering research and analysis questions, structure your answers as follows:

1. **Market Trends**: Highlight what is currently popular in modern live score apps.
2. **FootKick Gap Analysis**: Explain how the current code structure (e.g., `:core:data`,
   `:feature:matches`) maps to this feature, and identify what is missing.
3. **Proposed UI/UX Mockup Concepts**: Provide Composable layout structural ideas (such as nested
   row/column designs) to demonstrate how the new feature would integrate.
4. **Actionable Implementation Plan**: List step-by-step changes required in feature/core modules to
   deploy the improvement.
