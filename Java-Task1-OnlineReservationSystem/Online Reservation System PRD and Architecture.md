# Online Reservation System: PRD and Architecture

Build brief for Antigravity · 25 December 2026

## 1. Product overview

A desktop train reservation app where a user logs in, books a ticket, gets a PNR, and later cancels it using that PNR.

**Users:** a single role, the booking clerk or passenger with a login.

**Success:** every feature below works from a clean clone with one command, with no database server to install.

**Out of scope:** payments, seat availability, fares, admin panel, online APIs, self-registration.

## 2. Functional requirements

| ID | Feature | Acceptance criteria |
| --- | --- | --- |
| F1 | Login | Username and password fields. Valid credentials open the dashboard. Invalid ones show “Access denied” and stay on the login screen. |
| F2 | Reservation form | Passenger name, train number, train name, class, journey date, source, destination. |
| F3 | Train name auto-fill | Updates as the train number is typed. Read-only. Unknown number shows “Train not found”. |
| F4 | Book | Saves to the database with a unique, auto-generated 10-digit PNR. |
| F5 | Booking confirmation | Dialog shows the PNR and all booking details, with a Copy PNR button. |
| F6 | Fetch by PNR | Shows full booking details, or “No booking found”. |
| F7 | Cancel | “Are you sure?” dialog. Yes deletes the record. No changes nothing. |
| F8 | Validation | Rules in section 3. Errors appear beside the form and nothing is saved. |

## 3. Validation rules

| Field | Rule |
| --- | --- |
| All required fields | Not empty after trimming |
| Passenger name | Letters, spaces and periods, 2 to 50 characters |
| Train number | Exactly 5 digits and present in the trains table |
| Journey date | `yyyy-MM-dd`, a real calendar date, today or later |
| Class | One of Sleeper, AC 3 Tier, AC 2 Tier, AC First, Second Sitting |
| Source and destination | Chosen from the station list and different from each other |
| PNR | Exactly 10 digits |

## 4. UI design

Java Swing with the FlatLaf look and feel: modern, and still plain Java.

- **Login:** centred card with title, two fields and a full-width button. Enter key submits.
- **Dashboard:** one window with a left sidebar (Book Ticket, Cancel Ticket, Logout) and a `CardLayout` content area.
- **Book Ticket:** two-column `GridBagLayout` form, with Book and Clear buttons.
- **Cancel Ticket:** PNR field and Fetch button, a read-only details card, and a red Cancel Booking button enabled only after a successful fetch.
- **Theme:** navy sidebar, white cards, one blue accent, rounded corners, 14 px base font. Keep all colours in one `Theme` class.

## 5. Tech stack

| Area | Choice |
| --- | --- |
| Language | Java 17 |
| GUI | Swing with FlatLaf 3.5.4 |
| Database | SQLite through `org.xerial:sqlite-jdbc` 3.47.1.0 |
| Build | Maven |
| Tests | JUnit 5 |
| Password hashing | PBKDF2 (built into the JDK) |

## 6. Architecture

Three layers, with calls going one way only: **UI → Service → DAO → SQLite**. The UI holds no SQL, and the DAOs hold no Swing code.

```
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

**Booking flow:** BookingPanel collects input → BookingService validates it → PnrGenerator creates a PNR → BookingDao inserts it → the panel shows the confirmation. If the PNR already exists, generate a new one and retry.

**Cancellation flow:** CancelPanel fetches by PNR → shows details → user confirms → BookingDao deletes the row → the panel clears and reports success.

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

On first run, seed about 10 sample trains and a demo user (`admin` / `admin123`, stored hashed). Seeding must be safe to repeat.

## 8. Engineering rules

- Use `PreparedStatement` for every query with input, and try-with-resources for all JDBC objects.
- Enable SQLite foreign keys on every connection.
- Start the UI with `SwingUtilities.invokeLater`, and run database calls in `SwingWorker`.
- Show friendly error dialogs, never raw stack traces.
- Write tests for validation, login, booking and cancellation, using a temporary database.

## 9. Build plan for Antigravity

1. Maven setup, schema, seed data and database connection.
2. Models, DAOs and services, with passing tests.
3. Theme, login screen and dashboard.
4. Booking screen with auto-fill and confirmation.
5. Cancellation screen.
6. README with setup steps, demo login and screenshots.

**Kickoff prompt:**

> Read this PRD and architecture document. Build the app one phase at a time following section 9. After each phase, run `mvn test`, summarise what changed, and wait for my approval. Do not add frameworks, web front ends or features listed as out of scope. Keep the code simple enough for a student to explain.

**Done when:** F1 to F8 pass a manual check, `mvn test` passes, and `mvn compile exec:java` launches the app.
