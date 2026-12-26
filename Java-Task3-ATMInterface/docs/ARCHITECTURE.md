# ATM Interface: PRD and Architecture

A console ATM in Java, built to practise object-oriented programming and safe handling of user data. It is a learning simulation, not real banking software.

## 1. Learning goals

| Concept | Where you practise it |
| --- | --- |
| Classes and objects | The five classes |
| Encapsulation | Private balance and PIN data in `Account` |
| Collections | `ArrayList` of transactions |
| Control flow | Menu with `switch-case`, login attempt loop |
| Input validation | Amounts, menu choices, account IDs |
| Secure coding | PIN protection and limited data access |

## 2. Features

| Feature | Behaviour |
| --- | --- |
| Login | User ID and PIN. Access is denied after 3 incorrect attempts. |
| Transaction History | Lists the transactions of the current session. |
| Withdraw | Checks the balance, updates it and records the transaction. |
| Deposit | Updates the balance and records the transaction. |
| Transfer | Checks the balance, updates both accounts and records the transaction. |
| Quit | Shows a goodbye message and exits. |

If the balance is too low, show **Insufficient Funds** and change nothing.

## 3. Security and data privacy

- Store each PIN as a salted PBKDF2 hash, never as plain text in an account.
- Hide the PIN while typing with `Console.readPassword()`. Some IDE consoles do not support it, so run the program from a terminal.
- Clear the PIN from memory after checking it.
- Show the same message for a wrong User ID and a wrong PIN.
- Never print or record a PIN, and never show another user’s balance or history.
- Reject zero, negative and non-numeric amounts, and transfers to your own or an unknown account.
- Complete all checks before changing either balance in a transfer.
- Keep data in memory only, so nothing remains after the program closes.
- Use made-up sample data, not real names or bank details.

## 4. Design

| Class | Responsibility |
| --- | --- |
| `Main` | Starts the program |
| `ATM` | Login, menu, input and output |
| `Bank` | Finds accounts, verifies PINs and performs transfers |
| `Account` | Balance, PIN hash and transaction list, with controlled access |
| `Transaction` | Type, amount and recipient ID |

Use `BigDecimal` for money. Return the history as a read-only list. Preload two demo accounts: `user1` (PIN 1234, balance 10000) and `user2` (PIN 5678, balance 5000).

## 5. Steps to build

1. Write `Transaction` and `Account`, then test deposit and withdrawal.
2. Add `Bank` with PIN hashing and transfers.
3. Add `ATM` for login and the menu, then `Main`.
4. Test wrong PINs, invalid amounts and low balance.

**Done when:** every feature works and you can explain what each class does and how the PIN is protected.
