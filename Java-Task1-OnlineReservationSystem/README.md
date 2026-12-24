# RailReserve — Online Reservation System

A desktop train ticket booking and cancellation app built with Java 17, Swing (FlatLaf), and SQLite. Created as Task 1 for the Oasis Infobyte Java Development Internship.

## What it does

- Login screen with salted PBKDF2 password hashing (press Enter to submit; wrong details show `Access denied`).
- Two-column booking form with inline validation for every field.
- Live train name lookup as you type a 5-digit train number (read-only field; shows `Train not found` if it doesn't exist).
- Auto-generated 10-digit PNR with collision retry and a confirmation dialog that lets you copy the PNR.
- Cancel screen where you look up a booking by PNR, check the details, and confirm before deleting.

## Built with

- **Java 17**
- **Swing + FlatLaf 3.5.4** for a cleaner desktop UI
- **SQLite** (`org.xerial:sqlite-jdbc` 3.47.1.0) — no separate DB server needed
- **Maven** for builds and dependency management
- **JUnit 5** for tests (each test runs against a temporary SQLite database)
- **PBKDF2WithHmacSHA256** (built into the JDK) for password hashing

## Run it

You only need **Java 17** and **Maven** installed.

```bash
cd Java-Task1-OnlineReservationSystem
mvn compile exec:java
```

To run the unit tests:

```bash
mvn test
```

## Demo login

- **Username:** `admin`
- **Password:** `admin123`

For a step-by-step walkthrough and the list of sample train numbers, see [docs/USER_GUIDE.md](docs/USER_GUIDE.md). For the original design spec and requirements, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## How the code is organized

I split the app into three layers so the UI never touches SQL directly and the DAOs never touch Swing:

**UI → Service → DAO → SQLite**

```text
src/main/java/com/reservation/
  App.java                  Wires everything together and launches the UI
  config/
    Database.java           Opens SQLite connections with foreign keys enabled
    DatabaseInitializer.java Runs schema.sql and seeds default trains + demo user
  model/
    Train.java              Train record
    Booking.java            Booking record
  dao/
    UserDao.java            User lookup
    TrainDao.java           Train lookup
    BookingDao.java         Insert, fetch, and delete bookings
  service/
    AuthService.java        Password verification
    BookingService.java     Validation, PNR retry, lookup, and cancellation
    Validator.java          Field and PNR rules + dropdown lists
    PnrGenerator.java       Random 10-digit PNR generator
  ui/
    Theme.java              Colors, fonts, and FlatLaf setup
    LoginFrame.java         Login window
    MainFrame.java          Sidebar and CardLayout dashboard
    BookingPanel.java       Booking form and confirmation popup
    CancelPanel.java        PNR lookup and cancel screen
src/main/resources/schema.sql
src/test/java/com/reservation/
```

## Screenshots

Put screenshots under `docs/screenshots/` after running the app locally:

- `docs/screenshots/login.png`
- `docs/screenshots/book-ticket.png`
- `docs/screenshots/confirmation.png`
- `docs/screenshots/cancel-ticket.png`
