# ATM Interface

A console-based ATM simulation written in plain Java. Built as Task 3 for the Oasis Infobyte Java Development Internship to practise OOP, `BigDecimal` money handling, collections, and basic PIN security.

## What you need

- **Java 17** or newer (JDK)
- A system terminal (`cmd`, PowerShell, etc.) so `Console.readPassword()` can hide your PIN while typing.

No Maven, database, or external libraries are needed.

## How to run

```bash
cd Java-Task3-ATMInterface
javac *.java
java Main
```

## Demo accounts

| User ID | PIN | Starting Balance |
| --- | --- | --- |
| `user1` | `1234` | `10000.00` |
| `user2` | `5678` | `5000.00` |

All data lives in memory only—closing the program resets everything.

## What each file does

- **`Main.java`** — Creates `Bank` and `ATM` and starts the program.
- **`ATM.java`** — Handles the 3-attempt login loop, reads PINs with `Console.readPassword()`, shows the menu (`switch-case`), validates amounts, and prints friendly messages.
- **`Bank.java`** — Stores the demo accounts, hashes and verifies PINs using salted **PBKDF2WithHmacSHA256** (constant-time check via `MessageDigest.isEqual`), clears `char[]` PIN arrays after checking, and completes every validation check before moving money in a transfer.
- **`Account.java`** — Keeps `balance`, `pinHash`, `salt`, and the transaction `ArrayList` private. Returns transaction history as a read-only copy.
- **`Transaction.java`** — Immutable entry storing the type (`Deposit`, `Withdraw`, `Transfer Out`, `Transfer In`), `BigDecimal` amount, and counterparty user ID (if it was a transfer).
done
For the full design notes, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
