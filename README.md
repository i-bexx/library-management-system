# Library Management System

A Java desktop **Library Management System** developed for the **Software Architecture and Design (Yazılım Mimarisi ve Tasarımı)** term project at **Kırklareli University — Faculty of Engineering, Department of Software Engineering**.

The application implements clean object-oriented architecture, **2 Abstract Classes**, **6 GoF Design Patterns** spanning all three GoF categories (Creational, Structural, Behavioral), **Role-Based Access Control (RBAC)**, a **JavaFX** graphical user interface, and persistent relational data storage on **PostgreSQL** via JDBC.

---

## Table of Contents

1. [Project Purpose & Scope](#project-purpose--scope)
2. [User Roles & Permissions (RBAC)](#user-roles--permissions-rbac)
3. [Architecture & Technology Stack](#architecture--technology-stack)
4. [Abstract Classes & Design Patterns](#abstract-classes--design-patterns)
5. [UML Diagrams](#uml-diagrams)
6. [Database Setup & Running Instructions](#database-setup--running-instructions)
7. [Demo Accounts](#demo-accounts)
8. [Testing](#testing)
9. [Team Members](#team-members)

---

## Project Purpose & Scope

This system enables:
- **Library Members (`MEMBER`)** to search the book catalog (with real-time total, loaned, and available copy counts plus shelf location), track active loans and overdue fines, create or cancel FIFO reservations, view loan/return history, read notifications, and update their contact details.
- **Library Staff (`STAFF`)** to manage members (CRUD, search, and detailed loan/overdue/fine history), manage the book catalog separately from physical book copies, track physical copy lifecycles across 5 states (`AVAILABLE`, `LOANED`, `RESERVED`, `DAMAGED`, `LOST`), issue loans and process normal/damaged returns with automatic fine calculation, match reservations to available copies, configure system policies, and monitor audit logs.

---

## User Roles & Permissions (RBAC)

| Feature / Screen | Member (`MEMBER`) | Staff (`STAFF`) | Notes |
|---|:---:|:---:|---|
| Login (Username / Email / User Number + Password) | ✅ | ✅ | BCrypt password verification, inactive users blocked |
| Book Search (Title, Author, ISBN, Category + Copy Counts & Shelf) | ✅ | ✅ | Displays total, loaned, available copies and shelf |
| View & Update Own Profile / Contact Info & Password | ✅ | ✅ | Scoped strictly to own account |
| View Active Loans, Overdue Days & Live Fine Estimate | ✅ *(Own Only)* | ✅ *(All Members)* | Enforced per user identity |
| Create & Cancel Reservations (FIFO Queue) | ✅ *(Own Only)* | ✅ | Automatic copy handoff on return/cancellation |
| View Loan & Return History | ✅ *(Own Only)* | ✅ *(All Members)* | Chronological persistent records |
| View & Mark Notifications as Read | ✅ *(Own Only)* | ✅ | Generated automatically via Observer pattern |
| Member Management (Create, List, Search, Update, Active/Inactive, Detail) | ❌ | ✅ | Uses `MemberFactory` |
| Book Catalog Management (CRUD) | ❌ | ✅ | Separate from physical copies |
| Physical Copy Inventory & Lifecycle Transitions | ❌ | ✅ | Managed via `BookCopyState` (State pattern) |
| Issue Loan & Process Return (Normal / Damaged) | ❌ | ✅ | Enforces member limit, active status, copy availability |
| Assign Available Copies to Pending Reservations | ❌ | ✅ | Marks reservation `READY` and notifies member |
| System Settings & Fine Strategy Configuration | ❌ | ✅ | Managed via `LibraryConfigManager` (Singleton) |
| Audit Logs | ❌ | ✅ | Recorded automatically via `AuditLogObserver` |

---

## Architecture & Technology Stack

- **Language:** Java (Maven compiler release `25`, tested on JDK 27)
- **Desktop GUI:** JavaFX 25 (`javafx-controls`, `javafx-fxml`) + custom CSS theme (`src/main/resources/styles/app.css`)
- **Database:** PostgreSQL 18 via JDBC (`org.postgresql:postgresql:42.7.5`), all PK/FK identifiers stored as `VARCHAR(36)` UUIDs
- **Security:** `jBCrypt` password hashing + Role-Based Access Control (`AbstractUser.getPermissions()`)
- **Build & Test:** Apache Maven Wrapper (`mvnw` / `mvnw.cmd`) + JUnit 5 (`5.11.4`)

### Layered Package Structure

```text
src/main/java/com/library/
├── Launcher.java & MainApp.java          # JavaFX entry point & scene routing
├── config/                               # DatabaseConnection, LibraryConfigManager (Singleton)
├── model/
│   ├── enums/                            # UserRole, Permission, CopyStatus, LoanStatus, ReservationStatus, EventType
│   ├── user/                             # AbstractUser (Abstract Class 1), Member, Staff
│   ├── book/                             # Book, BookCopy (State Context), BookSearchResult
│   ├── transaction/                      # AbstractLibraryTransaction (Abstract Class 2), LoanTransaction, ReservationTransaction
│   └── system/                           # Notification, AuditLog
├── pattern/
│   ├── factory/                          # UserFactory, MemberFactory, StaffFactory (Factory Method)
│   ├── state/                            # BookCopyState + 5 concrete states (State)
│   ├── observer/                         # LibraryEventManager, LibraryEventObserver + 3 observers (Observer)
│   ├── strategy/                         # FineCalculationStrategy + 3 strategies (Strategy)
│   └── facade/                           # LibraryCirculationFacade (Facade)
├── repository/                           # 8 PostgreSQL JDBC repositories (PreparedStatement)
├── service/                              # AuthService, BookCatalogService, MemberManagementService, LibraryContext
├── util/                                 # PasswordUtil (BCrypt)
└── ui/                                   # LoginView, MainShellView, member/* (6 views), staff/* (7 views)
```

---

## Abstract Classes & Design Patterns

For full architectural rationale and Turkish documentation, see [docs/design-patterns.md](docs/design-patterns.md).

### Abstract Classes (2)
1. **`AbstractUser`** (`com.library.model.user`) → Extended by **`Member`** and **`Staff`**. Encapsulates shared user attributes, contact validation, and password verification while delegating role and permission sets polymorphically.
2. **`AbstractLibraryTransaction`** (`com.library.model.transaction`) → Extended by **`LoanTransaction`** and **`ReservationTransaction`**. Defines common transaction metadata (`id`, `memberId`, `createdAt`, `notes`) and abstract contracts (`validate()`, `getTransactionSummary()`, `getStatusName()`).

### GoF Design Patterns (6 — Covering All 3 Categories)

| # | Pattern | GoF Category | Classes | Purpose |
|---|---|---|---|---|
| 1 | **Singleton** *(Required)* | Creational | `LibraryConfigManager` | Thread-safe (Double-Checked Locking) single source of truth for system settings (`maxLoanBooks`, `loanDurationDays`, `dailyFineAmount`, `reservationHoldDays`, `activeFineStrategy`), synchronized with PostgreSQL `system_settings`. |
| 2 | **Factory Method** *(Required)* | Creational | `UserFactory`, `MemberFactory`, `StaffFactory` | Encapsulates user creation (UUID generation, `MBR-`/`STF-` numbering, BCrypt hashing, role instantiation) without `if-else`/`switch-case` branching. |
| 3 | **State** *(Required)* | Behavioral | `BookCopy`, `BookCopyState`, `AvailableState`, `LoanedState`, `ReservedState`, `DamagedState`, `LostState` | Manages all 5 physical book copy states and legal transitions cleanly, blocking illegal transitions (e.g., lending a loaned/damaged/lost copy) with `IllegalStateException`. |
| 4 | **Observer** *(Required)* | Behavioral | `LibraryEventManager`, `LibraryEventObserver`, `ReservationQueueObserver`, `MemberNotificationObserver`, `AuditLogObserver` | Decouples library circulation events from side effects: auto-assigning returned copies to waiting reservations, persisting member notifications, and recording audit logs. |
| 5 | **Strategy** *(Additional 1)* | Behavioral | `FineCalculationStrategy`, `StandardDailyFineStrategy`, `ProgressiveFineStrategy`, `GracePeriodFineStrategy` | Enables runtime switching of overdue fine calculation policies (`STANDARD`, `PROGRESSIVE` 7+ days ×1.5, `GRACE_PERIOD` first 2 days free) directly from System Settings. |
| 6 | **Facade** *(Additional 2)* | Structural | `LibraryCirculationFacade` | Provides a clean high-level API (`borrowBook`, `returnBook`, `createReservation`, `assignCopyToReservation`, `cancelReservation`) to the JavaFX UI, coordinating 5 repositories, Singleton config, State, Strategy, and Observer subsystems. |

---

## UML Diagrams

### Use-Case Diagram
![Use-Case Diagram](docs/diagrams/use-case-diagram.png)

### Entity-Relationship (ER) Diagram
![ER Diagram](docs/diagrams/erd-diagram.png)

### Class Diagram (2 Abstract Classes & Core Domain)
![Class Diagram](docs/diagrams/class-diagram.png)

### Sequence Diagram (Book Return, Fine Strategy, State Transition & Observer Flow)
![Sequence Diagram](docs/diagrams/sequence-diagram.png)

---

## Database Setup & Running Instructions

### Prerequisites
- **Java JDK 25+** (e.g., JDK 25 LTS or JDK 27)
- **PostgreSQL 16 / 18** (with pgAdmin 4 or `psql`)

### 1. Clone the Repository
```bash
git clone https://github.com/i-bexx/library-management-system.git
cd library-management-system
```

### 2. Initialize PostgreSQL Database
1. Create a PostgreSQL database named `library_db`:
   ```sql
   CREATE DATABASE library_db ENCODING 'UTF8';
   ```
2. Run [database/schema.sql](database/schema.sql) on `library_db` to create all 8 tables, constraints, indexes, and default system settings.
3. *(Optional, recommended for demo)* Run [database/seed.sql](database/seed.sql) on `library_db` to populate sample accounts, 5 books, 10 physical copies across all 5 states, an active loan, an overdue loan, and a pending reservation.

### 3. Configure Database Credentials
Copy [config.properties.example](config.properties.example) to `config.properties` in the project root and set your local PostgreSQL credentials (`config.properties` is ignored by Git):

```properties
db.url=jdbc:postgresql://localhost:5432/library_db
db.username=postgres
db.password=YOUR_POSTGRES_PASSWORD
```

### 4. Launch the Desktop Application
On Windows (PowerShell):
```powershell
.\mvnw.cmd javafx:run
```
On macOS / Linux:
```bash
./mvnw javafx:run
```

*(If `JAVA_HOME` is not set in your system environment variables, set it before running, e.g., `$env:JAVA_HOME = 'C:\Program Files\Java\jdk-27.0.1.1'`.)*

---

## Demo Accounts

When [database/seed.sql](database/seed.sql) is loaded, the following accounts are available:

| Role | Username | User Number | Password | Demo Scenario |
|---|---|---|---|---|
| **Staff** | `personel1` | `STF-1001` | `123456` | Full staff dashboard, settings, inventory, circulation & audit logs |
| **Member 1** | `uye1` | `MBR-1001` | `123456` | Has 1 active loan, 1 overdue loan (5 days late for fine strategy testing), and 1 returned loan |
| **Member 2** | `uye2` | `MBR-1002` | `123456` | Has 1 `PENDING` reservation on *Suç ve Ceza* (auto-assigned when `CPY-1001` is returned) and 1 `READY` reservation |

---

## Testing

Run the JUnit 5 test suite covering both Abstract Classes and all GoF Design Patterns:

```powershell
.\mvnw.cmd test
```

Test suite: [DesignPatternsTest.java](src/test/java/com/library/DesignPatternsTest.java)

---

## Team Members

| Name | Role | GitHub Profile |
|---|---|---|
| **Yiğit Karabacak** | Architecture, UML Diagrams, Database Design & Documentation | [@i-bexx](https://github.com/i-bexx) |
| **Batuhan Toker** | Java Implementation, Design Patterns & Testing | [@Ba2](https://github.com/ba2han1) |
