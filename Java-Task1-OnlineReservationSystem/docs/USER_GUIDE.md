# How to Run and Use RailReserve

This is a quick guide to get the **Online Reservation System** running on your machine after cloning it from GitHub.

## What you need

- **Java 17** or newer (I used Eclipse Temurin JDK 17)
- **Maven** (`winget install Apache.Maven` on Windows, or grab it from maven.apache.org)

You don't need to install MySQL or any database server. The app uses SQLite, so it creates `reservation.db` automatically the first time you run it.

Quick check in your terminal:

```bash
java -version
mvn -version
```

## Running the app

```bash
git clone https://github.com/prerana-choube/OIBSIP.git
cd OIBSIP/Java-Task1-OnlineReservationSystem
mvn compile exec:java
```

The first run takes a minute because Maven downloads FlatLaf, the SQLite driver, and JUnit. After that, it starts up right away.

If you want to run the tests too:

```bash
mvn test
```

## Demo login

Use the default account created on first launch:

- **Username:** `admin`
- **Password:** `admin123`

## Using the app

### Booking a ticket

1. Click **Book Ticket** in the sidebar.
2. Fill in the passenger name, class, journey date (`yyyy-MM-dd`, today or later), and pick two different stations.
3. Type a 5-digit train number from the list below. The train name fills itself in automatically.
4. Click **Book Ticket**. You'll get a confirmation popup with your 10-digit PNR and a **Copy PNR** button.

### Cancelling a ticket

1. Click **Cancel Ticket** in the sidebar.
2. Paste or type the 10-digit PNR and press **Fetch Booking** (or hit Enter).
3. Check the booking details.
4. Click **Cancel Booking**, then confirm **Yes** to remove it.

Click **Logout** at the bottom of the sidebar whenever you want to switch back to the login screen.

## Sample train numbers

| Train No. | Train Name |
| --- | --- |
| `12951` | Mumbai Rajdhani Express |
| `12301` | Howrah Rajdhani Express |
| `12002` | Bhopal Shatabdi Express |
| `12009` | Mumbai Shatabdi Express |
| `22436` | Vande Bharat Express |
| `12627` | Karnataka Express |
| `12841` | Coromandel Express |
| `12903` | Golden Temple Mail |
| `12621` | Tamil Nadu Express |
| `12423` | Dibrugarh Rajdhani Express |

## Input rules

- None of the fields can be left blank.
- Passenger name: letters, spaces, and periods only (2–50 characters).
- Train number: 5 digits, and it must match one of the trains in the database.
- Journey date: real calendar date in `yyyy-MM-dd` format, today or later.
- Source and destination must be different stations.
- PNR: 10 digits.

## Common issues

- **`mvn` is not recognized:** Make sure Maven's `bin` folder is in your `PATH`, then open a new terminal window.
- **Wrong Java version:** Check `java -version` and point `JAVA_HOME` to JDK 17.
- **Want a fresh database?** Close the app and delete `reservation.db` inside `Java-Task1-OnlineReservationSystem/`. It gets recreated with the default trains and login on the next run.
