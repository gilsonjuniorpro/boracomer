# Bora Comer

**Bora Comer** is a Jetpack Compose Android demo of a multi-sided food marketplace. One install lets you switch between **customer**, **restaurant**, **courier**, and **operations** experiences, with an offline mock backend that simulates latency and failures—no cloud account required.

Application ID: `com.boracomer`

> **Phase 1 (today):** fully offline demo for live presentation.  
> **Phase 2 (later):** swap mock repositories for a real API without rewriting the UI loop.

---

## What the app does

Bora Comer walks through a full delivery loop with São Paulo–style demo data:

| Role | What you can do today |
|------|------------------------|
| **Customer** | Pick address/coverage, discover restaurants (search, filters, favorites), browse menus with modifiers/allergens, build a single-restaurant cart, check out (delivery or pickup, schedule, tip, promo), place an order, track status, rate after delivery, open support tickets, reorder from history. |
| **Restaurant** | Pause/open the store, mark items sold out, accept/reject incoming orders (with reason), advance prep, bump ETA, confirm handoff to courier. |
| **Courier** | Go online/offline, accept ready offers, open maps navigation, register restaurant pickup, confirm delivery with PIN, see session earnings. |
| **Operations** | View all orders, cancel/refund/redistribute, resolve support tickets, tune demo latency and forced failures, adjust coverage fees. |

Money is stored in **minor units (BRL cents)** end-to-end so catalog, cart, checkout, and orders stay integer-safe.

The demo persists **profile**, **address**, **favorites**, and **cart** with **DataStore** on device. Catalog and **orders** stay in-memory mock seed for a fast, restartable presentation (Phase 2 will swap repositories for a real API).

---

## Screenshots

Captured on a Pixel 10 Pro (`docs/screenshots/`).

### Shared

| Profile selection | Address |
| --- | --- |
| ![Profile selection](docs/screenshots/01-profile-selection.png) | ![Address selection](docs/screenshots/02-address-selection.png) |

### Customer

| Discovery | Menu |
| --- | --- |
| ![Restaurant discovery](docs/screenshots/03-restaurant-discovery.png) | ![Restaurant menu](docs/screenshots/04-restaurant-menu.png) |

| Item configurator | Cart |
| --- | --- |
| ![Menu item configurator](docs/screenshots/05-menu-item-configurator.png) | ![Cart](docs/screenshots/06-cart.png) |

| Checkout | Order confirmation |
| --- | --- |
| ![Checkout](docs/screenshots/07-checkout.png) | ![Order confirmation](docs/screenshots/08-order-confirmation.png) |

| Order tracking | Order history |
| --- | --- |
| ![Order tracking](docs/screenshots/09-order-tracking.png) | ![Order history](docs/screenshots/10-order-history.png) |

### Restaurant, courier & operations

| Restaurant hub | Courier hub |
| --- | --- |
| ![Restaurant hub](docs/screenshots/11-restaurant-hub.png) | ![Courier hub](docs/screenshots/12-courier-hub.png) |

| Operations orders | Operations network controls |
| --- | --- |
| ![Operations hub](docs/screenshots/13-operations-hub.png) | ![Operations controls](docs/screenshots/13-operations-hub-controls.png) |

---

## Customer journey

1. **Profile** – Choose *Cliente* on the demo profile screen.
2. **Address** – Select a seeded address (Centro / Jardins) or enter one manually; coverage is validated offline.
3. **Discovery** – Search and filter restaurants by cuisine, price tier, and ETA; star favorites.
4. **Menu** – Open a restaurant, configure required modifiers, add items (one restaurant per cart).
5. **Cart** – Edit quantities and notes, then continue to checkout.
6. **Checkout** – Choose delivery or pickup, schedule, tip, promo; review fees and payment (PIX, card, or cash).
7. **Place order** – Confirm; the cart clears and a confirmation screen appears.
8. **Tracking** – Follow the timeline; rate when delivered; open a support ticket if needed.
9. **History** – Open *Meus pedidos* to reorder into the cart.

Coverage seed areas today: **Centro** and **Jardins**. Addresses outside those postal/neighborhood rules show as out of coverage.

---

## Restaurant & courier loop

After a customer places an order (`PLACED`):

```text
PLACED → ACCEPTED → PREPARING → READY_FOR_PICKUP → OUT_FOR_DELIVERY → DELIVERED
                                                      ↘ CANCELLED (from earlier steps)
```

- Restaurant hub lists **new**, **in progress**, and **handoff**; can pause store and mark sold-out items.
- Courier hub, when **online**, lists ready offers and an active delivery (collect + PIN).
- Customer tracking and operations share the same in-memory order store.

---

## Live presentation script (≈5 min)

1. **Cliente** → address **Casa — Centro** → open **Boteco do Centro** → add an item with modifiers → checkout with **PIX**.
2. Switch to **Restaurante** → **Aceitar** → **Iniciar preparo** → **Marcar pronto**.
3. Switch to **Entregador** → **Online** → **Aceitar entrega** → optional maps → **Registrar coleta** → PIN demo → confirmar.
4. Switch to **Cliente** → tracking / history; optionally open a support ticket.
5. Switch to **Operações** → show latency chip / force failure, then refund or resolve ticket.

If the cart already has items from another restaurant, the app asks before replacing them.

**Courier demo PIN:** shown in the courier UI hint when confirming delivery (same value as `InMemoryOrderRepository.DEMO_DELIVERY_PIN`).

**Reset between runs:** on the profile screen, tap **Resetar demonstração** to clear cart, favorites, orders, address, and saved profile.

**Deep link (optional):** after placing an order, open tracking with  
`adb shell am start -a android.intent.action.VIEW -d "boracomer://tracking/<orderId>"`.

**Restaurant hub tip:** keep the managed store on **Boteco do Centro** so the customer order appears in the restaurant queue.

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
    courier/        # Online availability + maps URI
    restaurant/     # Pause store + sold-out
    support/        # Demo support tickets
    notification/   # In-app demo notification banner
    demo/           # Profile session, clock, network simulator
    navigation/     # Typed Compose Navigation routes
    money/          # Money + BRL formatting
    di/             # Hilt modules
```

### Design choices

- **UDF ViewModels** – UI state via `StateFlow`; side effects via `SharedFlow` where needed.
- **Domain / data split** – Repositories hide mock implementations (`MockCatalogApi`, `InMemoryCartRepository`, `InMemoryOrderRepository`, …). Phase 2 replaces these bindings with HTTP-backed implementations.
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
| Persistence | DataStore Preferences (session, addresses, favorites, cart) |
| Async | Kotlin Coroutines + Flow |
| Tests | JUnit 4, Truth, Compose UI tests (`androidTest`), `kotlinx-coroutines-test` |
| CI | Assemble debug + androidTest APK, unit tests, JaCoCo gate (core), lint |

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

### Instrumented tests (compile / device)

```bash
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest   # requires emulator or device
```

Useful focused examples:

```bash
./gradlew testDebugUnitTest --tests 'com.boracomer.core.checkout.data.CheckoutQuoteCalculatorTest'
./gradlew testDebugUnitTest --tests 'com.boracomer.core.order.*'
```

---

## Project conventions

- Prefer **small vertical slices**: feature PR + stacked unit-test PR.
- Keep commits and PR descriptions free of AI tooling mentions.
- Portuguese (Brazil) copy in `strings.xml` for the product UI; this README is in English for contributors.
- Monetary amounts use `Money(amountMinor, currencyCode = "BRL")`—never floating-point reais in domain logic.

---

## Pre-talk checklist (today)

- [ ] `./gradlew :app:installDebug` on the demo device/emulator
- [ ] Cold start → profile tips visible → **Resetar demonstração** once
- [ ] Walk the 5-minute script (Cliente Boteco + PIX → Restaurante → Entregador PIN → Operações)
- [ ] Confirm restaurant managed store is **Boteco do Centro**
- [ ] Optional: deep link `boracomer://tracking/<orderId>` after placing an order

## Roadmap

### Phase 1 — presentation polish (ready for demo)

- [x] Persist favorites + cart (DataStore); orders remain in-memory for clean resets
- [x] Managed restaurant picker for the restaurant profile
- [x] Offline avatars on discovery + menu (Coil deferred to Phase 2)
- [x] Deep link into order tracking (`boracomer://tracking/{orderId}`)
- [x] Demo reset on the profile screen
- [x] Empty-state copy + a11y polish for the live walkthrough
- [x] Support clear + managed restaurant restore on demo reset
- [x] `DemoApiConfig` Phase 1 offline stub for the API swap

### Phase 2 — real API

- Flip `DemoApiConfig.useMockBackend` and swap Hilt bindings for HTTP catalog/cart/order repos
- Keep Compose screens and ViewModels; introduce DTOs + auth
- Network images (Coil) and richer push notifications as follow-ups
- Persist orders optionally once the backend is authoritative

---

## License

Private project unless otherwise stated by the repository owner.
