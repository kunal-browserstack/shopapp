# ShopApp — Product Requirements Document

|                    |                         |
| ------------------ | ----------------------- |
| **Author**         | Product Management      |
| **Status**         | Draft for review        |
| **Last updated**   | 2026-06-29              |
| **Reviewers**      | Engineering, Design, QA |
| **Target release** | MVP — to be scheduled   |

> **Note on scope.** ShopApp today is an internal prototype: a working browse-to-checkout funnel with no backend, accounts, or payments. This PRD defines the product we are building _toward_ — the problem it solves, who it serves, and what "done" means for a shippable v1. The current prototype is treated as the starting point, not the goal. Where business context (market, users, targets) is needed and not yet validated, it is stated as an explicit assumption to be confirmed, not invented fact.

---

## 1. Problem & Opportunity

### 1.1 The problem

People who want to buy tech accessories on mobile abandon purchases when the path from "I'm interested" to "I've ordered" is slow, cluttered, or forces friction (mandatory account creation, long forms, unclear cart state). On mobile, every extra screen and every required field costs conversions.

### 1.2 Why now / why us

A focused, fast, native Android shopping experience that removes friction from the core funnel can convert browsing intent into orders better than a heavier, feature-bloated competitor. The opportunity is to win on **speed and clarity of the purchase funnel**, not on catalog breadth or social features.

### 1.3 What success looks like

A shopper can go from opening the app to a confirmed order in under a minute, without being forced to create an account, and never loses their cart along the way.

> **Assumption (to validate):** target market, competitive landscape, and the "tech accessories" category focus are working hypotheses derived from the prototype catalog. Confirm with market research before committing roadmap beyond MVP.

---

## 2. Goals & Non-Goals

### 2.1 Goals

1. **Convert intent to orders.** Make the browse → cart → checkout → confirmation funnel fast and friction-free.
2. **Never lose the shopper.** No dead ends, no lost carts, no forced detours.
3. **Reduce checkout friction.** Minimize required fields and steps to place an order.
4. **Build a trustworthy base.** A reliable, crash-free core that we can extend toward real commerce (payments, accounts) without rework.

### 2.2 Non-Goals (for MVP)

| Not doing                                   | Why                                                                      |
| ------------------------------------------- | ------------------------------------------------------------------------ |
| Social features (sharing, following, feeds) | Not on the critical path to a purchase; dilutes focus.                   |
| Seller / marketplace / multi-vendor         | We control a curated catalog for v1; marketplace is a different product. |
| Cross-platform (iOS, web)                   | Validate the funnel on one platform first; avoid spreading effort.       |
| Discounts, coupons, loyalty                 | Adds checkout complexity before we've proven base conversion.            |
| Returns / refunds / support tooling         | Post-purchase ops are a fast-follow once orders are real.                |

---

## 3. Users & Personas

| Persona                       | Who                                                           | Primary need                                    | Success for them                         |
| ----------------------------- | ------------------------------------------------------------- | ----------------------------------------------- | ---------------------------------------- |
| **The Quick Buyer** (primary) | Knows roughly what they want, shopping on phone, low patience | Find it, confirm price, buy — fast              | Orders in a few taps without signing up  |
| **The Browser** (secondary)   | Exploring, comparing options, not committed                   | Scan the catalog, search, compare, build a cart | Cart holds their picks while they decide |

> **Assumption (to validate):** these personas are derived from the funnel shape, not from user research. Validate with interviews / analytics before treating as fact.

We are **not** designing for power users, resellers, or administrators in v1.

---

## 4. Success Metrics

### 4.1 North Star

**Completed orders per active shopper per week.** Captures both that people find what they want and that they get through checkout.

### 4.2 Supporting metrics

| Metric                                     | What it tells us      | Target (MVP — provisional)              |
| ------------------------------------------ | --------------------- | --------------------------------------- |
| Funnel conversion (home → confirmed order) | Overall funnel health | Establish baseline, then improve QoQ    |
| Cart → checkout completion rate            | Checkout friction     | ≥ 70% of started checkouts complete     |
| Time to first order (open → confirmation)  | Funnel speed          | Median < 60s for a single-item purchase |
| Cart abandonment after app restart         | Whether we lose carts | → 0% once persistence ships             |
| Crash-free sessions                        | Reliability           | ≥ 99.5%                                 |
| Search → product-detail tap rate           | Search usefulness     | Establish baseline                      |

> Targets marked provisional need a measurement baseline first. Instrumentation/analytics is itself a requirement (see §6, P1).

---

## 5. User Journey

```
Open app ──▶ Browse catalog (Home)
                │
                ├──▶ Search ──▶ Product detail
                │                   │
                └──▶ Product detail ─┤  set quantity, add to cart
                                     ▼
                              Cart (review, adjust, remove)
                                     │  checkout
                                     ▼
                              Checkout (name + shipping)
                                     │  place order
                                     ▼
                              Confirmation (order #) ──▶ Continue shopping
```

Key principles: the shopper can reach the catalog, search, and cart at any time (persistent tabs); every screen has a forward and backward path; nothing forces account creation.

---

## 6. Requirements

Prioritized **P0 (MVP must-have)**, **P1 (MVP should-have / fast-follow)**, **P2 (later)**. Each is a user story with acceptance criteria. Requirements state _what_ and _why_; _how_ is left to Engineering/Design.

### P0 — Core funnel (MVP must-have)

**R1 — Browse the catalog**
_As a shopper, I want to see available products when I open the app, so I can start shopping immediately._

- App opens directly to a browsable catalog; no login or splash gate.
- Each product shows at minimum an image, name, and price.
- Tapping a product opens its detail.

**R2 — View product detail**
_As a shopper, I want product details so I can decide whether to buy._

- Detail shows image, name, price, and description.
- Shopper can choose a quantity (minimum 1) before adding.
- "Add to cart" gives immediate confirmation that the item was added.

**R3 — Search the catalog**
_As a browser, I want to search so I can find a specific item without scrolling._

- Results filter as the shopper types.
- Matching covers product name and category.
- Clear empty state ("type to search") and no-results state.

**R4 — Manage the cart**
_As a shopper, I want to review and adjust my cart so it reflects what I actually want to buy._

- Cart lists each item with name, quantity, and the ability to increase, decrease, or remove it.
- Reducing quantity to zero removes the item.
- A running total is always visible.
- Clear empty-cart state.
- Cart is reachable at any time from primary navigation.

**R5 — Check out**
_As a quick buyer, I want to place an order with minimal information so I'm not slowed down._

- Checkout collects only what's needed to fulfill: name and shipping address (no forced account).
- Inline, field-level validation with clear messages.
- Placing an order produces an order confirmation.

**R6 — Order confirmation**
_As a shopper, I want proof my order went through so I have peace of mind._

- Confirmation displays a unique order reference.
- A clear path back to continue shopping, with the cart emptied.

**R7 — Don't lose my cart** _(persistence)_
_As a shopper, I want my cart to still be there if I leave and come back, so I don't have to start over._

- Cart contents survive app backgrounding and restart.
- (Today's prototype loses the cart on restart — closing this is a launch blocker.)

**R8 — Reliable, no dead ends**
_As any user, I want the app to behave predictably so I trust it with a purchase._

- Every screen has working forward/back navigation; back never traps or crashes.
- Checkout is unavailable (or clearly blocked) when the cart is empty.
- Crash-free sessions ≥ 99.5%.

### P1 — Make it real & measurable (fast-follow)

**R9 — Real product content** — Real product images and accurate descriptions replace placeholders; catalog can be updated without an app release (implies a data source, not hardcoded items).

**R10 — Analytics & instrumentation** — Funnel events (view, add-to-cart, begin-checkout, purchase) are tracked so §4 metrics can be measured. Without this we cannot establish baselines.

**R11 — Order record** — A confirmed order is recorded and viewable by the shopper (order history), so a purchase isn't ephemeral.

**R12 — Category browsing** — Shoppers can filter/browse by category from the catalog, not only via search.

### P2 — Beyond MVP (later)

**R13 — Accounts & sign-in** — Optional account to sync cart/orders across sessions and devices. (Must remain optional — guest checkout stays.)
**R14 — Payments** — Real payment capture at checkout via a payment provider.
**R15 — Favorites / wishlist** — Save products for later.
**R16 — Ratings & reviews** — Social proof on product detail.
**R17 — Localization & accessibility hardening** — Multi-language support; full screen-reader and large-text support.

---

## 7. Out of Scope (v1) & Rationale

- **Payments (real money):** kept in P2 so we validate funnel conversion before taking on PCI/financial complexity. MVP uses a simulated order.
- **Accounts:** forcing sign-up is the friction we're trying to remove; optional accounts come later (P2).
- **Marketplace / multiple sellers:** different product; v1 is a single curated catalog.
- **Promotions/coupons:** add checkout branches and complexity before base conversion is proven.

---

## 8. Assumptions, Dependencies, Risks

### 8.1 Assumptions

- Single curated catalog (we control inventory); no third-party sellers in v1.
- Guest checkout is acceptable to fulfillment/ops (no account required to ship an order).
- Tech-accessories category and target market are provisional until validated.

### 8.2 Dependencies

- A content/data source for real catalog (R9) — needed before R10 baselines mean anything.
- An analytics pipeline (R10).
- A payment provider and fulfillment process before R14 / real launch with money.

### 8.3 Risks

| Risk                                             | Impact                                      | Mitigation                                        |
| ------------------------------------------------ | ------------------------------------------- | ------------------------------------------------- |
| No persistence today → carts lost on restart     | Directly suppresses conversion              | R7 is a P0 launch blocker                         |
| No analytics → can't prove or improve conversion | Flying blind on the North Star              | R10 prioritized in first post-MVP wave            |
| Simulated checkout masks real payment friction   | MVP metrics may not predict real conversion | Treat MVP as funnel validation, not revenue proof |
| Placeholder images undersell products            | Lower add-to-cart rate                      | R9 before any external/beta launch                |
| Forced-account creep                             | Reintroduces the friction we're removing    | Keep guest checkout as a hard requirement         |

---

## 9. Release Plan (proposed)

| Milestone                            | Contents                                                   | Exit criteria                                                                                      |
| ------------------------------------ | ---------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| **M1 — Funnel complete (prototype)** | R1–R6, R8                                                  | Shopper completes browse→confirmation end-to-end; crash-free; _(largely met by current prototype)_ |
| **M2 — MVP launch-ready**            | + R7 (persistence), R10 (analytics)                        | Cart survives restart; funnel events tracked; baselines captured                                   |
| **M3 — Real commerce foundation**    | + R9 (real content), R11 (order history), R12 (categories) | Catalog updatable without release; orders recorded & viewable                                      |
| **M4 — Monetize & retain**           | + R13 (accounts), R14 (payments)                           | Real orders with payment; optional accounts                                                        |

---

## 10. Open Questions

1. Who owns catalog content and how often does it change? (Drives R9 data-source design.)
2. What is the fulfillment process for a placed order — is guest checkout operationally acceptable?
3. Which analytics platform, and what is the canonical funnel event taxonomy?
4. What is the real target market and category focus? (Unblocks §1/§3/§4 assumptions.)
5. Payment provider and supported regions for R14?
6. Do we need order-status/tracking post-confirmation in v1, or is that P2?

---

## Appendix A — Current prototype baseline

For engineering context, the funnel (R1–R6, R8) is already implemented as a native Android Compose prototype with an in-memory catalog and cart, simulated checkout, and unit-tested business logic. It has **no** persistence (R7), real content (R9), analytics (R10), order history (R11), accounts (R13), or payments (R14). A separate technical design document covers the implementation; this PRD intentionally stays at the product level.
