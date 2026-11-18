# Bora Comer

**Bora Comer** is a Jetpack Compose Android demo of a multi-sided food marketplace. One install lets you switch between **customer**, **restaurant**, **courier**, and **operations** experiences, with an offline mock backend that simulates latency and failures—no cloud account required.

Application ID: `com.boracomer`

---

## What the app does

Bora Comer walks through a full delivery loop in São Paulo–style demo data:

| Role | What you can do today |
|------|------------------------|
| **Customer** | Pick a delivery address and coverage area, discover restaurants, browse menus with modifiers, build a single-restaurant cart, check out with fees and payment method, place an order, and track status live. |
| **Restaurant** | See incoming orders, accept them, start preparation, and mark them ready for pickup. |
| **Courier** | Go online/offline, accept ready-for-pickup offers, and mark deliveries as completed. |
| **Operations** | *(Next slices)* Oversee coverage, cancellations, and support-style actions across the demo marketplace. |

Money is stored in **minor units (BRL cents)** end-to-end so catalog, cart, checkout, and orders stay integer-safe.

The demo persists the last selected profile (and customer address data) with **DataStore** on device. Catalog, cart, and orders live in memory for a fast, self-contained session.

---

## Customer journey

1. **Profile** – Choose *Cliente* on the demo profile screen.
2. **Address** – Select a seeded address (Centro / Jardins) or enter one manually; coverage is validated offline.
3. **Discovery** – Search and filter restaurants by cuisine, price tier, and ETA.
4. **Menu** – Open a restaurant, configure required modifiers, add items (one restaurant per cart).
5. **Cart** – Edit quantities and notes, then continue to checkout.
6. **Checkout** – Review subtotal, delivery fee (waived above a demo threshold), service fee, ETA, and payment (PIX, card, or cash).
7. **Place order** – Confirm; the cart clears and a confirmation screen appears.
8. **Tracking** – Follow the order timeline as restaurant and courier advance statuses.

Coverage seed areas today: **Centro** and **Jardins**. Addresses outside those postal/neighborhood rules show as out of coverage.

---

## Restaurant & courier loop

After a customer places an order (`PLACED`):

```text
PLACED → ACCEPTED → PREPARING → READY_FOR_PICKUP → OUT_FOR_DELIVERY → DELIVERED
                                                      ↘ CANCELLED (from earlier steps)
```

- Restaurant hub lists **new** vs **in progress** and advances kitchen statuses.
- Courier hub, when **online**, lists ready offers and an active delivery.
- Customer tracking updates from the shared in-memory order store.

---

## Architecture

```text
app/
  feature/          # UI + ViewModels by role (customer, restaurant, courier, …)
  core/
    catalog/        # Mock catalog API, discovery filters, menus
    address/        # Saved addresses + coverage seed
    cart/           # In-memory cart, modifiers, single-restaurant rule
    checkout/       # Quote calculator (fees + ETA)
    payment/        # Demo payment methods
    order/          # Place / observe / update order status
    courier/        # Online availability
    demo/           # Profile session, clock, network simulator
    navigation/     # Typed Compose Navigation routes
    money/          # Money + BRL formatting
    di/             # Hilt modules
```

### Design choices

- **UDF ViewModels** – UI state via `StateFlow`; side effects (e.g. order placed) via `SharedFlow` where needed.
- **Domain / data split** – Repositories hide mock implementations (`MockCatalogApi`, `InMemoryCartRepository`, `InMemoryOrderRepository`, …).
- **DemoNetworkSimulator** – Controllable latency and forced failures for offline “backend” realism.
- **Hilt + KSP** – Constructor injection for ViewModels and singletons.
- **Typed navigation** – `@Serializable` routes with Compose Navigation.

---

## Tech stack

| Area | Choice |
|------|--------|
| Language | Kotlin 2.2.x |
| UI | Jetpack Compose + Material 3 |
| Build | Android Gradle Plugin 9.5.x, Gradle 9.x |
| DI | Hilt |
| Navigation | Navigation Compose (typed routes) |
| Persistence | DataStore Preferences (session / addresses) |
| Async | Kotlin Coroutines + Flow |
| Tests | JUnit 4, Truth, `kotlinx-coroutines-test` |

`minSdk` 34 · `targetSdk` / `compileSdk` 37 · `applicationId` `com.boracomer`

---

## Getting started

### Requirements

- JDK 11+
- Android Studio (recent stable) or command-line SDK
- Emulator or device running API 34+

### Run

```bash
./gradlew :app:installDebug
```

Or open the project in Android Studio and run the `app` configuration.

### Unit tests

```bash
./gradlew testDebugUnitTest
```

Useful focused examples:

```bash
./gradlew testDebugUnitTest --tests 'com.boracomer.core.checkout.data.CheckoutQuoteCalculatorTest'
./gradlew testDebugUnitTest --tests 'com.boracomer.core.order.*'
```

---

## Demo tips

1. Start as **Customer**, pick **Casa — Centro**, order from an open restaurant, and complete checkout with PIX.
2. Switch profile to **Restaurant**, accept → prepare → ready.
3. Switch to **Courier**, go **Online**, accept the offer, then mark delivered.
4. Switch back to **Customer** and open **Acompanhar pedido** to see the timeline.

If the cart already has items from another restaurant, the app asks before replacing them.

---

## Project conventions

- Prefer **small vertical slices**: feature PR + stacked unit-test PR.
- Keep commits and PR descriptions free of AI tooling mentions.
- Portuguese (Brazil) copy in `strings.xml` for the product UI; this README is in English for contributors.
- Monetary amounts use `Money(amountMinor, currencyCode = "BRL")`—never floating-point reais in domain logic.

---

## Roadmap (demo)

Planned or partial next slices:

- Operations hub: marketplace-wide order overview, cancel / refund flows
- Restaurant: pause store, reject order with reason
- Courier: delivery PIN / proof of delivery
- Customer: order history and reorder
- Stronger demo controls (latency / failure toggles in UI)

---

## License

Private project unless otherwise stated by the repository owner.
