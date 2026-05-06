# Project Plan

Develop the Jenu-Gumpu app for honey hunters. The app should include harvest logging, grading, price monitoring, batch tracking, and a collective stock view. It must support Kannada, follow Material Design 3 with a vibrant honey theme, and use Room DB for local storage.

## Project Brief

# Project Brief: Jenu-Gumpu

Jenu-Gumpu is a "Honey Producer’s Collective" application designed to empower tribal and rural honey hunters. The app facilitates value addition, quality control, and market transparency, helping collectors move beyond raw sales to middlemen toward a sustainable, branded collective model.

## Features
- **Harvest Log & Batch Tracking:** Record honey collection details (date, location, quantity) and generate unique Batch IDs to ensure forest-to-table traceability.
- **Visual Grading Tool:** A Material 3 interface featuring a visual guide and moisture test simulation to categorize honey into quality grades.
- **Collective Stock Dashboard:** Aggregates individual entries into a single group view, providing the collective with data to negotiate better wholesale prices.
- **Market Price Monitor:** Real-time tracking of retail vs. wholesale prices to ensure transparency and fair profit margins for hunters.
- **Sustainability Education:** Guidelines on non-destructive harvesting (preserving colonies) and floral source identification, with full Kannada language support.

## High-Level Technical Stack
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose with Material Design 3
- **Navigation:** Jetpack Navigation (State-driven)
- **Adaptive Strategy:** Compose Material Adaptive library for edge-to-edge, multi-device layouts.
- **Persistence:** Room DB for local harvest history and offline stock tracking.
- **Asynchronous Logic:** Kotlin Coroutines and Flow.
- **Networking:** Retrofit & OkHttp for fetching real-time market price data.
- **Design System:** Material Color Utilities for a vibrant, energetic honey-themed palette.
- **Language Support:** Kannada (localized strings).

## Implementation Steps

### Task_1_Core_Infrastructure_and_Harvesting: Setup Room DB, Networking (Retrofit), Honey Theme (M3), Kannada localization, and implement Harvest Logging with Batch Tracking.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Room DB schema for Harvest and Batches is defined
  - Material 3 Honey Theme with light/dark support is implemented
  - Kannada strings are added to strings.xml
  - Harvest logging UI saves data to Room
  - Batch ID generation logic ensures traceability
  - Project builds successfully
- **StartTime:** 2026-05-05 01:28:59 IST

### Task_2_Grading_and_Stock_Management: Implement the Visual Grading Tool and the Collective Stock Dashboard.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Visual Grading Tool UI includes moisture test simulation
  - Collective Stock Dashboard displays aggregated data from Room DB
  - UI follows Material 3 guidelines and vibrant honey theme

### Task_3_Price_Monitor_and_Education: Implement the Market Price Monitor and the Sustainability Education module.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Market Price Monitor fetches and displays retail vs wholesale prices
  - Sustainability Education screen provides guidelines on non-destructive harvesting
  - Full Kannada support for all text content

### Task_4_Final_Polish_and_Verification: Apply final UI refinements, generate adaptive app icon, and perform a full application verification.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Adaptive app icon matches honey theme
  - Full Edge-to-Edge display implemented
  - Application is stable with no crashes
  - All existing tests pass
  - UI aligns with vibrant, energetic honey aesthetic
  - Final verification of all features in Kannada

