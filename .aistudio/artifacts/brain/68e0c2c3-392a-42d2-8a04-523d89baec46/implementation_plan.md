# Application UI & Functionality Enhancements

This update refines Settings, Dashboard statistics, Shop Logo customization, and the Buy Mobile workflow while preserving all existing records, calculations, security features, and glassmorphic styling.

### User Review & Critical Decisions

> [!IMPORTANT]
> The following design and functional choices were confirmed during clarification and will guide the implementation:

- **Confirmed Decision 1 — Dark & Light Mode Scheduling**: Settings will include an automatic theme schedule toggle with custom **Dark Mode Start Time** and **Light Mode Start Time** selectors, automatically switching the active theme when the scheduled time arrives while keeping manual theme switching available.
- **Confirmed Decision 2 — Simplified Step 4 Pricing in Buy Mobile**: Step 4 will remove the redundant `"Purchase price"` subtitle and duplicate labels so that only the **Pricing** header and a single **Purchase Price (PKR) \*** input field are shown.
- **Confirmed Decision 3 — Owner WhatsApp Number Persistence & Receipts**: The **Owner's WhatsApp Number** will be saved persistently in the Shop Profile via Settings and displayed alongside the shop contact details on generated receipts.

---

### 1. Overview & Core Concept

- **What It Does**: Delivers nine targeted enhancements across Settings, the Home Dashboard, the Logo Adjustment modal, and the Buy Mobile form to eliminate redundant labels/buttons and add persistent owner WhatsApp contact info, automatic Dark/Light theme scheduling, and multi-touch logo resizing/repositioning.
- **Target Audience / Persona**: Shop owners and staff managing daily mobile purchases, inventory, customer receipts, and shop branding.
- **Key Value**: Streamlines data entry in the Buy Mobile flow, gives full pinch-to-zoom and drag control over the shop logo, automates day/night theme transitions, and removes accidental navigation triggers on dashboard summary metrics.

---

### 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Settings — Owner WhatsApp Number**: Inside the Shop Profile card, the owner can enter or update their WhatsApp number at any time. Changes save automatically to persistent storage and appear on generated receipts.
  2. **Settings — Dark/Light Mode Scheduling**: Inside the Theme card, alongside the manual Light Mode and Dark Mode buttons, users can enable **Auto Schedule Theme** and pick custom start times for Dark Mode (e.g., `18:00`) and Light Mode (e.g., `06:00`). A background time-check loop transitions the theme automatically at the scheduled times and persists across app restarts.
  3. **Settings — Logo Management**: The redundant **Upload Logo** button on the right side of the Shop Profile header is removed. Tapping the logo box on the left opens a management dialog allowing the user to upload/replace, adjust, or remove the custom logo.
  4. **Settings — Security & Privacy**: The shop/application name is removed from the App Lock subtitle (`"Require PIN (****) to unlock"`), keeping all PIN lock controls and timeouts intact.
  5. **Dashboard — Non-Interactive Bought & Stock Values**: On the Home Dashboard's Total Profit summary card, the **BOUGHT** and **STOCK VALUE** columns remain visible in their exact positions and styling as non-clickable statistics.
  6. **Logo Resizing & Positioning**: Tapping the shop logo opens the enhanced Logo Adjustment dialog supporting two-finger pinch-in/pinch-out zoom and drag-to-reposition gestures, paired with quick-action controls (**Zoom -**, **Zoom +**, **Reset Size**, **Reposition / Center**, **Fit to Container**, **Upload / Replace**, and **Remove Logo**). Scale, offset, and fit mode are saved persistently and applied to the logo container.
  7. **Buy Mobile — Simplified Step 4 Pricing**: Step 4 displays the `PRICING` section header (without the duplicate `"Purchase price"` subtitle) and a single `PURCHASE PRICE (PKR) *` field.
  8. **Buy Mobile — Unified Notes Field**: In Step 3, the separate `ADDITIONAL WARRANTY NOTE` and `PURCHASE REMARKS / INTERNAL NOTES` fields are replaced by one unified **NOTES** field that saves purchase-related notes to the stock item and receipt.
  9. **Buy Mobile — Shop/Brand Warranty Clean-Up**: Removes the `"No custom warranty terms added yet. Tap + Custom Terms to add your own."` placeholder box when no custom terms exist, while keeping the checkbox, `+ Custom Terms` button, and term list functionality intact.
- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Retains the existing glassmorphic design language (`GlassCard`, `GlassTextField`, `MiniButton`, `PrimaryButton`, and `SohailTheme` tokens).
  - *Color Palette & Mood*: Preserves the current Light and Dark palettes (`colors.txt`, `colors.sub`, `colors.ac`, `colors.kb`, `colors.kbd`) and smooth spring/tween transitions.

---

### 3. Key Product Decisions & Trade-Offs

- **Decision 1: Persistent Logo Transform State (Scale, Offset & Fit Mode)**
  - *Chosen Approach*: Store `logoScale`, `logoOffsetX`, `logoOffsetY`, and `logoFitToContainer` in persistent state so any pinch-zoom, drag-reposition, or fit-to-container adjustment made in the Logo dialog is reflected both in the preview and in the top-bar logo container across restarts.
  - *Why*: Ensures adjustments are not lost when closing the dialog or restarting the app, and prevents distortion or unintended cropping.
- **Decision 2: Unified Notes Backward Compatibility**
  - *Chosen Approach*: Bind the single **NOTES** input in Buy Mobile to the unified purchase notes state while still displaying any previously saved `warrantyNote` or `purchaseRemarks` on existing stock records.
  - *Why*: Guarantees zero data loss for historical records while simplifying new mobile purchases.

---

### 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Architecture & Component Diagram**:
```
┌──────────────────────────────────────────────────────────────────────────┐
│                     Persistent JSON State Store                          │
│  • ShopProfile (+ ownerWhatsapp)                                         │
│  • AppSettings (+ themeScheduleEnabled, darkStartMinutes, lightStartMin, │
│                 logoScale, logoOffsetX, logoOffsetY, logoFitMode)        │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │
                                    ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                     Application ViewModel & State                        │
│  • Periodic Schedule Watcher (evaluates local time vs. Dark/Light window)│
│  • Logo Transform & URI Handlers (upload, replace, remove, zoom, pan)    │
│  • Buy Form State (unified notes field & single purchase price input)    │
└─────────┬─────────────────────────┬──────────────────────────┬───────────┘
          │                         │                          │
          ▼                         ▼                          ▼
┌───────────────────┐     ┌───────────────────┐      ┌─────────────────────┐
│   Home Dashboard  │     │  Settings Screen  │      │  Buy Mobile Screen  │
│ • Interactive     │     │ • Owner WhatsApp  │      │ • Clean Step 3      │
│   Logo Dialog     │     │ • Theme Scheduler │      │   Warranty & single │
│   (Pinch & Pan)   │     │ • Left Logo Box   │      │   unified Notes     │
│ • Static Bought & │     │ • Clean Security  │      │ • Clean Step 4      │
│   Stock Metrics   │     │   PIN Subtitle    │      │   Purchase Price    │
└───────────────────┘     └───────────────────┘      └─────────────────────┘
```

- **Data Model & State**:
  - `ShopProfile`: Adds `ownerWhatsapp: String = ""` persisted in JSON.
  - `AppSettings`: Adds `themeScheduleEnabled: Boolean = false`, `darkScheduleHour: Int = 18`, `darkScheduleMinute: Int = 0`, `lightScheduleHour: Int = 6`, `lightScheduleMinute: Int = 0`, `logoScale: Float = 1f`, `logoOffsetX: Float = 0f`, `logoOffsetY: Float = 0f`, and `logoFitToContainer: Boolean = false`.
- **Interactive Component & State Mapping**:
  - **Theme Scheduler**: When `themeScheduleEnabled` is active, the ViewModel checks current local time every 30 seconds and immediately upon schedule configuration or app startup, switching between Dark Mode and Light Mode when entering the scheduled window while still allowing manual overrides.
  - **Logo Gesture Box**: Uses Compose `pointerInput` with `detectTransformGestures` for simultaneous pinch-to-zoom (`0.5x` to `3.0x`) and pan/reposition, clamped so the logo stays aligned within its container, plus dedicated buttons for **Zoom -**, **Zoom +**, **Reset Size**, **Reposition**, **Fit to Container**, **Upload / Replace**, and **Remove Logo**.
