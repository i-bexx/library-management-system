-- ============================================================================
-- PRJ-1: Library Management System - PostgreSQL Database Schema
-- All primary keys (PK) and foreign keys (FK) use VARCHAR(36) (UUID).
-- ============================================================================

-- 1. USERS (AbstractUser -> Member | Staff - Single Table Inheritance)
CREATE TABLE IF NOT EXISTS users (
    id              VARCHAR(36)  PRIMARY KEY,
    user_number     VARCHAR(30)  NOT NULL UNIQUE,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(120) NOT NULL,
    phone           VARCHAR(25),
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('MEMBER', 'STAFF')),
    department      VARCHAR(80),
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. BOOKS (Catalog Entries)
CREATE TABLE IF NOT EXISTS books (
    id               VARCHAR(36)  PRIMARY KEY,
    isbn             VARCHAR(20)  NOT NULL UNIQUE,
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(150) NOT NULL,
    publisher        VARCHAR(120),
    publication_year INT          CHECK (publication_year >= 1000 AND publication_year <= 2100),
    category         VARCHAR(80)  NOT NULL,
    shelf_location   VARCHAR(50),
    description      TEXT,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. PHYSICAL BOOK COPIES (State Pattern: BookCopyState)
CREATE TABLE IF NOT EXISTS book_copies (
    id              VARCHAR(36) PRIMARY KEY,
    book_id         VARCHAR(36) NOT NULL REFERENCES books(id) ON DELETE RESTRICT,
    barcode         VARCHAR(50) NOT NULL UNIQUE,
    status          VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                    CHECK (status IN ('AVAILABLE', 'LOANED', 'RESERVED', 'DAMAGED', 'LOST')),
    condition_notes TEXT,
    created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. LOANS (LoanTransaction extends AbstractLibraryTransaction)
CREATE TABLE IF NOT EXISTS loans (
    id                 VARCHAR(36)    PRIMARY KEY,
    member_id          VARCHAR(36)    NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    staff_id           VARCHAR(36)    NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    book_copy_id       VARCHAR(36)    NOT NULL REFERENCES book_copies(id) ON DELETE RESTRICT,
    loan_date          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date           TIMESTAMP      NOT NULL,
    return_date        TIMESTAMP,
    late_days          INT            NOT NULL DEFAULT 0 CHECK (late_days >= 0),
    fine_amount        NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (fine_amount >= 0),
    fine_strategy_used VARCHAR(30)    CHECK (fine_strategy_used IN ('STANDARD', 'PROGRESSIVE', 'GRACE_PERIOD')),
    status             VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE'
                       CHECK (status IN ('ACTIVE', 'RETURNED', 'OVERDUE')),
    notes              TEXT,
    CHECK (due_date >= loan_date)
);

-- 5. RESERVATIONS (ReservationTransaction extends AbstractLibraryTransaction)
CREATE TABLE IF NOT EXISTS reservations (
    id               VARCHAR(36) PRIMARY KEY,
    member_id        VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    book_id          VARCHAR(36) NOT NULL REFERENCES books(id) ON DELETE RESTRICT,
    assigned_copy_id VARCHAR(36) REFERENCES book_copies(id) ON DELETE SET NULL,
    request_date     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at       TIMESTAMP,
    status           VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                     CHECK (status IN ('PENDING', 'READY', 'FULFILLED', 'CANCELLED', 'EXPIRED')),
    notes            TEXT
);

-- 6. SYSTEM SETTINGS (Singleton: LibraryConfigManager - Single Row)
CREATE TABLE IF NOT EXISTS system_settings (
    id                    VARCHAR(36)    PRIMARY KEY CHECK (id = 'DEFAULT'),
    max_loan_books        INT            NOT NULL DEFAULT 3 CHECK (max_loan_books >= 1),
    loan_duration_days    INT            NOT NULL DEFAULT 14 CHECK (loan_duration_days >= 1),
    daily_fine_amount     NUMERIC(10, 2) NOT NULL DEFAULT 5.00 CHECK (daily_fine_amount >= 0),
    reservation_hold_days INT            NOT NULL DEFAULT 3 CHECK (reservation_hold_days >= 1),
    active_fine_strategy  VARCHAR(30)    NOT NULL DEFAULT 'STANDARD'
                          CHECK (active_fine_strategy IN ('STANDARD', 'PROGRESSIVE', 'GRACE_PERIOD')),
    updated_by            VARCHAR(36)    REFERENCES users(id) ON DELETE SET NULL,
    updated_at            TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 7. NOTIFICATIONS (Observer: MemberNotificationObserver)
CREATE TABLE IF NOT EXISTS notifications (
    id                VARCHAR(36)  PRIMARY KEY,
    user_id           VARCHAR(36)  NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title             VARCHAR(150) NOT NULL,
    message           TEXT         NOT NULL,
    notification_type VARCHAR(30)  NOT NULL
                      CHECK (notification_type IN ('RESERVATION_READY', 'OVERDUE', 'LOAN_INFO', 'GENERAL')),
    is_read           BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 8. AUDIT LOGS (Observer: AuditLogObserver)
CREATE TABLE IF NOT EXISTS audit_logs (
    id            VARCHAR(36) PRIMARY KEY,
    actor_user_id VARCHAR(36) REFERENCES users(id) ON DELETE SET NULL,
    action_type   VARCHAR(50) NOT NULL,
    entity_type   VARCHAR(30) NOT NULL,
    entity_id     VARCHAR(36),
    description   TEXT        NOT NULL,
    created_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Performance Indexes
CREATE INDEX IF NOT EXISTS idx_books_title_author ON books (title, author);
CREATE INDEX IF NOT EXISTS idx_books_category     ON books (category);
CREATE INDEX IF NOT EXISTS idx_book_copies_book   ON book_copies (book_id, status);
CREATE INDEX IF NOT EXISTS idx_loans_member       ON loans (member_id, status);
CREATE INDEX IF NOT EXISTS idx_loans_copy         ON loans (book_copy_id, status);
CREATE INDEX IF NOT EXISTS idx_res_book_status    ON reservations (book_id, status, request_date);
CREATE INDEX IF NOT EXISTS idx_notif_user_read    ON notifications (user_id, is_read);

-- Default System Settings Row (Singleton initial data)
INSERT INTO system_settings (
    id, max_loan_books, loan_duration_days, daily_fine_amount, reservation_hold_days, active_fine_strategy
) VALUES (
    'DEFAULT', 3, 14, 5.00, 3, 'STANDARD'
) ON CONFLICT (id) DO NOTHING;
