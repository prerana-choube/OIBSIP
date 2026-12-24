# Online Reservation System — Design & Architecture

Notes on how **RailReserve** is structured, the rules it enforces, and how the database is set up.

## 1. Overview

A desktop train reservation app where a user logs in, books a ticket to get a 10-digit PNR, and cancels it later using that PNR.

- **Users:** single role (booking clerk or passenger with a login).
- **Goal:** runs from a fresh clone with one command (`mvn compile exec:java`), with no database server to install.
- **Out of scope:** payments, seat availability, fares, admin panel, online APIs, self-registration.

## 2. Features

| ID | Feature | What it does |
| --- | --- | --- |
| F1 | Login | Username and password fields. Valid details open the dashboard; invalid ones show `Access denied` and stay on the login screen. |
| F2 | Reservation form | Passenger name, train number, train name, class, journey date, source, destination. |
| F3 | Train name auto-fill | Updates as you type a 5-digit train number. Read-only. Unknown numbers show `Train not found`. |
| F4 | Book | Saves to SQLite with a unique, auto-generated 10-digit PNR. |
| F5 | Booking confirmation | Popup showing the PNR and full booking details, with a **Copy PNR** button. |
| F6 | Fetch by PNR | Shows full booking details, or `No booking found`. |
| F7 | Cancel | `Are you sure?` confirmation dialog. Yes deletes the record; No leaves it untouched. |
| F8 | Validation | Rules below. Errors appear next to the fields and nothing gets saved. |

## 3. Validation rules

| Field | Rule |
| --- | --- |
| Required fields | Cannot be empty after trimming |
| Passenger name | Letters, spaces, and periods only, 2 to 50 characters |
| Train number | Exactly 5 digits and present in the `trains` table |
| Journey date | `yyyy-MM-dd`, a real calendar date, today or later |
| Class | One of Sleeper, AC 3 Tier, AC 2 Tier, AC First, Second Sitting |
| Source and destination | Picked from the station list and different from each other |
| PNR | Exactly 10 digits |

## 4. UI layout

Built with Java Swing and FlatLaf so it looks modern while staying plain Java.

- **Login:** centered card with username, password, and a full-width Sign In button. Enter key submits.
- **Dashboard:** single window with a navy left sidebar (Book Ticket, Cancel Ticket, Logout) and a `CardLayout` content area.
- **Book Ticket:** two-column `GridBagLayout` form with Book Ticket and Clear buttons, plus a clickable Available Trains table below it.
- **Cancel Ticket:** PNR field with Fetch Booking button, read-only details card, and a red Cancel Booking button enabled only after a successful fetch.
- **Theme:** all colors, fonts (14 px base), and corner radii live in `Theme.java`.

## 5. Tech stack

| Area | Choice |
| --- | --- |
| Language | Java 17 |
| GUI | Swing with FlatLaf 3.5.4 |
| Database | SQLite via `org.xerial:sqlite-jdbc` 3.47.1.0 |
| Build | Maven |
| Tests | JUnit 5 |
| Password hashing | PBKDF2WithHmacSHA256 (built into the JDK) |

## 6. Architecture

Three layers with calls going one way only: **UI → Service → DAO → SQLite**. The UI never runs SQL, and the DAOs never import Swing.

```text
src/main/java/com/reservation/
  App.java
  config/   Database, DatabaseInitializer
  model/    Booking, Train (records)
  dao/      UserDao, TrainDao, BookingDao
  service/  AuthService, BookingService, Validator, PnrGenerator
  ui/       LoginFrame, MainFrame, BookingPanel, CancelPanel, Theme
src/main/resources/schema.sql
src/test/java/com/reservation/
```

- **Booking flow:** `BookingPanel` collects input → `BookingService` validates it → `PnrGenerator` creates a 10-digit PNR → `BookingDao` inserts it → confirmation dialog opens. If a PNR collides, a new one is generated and retried.
- **Cancellation flow:** `CancelPanel` fetches by PNR → shows details → user confirms → `BookingDao` deletes the row → form clears and reports success.

## 7. Database schema

```sql
CREATE TABLE IF NOT EXISTS users (
  id            INTEGER PRIMARY KEY AUTOINCREMENT,
  username      TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  salt          TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS trains (
  train_number TEXT PRIMARY KEY,
  train_name   TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
  pnr            TEXT PRIMARY KEY,
  passenger_name TEXT NOT NULL,
  train_number   TEXT NOT NULL REFERENCES trains(train_number),
  class_type     TEXT NOT NULL,
  journey_date   TEXT NOT NULL,
  source         TEXT NOT NULL,
  destination    TEXT NOT NULL,
  booked_by      INTEGER NOT NULL REFERENCES users(id),
  created_at     TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

On first launch, 10 sample trains and the demo user (`admin` / `admin123`, stored hashed) are inserted. Seeding uses `INSERT OR IGNORE` and checks whether the user already exists, so it is safe to run on every startup.

## 8. Engineering notes

- Every parameterized query uses `PreparedStatement` with try-with-resources for all JDBC objects.
- `PRAGMA foreign_keys = ON` and `PRAGMA busy_timeout = 5000` are enabled on every SQLite connection.
- UI starts on the EDT with `SwingUtilities.invokeLater`, and database calls run inside `SwingWorker`.
- Errors are shown as readable dialogs instead of raw stack traces.
- Unit tests cover database setup, login, validation, booking, PNR collision retry, and cancellation using temporary SQLite databases.

