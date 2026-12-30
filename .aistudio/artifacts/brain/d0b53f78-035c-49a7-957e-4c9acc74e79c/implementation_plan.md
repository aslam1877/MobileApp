# WokDrop — Chinese Kitchen Delivery App

A clean, beginner-friendly Kotlin and Jetpack Compose food delivery app for a modern Chinese restaurant, engineered with readable MVVM architecture and offline Room persistence so you can easily study, explain, and walk through every screen and data flow as your own project.

## User Review & Critical Decisions

> [!IMPORTANT]
> **Accent Color Choice**: Between the two accent colors you shared, this plan uses **Safety Orange (`#FF6B00`)** as the primary interactive accent (evoking wok flames, chili oil, and appetizing warmth against the Carbon dark UI) and reserves **Acid Lime (`#C8F135`)** strictly for positive status badges like *"Delivered"* and *"Vegetarian"* tags. Let me know if you prefer Acid Lime as the primary button color instead.

- **Confirmed — Cuisine & Brand**: Modern Chinese restaurant named **WokDrop** (short, punchy, street-kitchen delivery identity).
- **Confirmed — Local Persistence**: Offline **Room Database** (SQLite + KSP + Kotlin `Flow`) for storing the menu, live shopping cart, and past order history — zero sign-in walls or cloud setup, ideal for learning and presenting.
- **Confirmed — Dark Palette**: Carbon background (`#141517`), elevated Slate cards (`#1F2124`), Chalk text (`#EDEDEC`), and Safety Orange (`#FF6B00`) primary accent.
- **Confirmed — Extra Features**: Live menu search, horizontal category filters, and a dedicated Past Order History screen (with one-tap reorder).
- **Learning-Friendly Code Style**: Every class will include concise, plain-English comments explaining *why* it exists (e.g., how `@Entity`, `@Dao`, `Flow`, `StateFlow`, and `collectAsStateWithLifecycle` connect), keeping the code clean enough to present with confidence.

---

## 1. Overview & Core Concept

- **What It Does**: **WokDrop** lets diners browse a curated Chinese restaurant menu (Starters, Noodles & Rice, Wok Specials, Dumplings, and Drinks), search or filter dishes, inspect dish details with spice/dietary tags and add-to-cart controls, adjust quantities in a persistent Cart, place an order with delivery details, and review or reorder from their saved Order History.
- **Target Audience / Persona**: Both diners ordering fresh Chinese food and *you* as a Kotlin/Jetpack Compose learner who needs a polished, real-world app structure that is simple to read, modify, and explain in a review or viva.
- **Key Value**: Demonstrates every essential Android app building block — Material 3 custom theming, bundled Google Fonts, Jetpack Compose layouts, reactive state (`ViewModel` + `StateFlow`), multi-screen navigation, and persistent offline storage (`Room` + Repository pattern) — without overwhelming boilerplate.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **Menu Home Screen (Browse, Search & Filter)**
   - Branded WokDrop header showing delivery estimate (`25–35 min`) and a quick cart count badge.
   - Editorial hero banner showcasing signature wok dishes over a subtle carbon gradient.
   - Search bar (`Search kung pao, dumplings, noodles...`) filtering dishes in real time.
   - Horizontal scrollable category chips (`All`, `Wok Specials`, `Dumplings`, `Noodles & Rice`, `Sides`, `Drinks`).
   - Rich dish cards with appetizing food photography, spice-level indicator, veg/non-veg tag, price, and an instant **`+`** / quantity stepper right on the card so users can build their cart effortlessly.
   - When the cart has items, a sleek floating *"View Cart"* bar appears just above the bottom navigation bar showing item count and live subtotal.

2. **Dish Detail Sheet (Modal Bottom Sheet)**
   - Tapping any dish opens a clean bottom sheet showing a larger image, full description, preparation time, spice level, optional kitchen note (e.g., *"Extra chili crisp, no peanuts"*), quantity stepper, and a bold orange *"Add to Cart — $XX.XX"* button.

3. **Cart & Checkout Screen**
   - Displays all cart items saved in Room with thumbnails, optional notes, quantity `−` / `+` steppers, and a remove button.
   - Includes a clean delivery address & customer name input block (with basic inline validation so empty orders cannot be placed).
   - Bill breakdown card: Subtotal, Delivery Fee (`$2.99`, free over `$30`), Estimated Tax, and bold Total.
   - Primary *"Place Order"* button writes the completed order and line items to Room, clears the cart, shows a celebratory confirmation card, and lets the user jump straight to Order History.
   - Thoughtful empty state with an illustration prompt and *"Browse Menu"* action button.

4. **Order History Screen**
   - Reverse-chronological list of every placed order stored in Room, showing Order ID (e.g., `#WD-1042`), date & time, item summary, total paid, delivery address, and an Acid Lime *"Completed"* / *"Preparing"* status pill.
   - Expandable card view (or tap to reveal) showing individual line items and a one-tap **"Reorder"** button that adds those dishes straight back into the live cart.

### Visual Identity & Theme

- **Aesthetic Direction**: Modern Night-Market Street Kitchen — sleek, high-contrast dark UI with crisp geometry, generous breathing room, and vibrant food photography popping off matte carbon surfaces.
- **Color Palette (Material 3 Tokens)**:
  - `background` / `surface`: `#141517` (Carbon)
  - `surfaceContainer`: `#1F2124` (Card Charcoal)
  - `surfaceContainerHigh`: `#282B30` (Elevated Chips & Bottom Sheet)
  - `outlineVariant`: `#2F3238` (Subtle Hairline Dividers)
  - `onBackground` / `onSurface`: `#EDEDEC` (Chalk)
  - `onSurfaceVariant`: `#9FA3A9` (Muted Ash for descriptions & metadata)
  - `primary`: `#FF6B00` (Safety Orange — primary CTAs, active nav accent, cart badge)
  - `onPrimary`: `#141517` (High-contrast Carbon ink on bright orange)
  - `secondary` / `tertiary`: `#C8F135` (Acid Lime — *Veg* & *Order Saved/Completed* status accents)
- **Typography & Hierarchy**:
  - **Display / Headings**: `Space Grotesk` (bundled locally via `font-util`) — crisp, modern geometric character that gives headings and prices unmistakable polish.
  - **Body / UI Labels**: `Plus Jakarta Sans` (bundled locally via `font-util`) — ultra-legible, clean proportions for descriptions, inputs, and buttons.
  - All sizes defined in `sp` for system accessibility scaling, with tabular clarity for prices.
- **Visual Assets**:
  - Custom adaptive app launcher icon (bold minimalist wok flame / dumpling emblem on `#141517`).
  - 4 cohesive, studio-lit dark-moody Chinese food photos generated as pre-bundled drawables:
    1. Hero banner: sizzling wok flame noodles & stir-fry overhead
    2. Wok Specials: glossy Kung Pao Chicken / Chili Beef bowl
    3. Dumplings: steamed & pan-fried pork/veg dumplings with chili oil
    4. Noodles & Sides: hand-pulled Chow Mein / Dan Dan noodles & fried rice
  - Loaded smoothly with Coil `AsyncImage` and `LocalInspectionMode` preview placeholders.
- **Navigation & Accessibility**:
  - Standard Material 3 bottom `NavigationBar` with 3 clear tabs (**Menu**, **Cart** with live item count badge, **Orders**) respecting edge-to-edge system bar insets.
  - Minimum `48.dp × 48.dp` touch targets on all steppers, icons, and filter chips, plus semantic `contentDescription` labels and `testTag` identifiers on key controls.
  - Adaptive width constraint (`widthIn(max = 600.dp)`) and clean spacing on wider screens/tablets.

### Interactive Feedback & Motion

- Smooth spring animations on quantity stepper count changes and floating cart bar slide-in/out (`AnimatedVisibility`).
- Instant Material ripple feedback on every tappable dish card and chip.
- Clear empty states for both "No matching dishes" (with a one-tap *Clear Filters* button), empty Cart, and empty Order History.
- Non-blocking Snackbar confirmation when adding an item, clearing the cart, reordering, or placing an order.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Offline Room Database over In-Memory or Cloud**
  - *Chosen Approach*: Single local Room SQLite database with three clean tables (`MenuItem`, `CartItem`, `OrderRecord`).
  - *Why*: Survives app restarts cleanly, teaches the official Android Jetpack persistence stack (Entity, DAO, Database, Repository, `Flow`), and needs zero Firebase setup or login screens.
  - *Alternatives Considered*: In-memory lists lose orders when closed; Firebase adds auth and network complexity beyond what's ideal for a first Compose learning project.

- **Decision 2 — Manual Dependency Container over Hilt**
  - *Chosen Approach*: Simple `AppContainer` wired in `MainActivity` passing the Repository to a single `ViewModelProvider.Factory`.
  - *Why*: Beginner-friendly and completely transparent — you can literally trace how the database instance flows into the ViewModel in 10 lines of Kotlin without annotation-magic confusion.
  - *Alternatives Considered*: Hilt reduces boilerplate in huge apps, but hides object creation from learners.

- **Decision 3 — Unified Single-Activity Compose Navigation**
  - *Chosen Approach*: Bottom-tab switching using **Navigation Compose** with 3 clear destinations (`menu`, `cart`, `orders`) plus a modal bottom sheet for dish customization.
  - *Why*: Clean back-stack handling, idiomatic Material 3 pattern, and easy to follow in a diagram or code walkthrough.

- **Decision 4 — Pre-Populated Chinese Menu Seed on First Launch**
  - *Chosen Approach*: Automatically seed 14 authentic Chinese dishes across 5 categories into Room on first launch when the menu table is empty.
  - *Why*: The app opens immediately full of rich content with realistic prices, descriptions, spice ratings, and food photos while still reading 100% through Room `Flow` queries.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```text
┌────────────────────────────────────────────────────────────────────┐
│                    Jetpack Compose UI Layer                        │
│  ┌──────────────┐   ┌──────────────┐   ┌────────────────────────┐  │
│  │ Menu Screen  │   │ Cart Screen  │   │ Order History Screen   │  │
│  │ + Search     │   │ + Checkout   │   │ + Reorder Action       │  │
│  │ + Categories │   │ + Summary    │   │ + Status Badges        │  │
│  │ + Dish Sheet │   │              │   │                        │  │
│  └──────┬───────┘   └──────┬───────┘   └───────────┬────────────┘  │
└─────────┼──────────────────┼───────────────────────┼───────────────┘
          │                  │  collectAsStateWithLifecycle()
          ▼                  ▼                       ▼
┌────────────────────────────────────────────────────────────────────┐
│                        ViewModel Layer                             │
│                        WokDropViewModel                            │
│  • Holds search query & selected category                          │
│  • Exposes combined MenuUiState, CartUiState, OrdersUiState        │
│  • Handles addToCart, updateQty, clearCart, placeOrder, reorder    │
└───────────────────────────────┬────────────────────────────────────┘
                                │ suspend calls & Flow streams
                                ▼
┌────────────────────────────────────────────────────────────────────┐
│                        Repository Layer                            │
│                        RestaurantRepository                        │
│  • Single source of truth mediating DAOs & order-total math        │
│  • Seeds the 14-item Chinese menu once on first launch             │
└───────────────────────────────┬────────────────────────────────────┘
                                │
                                ▼
┌────────────────────────────────────────────────────────────────────┐
│                   Room Database Layer (SQLite)                     │
│  ┌──────────────┐   ┌──────────────┐   ┌────────────────────────┐  │
│  │ MenuItemDao  │   │ CartItemDao  │   │ OrderDao               │  │
│  │ (menu_items) │   │ (cart_items) │   │ (orders)               │  │
│  └──────────────┘   └──────────────┘   └────────────────────────┘  │
└────────────────────────────────────────────────────────────────────┘
```

### Data Model & State

- **`MenuItemEntity` (`menu_items`)**: `id`, `name`, `category`, `price`, `description`, `imageResName` (mapped cleanly to drawable IDs), `spiceLevel` (0–3), `isVegetarian`, `prepMinutes`, `isPopular`.
- **`CartItemEntity` (`cart_items`)**: `menuItemId` (primary key), `name`, `unitPrice`, `imageResName`, `quantity`, `note` — flat snapshot design makes querying and displaying the cart super easy for beginners to understand.
- **`OrderEntity` (`orders`)**: `id` (auto-increment), `orderCode` (e.g., `WD-1001`), `timestamp`, `customerName`, `deliveryAddress`, `itemsSummaryJson` (clean serialized list of ordered items via simple delimiter or lightweight JSON/string helper), `itemCount`, `subtotal`, `deliveryFee`, `tax`, `total`, `status` (e.g., `Preparing` → `Delivered`).
  - *Note on simplicity*: Keeping `itemsSummary` easy to read and parse lets reorder work cleanly without complex relational join tables or extra type converters.

### Interactive Component & State Mapping

- **Search Input & Category Chips**: Updating query or selected category mutates `MutableStateFlow` inside `WokDropViewModel`, which uses `combine(...)` with the live `menuItems` Flow from Room to immediately emit filtered dishes.
- **Dish Card `+` / `−` Steppers & Detail Sheet**: Trigger `addToCart` / `updateCartQuantity` (`suspend` Room writes inside `viewModelScope`), which automatically updates the bottom `NavigationBar` cart badge, card steppers, floating cart bar, and Cart screen via Room's reactive `Flow`.
- **Checkout Form & *Place Order***: Validates non-empty customer name and delivery address inline (showing clear helper errors if blank), calculates subtotal, delivery fee (`$2.99` or `$0.00` over `$30`), and tax (`8%`), inserts the new `OrderEntity`, clears `cart_items`, emits a confirmation Snackbar/event, and navigates cleanly to the Orders tab.
- **Order History *Reorder***: Reads the saved line items for that past order and upserts each item back into `cart_items`, surfacing a Snackbar with a quick action to open the Cart.
- **Empty & Error Recovery**: Empty search shows a *"Reset Filters"* button; empty cart and empty orders screens show friendly icons, tips, and a *"Browse Menu"* button; database write failures are caught cleanly and surfaced via Snackbar without crashing.
