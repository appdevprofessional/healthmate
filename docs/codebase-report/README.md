# 🩺 HealthMate — Codebase Structure Report

> **Documentation only** — no existing source code was modified or affected.

## Purpose

This report provides a **comprehensive, developer-friendly overview** of the HealthMate Android application codebase. It serves as a lightweight design document and interactive reference for:

- **Onboarding** — New team members can quickly understand the project structure, architecture, and class responsibilities.
- **Debugging** — Developers can trace flows (e.g., Login → ViewModel → Repository → Firestore) by exploring the package hierarchy.
- **Architecture Understanding** — The report highlights the MVVM + Clean Architecture pattern used across all feature modules.
- **Code Navigation** — The interactive HTML file lets you browse packages, classes, and methods without opening an IDE.

---

## Files Included

| File | Description |
|---|---|
| `index.html` | Interactive codebase overview with collapsible package/class/method tree |
| `styles.css` | CSS styling for the HTML report |
| `script.js` | Minimal JavaScript for expand/collapse, search/filter interactivity |
| `README.md` | This file — usage guide and documentation |

---

## How to Open & Use

### Opening the Report

Simply open `index.html` in any modern web browser:

```bash
# macOS
open docs/codebase-report/index.html

# Linux
xdg-open docs/codebase-report/index.html

# Windows
start docs/codebase-report/index.html
```

No build tools, servers, or dependencies are required — it's plain HTML/CSS/JS.

### Using the Interactive Features

| Feature | How to Use |
|---|---|
| **Expand a package** | Click the package header row to reveal its classes |
| **Expand a class** | Click the class row to reveal its methods, file path, and description |
| **Expand / Collapse All** | Use the **▶ Expand All** / **◀ Collapse All** buttons above the tree |
| **Search** | Type in the search bar to instantly filter packages, classes, or methods by name |
| **Stats bar** | Glance at the top-level counts (packages, classes, activities, fragments, etc.) |
| **Architecture section** | Read the high-level overview and flow diagrams before diving into the tree |

---

## Report Structure

### Architecture Overview

The report begins with a high-level description of the MVVM + Clean Architecture pattern used in the project:

```
Feature Package
├── model/         → Data classes, sealed UI states, enums
├── repository/    → Data sources (Firestore, local, stub)
├── usecase/       → Business logic (validation, orchestration)
├── viewmodel/     → State management (LiveData exposure)
├── userinterface/ → Fragments (pure View layer)
├── service/       → Platform abstractions (GPS, SMS, Geocoder)
├── adapter/       → RecyclerView adapters
└── utils/         → Stateless utility objects
```

Cross-cutting packages:
- **`app`** — Application class, FCM service, notification handling, lifecycle observer
- **`base`** — Base Activity and Fragment with shared functionality
- **`common`** — SessionManager, DataStore, AppConstants
- **`core.model`** — Shared domain models (AlertRequest, User, Cases, etc.)

### Package Explorer

Each package is listed as a collapsible card containing:

1. **Package name** and relative path
2. **Classes** within the package, each showing:
   - Class name
   - Type badge (Activity, Fragment, ViewModel, Repository, UseCase, Service, Utility, Model, Factory, etc.)
   - Short responsibility description
3. **Methods** for each class (all public methods and important private ones):
   - File path
   - Bulleted list of method signatures

### Key Flows Documented

| Flow | Path |
|---|---|
| **Login** | `LoginActivity → LoginViewModel → LoginUseCase → LoginRepository → Firestore` |
| **SOS Alert** | `SOSAlertFragment → SOSAlertViewModel → SOSAlertUseCase → SOSAlertRepository → GPS / Geocoder / SMS` |
| **FCM Notification** | `FCM Push → MyFirebaseMessagingService → AppLifecycleObserver → Foreground Dialog / NotificationHelper` |
| **Emergency Requests** | `RequestListFragment → RequestListViewModel → RequestListRepository → Firestore → RequestDetailFragment` |
| **Hospital Booking** | `HospitalsListFragment → onHospitalSelect → BookHospitalAppointmentFragment → BookHospitalAppointmentViewModel` |

---

## Codebase Statistics

| Metric | Count |
|---|---|
| Total Packages | 20 |
| Total Classes / Files | 73 |
| Activities | 4 (LoginActivity, LandingActivity, HospitalLandingActivity, NotificationTrampolineActivity) |
| Fragments | 13 |
| ViewModels | 11 |
| Repositories | 11 |
| Use Cases | 10 |
| Adapters | 4 |
| Services | 5 (FCM, FusedLocation, Geocoder, SmsSender + interfaces) |
| Data / Model Classes | 9 |
| Utility / Helper Classes | 6 |

---

## Assumptions

1. **Scope**: This report covers only the `app` module under `app/src/main/java/com/nitesh/healthmate/`. Test sources (`androidTest/`, `test/`) and resource files (`res/`) are not included.

2. **Package naming**: Some classes use legacy package names (e.g., `com.faishion.vaama.common` for `AppConstants`, `DataStore`). These are documented as-is under the `common` package since they physically reside in the `common/` directory.

3. **Method listing**: All public methods and relevant private methods are listed. Auto-generated boilerplate (e.g., `hashCode`, `equals`, `copy` for data classes) is excluded for brevity.

4. **Stub modules**: Several modules (ambulencelist, doctorslist, userprofiledetail) contain placeholder/stub implementations. They are fully documented but marked accordingly.

5. **No code changes**: This documentation was generated through static analysis only. **No source files were modified, and no new dependencies were added.** The project builds and runs exactly as before.

---

## Maintenance

When adding new classes or packages to the codebase, update the corresponding section in `index.html` to keep this documentation in sync. Follow the existing HTML structure:

```html
<div class="cls-item">
  <div class="cls-header">
    <span class="caret">▶</span>
    <span class="cls-name">YourNewClass</span>
    <span class="badge badge-viewmodel">ViewModel</span>
    <span class="cls-desc">Short description of the class</span>
  </div>
  <div class="cls-body">
    <div class="file-path">package/path/YourNewClass.kt</div>
    <ul class="method-list">
      <li>methodName(params): ReturnType</li>
    </ul>
  </div>
</div>
```

Available badge classes: `badge-activity`, `badge-fragment`, `badge-viewmodel`, `badge-repository`, `badge-usecase`, `badge-service`, `badge-model`, `badge-utility`, `badge-factory`, `badge-adapter`, `badge-receiver`, `badge-application`, `badge-observer`, `badge-interface`, `badge-enum`, `badge-data-class`, `badge-sealed`, `badge-composable`.

---

*Generated on April 12, 2026*

