# OIBSIP

My Java Development Internship projects for Oasis Infobyte.

## Task 1 — [Online Reservation System (RailReserve)](Java-Task1-OnlineReservationSystem/)

A desktop train reservation app built with Java 17, Swing (FlatLaf), SQLite, and Maven. Supports login, ticket booking with live train name lookup and PNR generation, PNR search, and confirmed cancellation.

### Quick start

```bash
cd Java-Task1-OnlineReservationSystem
mvn compile exec:java
```

- **Demo login:** `admin` / `admin123`
- **User guide:** [docs/USER_GUIDE.md](Java-Task1-OnlineReservationSystem/docs/USER_GUIDE.md)
- **Project overview:** [README.md](Java-Task1-OnlineReservationSystem/README.md)
- **Design & architecture:** [docs/ARCHITECTURE.md](Java-Task1-OnlineReservationSystem/docs/ARCHITECTURE.md)

## Task 2 — [Number Guessing Game](Java-Task2-NumberGuessingGame/)

A desktop number guessing game built with plain Java, Swing, and `java.util.Random` (no external libraries). Includes Easy/Medium/Hard difficulty levels, attempt tracking, input validation, Play Again, and round score history.

### Quick start

```bash
cd Java-Task2-NumberGuessingGame
javac *.java
java GuessingGame
```

- **Project overview:** [README.md](Java-Task2-NumberGuessingGame/README.md)
- **Design notes:** [docs/ARCHITECTURE.md](Java-Task2-NumberGuessingGame/docs/ARCHITECTURE.md)

## Task 3 — [ATM Interface](Java-Task3-ATMInterface/)

A console ATM simulation built with plain Java, `BigDecimal`, and salted PBKDF2 PIN hashing. Supports login (3 attempts max), transaction history, withdraw, deposit, and validated transfers between two demo accounts (`user1` / `1234`, `user2` / `5678`).

### Quick start

```bash
cd Java-Task3-ATMInterface
javac *.java
java Main
```

- **Project overview:** [README.md](Java-Task3-ATMInterface/README.md)
- **Design notes:** [docs/ARCHITECTURE.md](Java-Task3-ATMInterface/docs/ARCHITECTURE.md)
