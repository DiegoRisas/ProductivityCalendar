# App Calendario

<img src="photo_5976653490576625263_w.jpg" alt="App Calendario - Main Tablet Dashboard with Navigation exposed" width="100%">

A high-performance, native Android weekly planner optimized for both mobile and tablet devices, with a strong emphasis on stylus input and a dynamic, responsive user interface.

## Technical Overview & Design

This application is built with a modern Android tech stack, focusing on a clean architecture and a robust, scalable UI implementation. It demonstrates advanced concepts in responsive design, state management, and Jetpack Compose capabilities.

### Key Technologies

*   **Kotlin:** The primary programming language used throughout the application.
*   **Jetpack Compose:** Used exclusively for building the declarative UI.
*   **MVI / MVVM Architecture:** Implements a strict unidirectional data flow and clean separation of concerns. ViewModels are entirely screen-size agnostic, exposing pure data flows to the UI layer.
*   **WindowSizeClass:** Utilized for dynamic UI adaptation, determining state hoisting variables (like `isTablet` and `isFullDashboard`) at the top level of the Compose tree to drive layout decisions.

### Architectural Highlights

*   **Single Codebase for Multi-Device:** The app utilizes a single unified codebase that dynamically scales and adapts its layout based on the device's screen size. It completely avoids device-specific ViewModels, ensuring the presentation logic remains decoupled from the UI rendering logic.
*   **Responsive Layout Engine:** 
    *   **Tablet Mode (>= 600dp):** Leverages a multi-column dashboard layout using proportional weights (`weight(1f)`) rather than static widths, maximizing screen real estate for concurrent tasks, scheduling, and note-taking.
      <img src="photo_5976653490576625266_w.jpg" alt="Tablet Mode - Multi-column Weekly Dashboard" width="100%">
    *   **Mobile Mode (< 600dp):** Intelligently filters navigation and forces a focused, full-screen planner view to optimize legibility and usability on smaller screens. 
      This mockup demonstrates how the content of the planner adapts. For example, look at the planner content with a task popup:
      <img src="photo_5976653490576625265_w.jpg" alt="Core Planner View with a Dynamic Tasks Pop-up" width="100%">
*   **Advanced UI Components:** Implements custom, responsive components such as a `WeeklyDashboard`, `DailyJournalDialog`, and dynamic navigation rails/side tabs. Dialogs and modals are constrained (`widthIn`) to prevent disproportionate scaling on large landscape screens.
      Check out our custom layout configurators:
      ###### Day Layout Configurator
      <img src="photo_5976653490576625269_w.jpg" alt="Advanced UI Component - Day Layout Editor" width="100%">
      ###### Visual Design Configurator
      <img src="photo_5976653490576625267_w.jpg" alt="Advanced UI Component - Visual Design Configurator for layout columns and widgets" width="100%">
*   **State Hoisting:** Environment variables related to screen size are calculated at the top-level containers and passed down as immutable state flags to child composables, ensuring a predictable and easily testable UI state.

## Project Status & Roadmap

**Current State:** The application is currently in active development. The foundational UI architecture, responsive layout engine, and core Jetpack Compose components are fully implemented and functional. This includes complex navigation patterns and dynamic multi-column layouts using mock data.

**Future State:** The immediate next steps involve integrating stylus integrations and polishing the final business logic to handle real-world scheduling data. This includes planned integrations with external services like Google Tasks and Calendar:
<img src="photo_5976653490576625268_w.jpg" alt="App Configuration showing planned third-party integrations" width="100%">

**Launch Plan:** The project is rapidly maturing towards a production-ready state. It is scheduled to be officially published and available on the **Google Play Store** in the very near future.

---

# App Calendario - UI Mockup

This is a **UI Mockup** version of the App Calendario project, designed specifically to showcase the user interface and frontend architecture for portfolio and demonstration purposes.

## Disclaimer

**All Rights Reserved.** 

This repository does **not** use an open-source license. The code is provided here strictly for recruiters, interviewers, and peers to evaluate my technical skills and design capabilities. 

You are **not** permitted to:
- Copy, modify, or distribute this code.
- Use this code, or any part of it, in your own personal or commercial projects.
- Publish this application or any derivative works.

By viewing this repository, you agree to respect the intellectual property of the author.

## About the Mockup
* **UI First:** This version strips away backend integrations (Room Database, Google APIs, syncing logic) to focus entirely on the Jetpack Compose UI.
  Below is a closer look at the core planner view demonstrated in this mockup:
  <img src="photo_5976653490576625264_w.jpg" alt="Closer look at the mockup's Weekly Planner view" width="100%">
* **Mock Data:** ViewModels are populated with static mock data to demonstrate how the UI reacts to different states.
* **Architecture:** The project maintains a clean UI architecture (MVI/MVVM pattern) to show best practices in state management.

---
*Copyright © 2026 Diego Sánchez Vargas. All Rights Reserved.*