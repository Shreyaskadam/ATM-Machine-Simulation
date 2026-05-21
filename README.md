# ATM Machine Simulation

A console-based Java ATM simulator with PIN authentication, balance operations, and a daily withdrawal limit.

## Features

- **Check balance** — view current account balance
- **Deposit** — add funds to the account
- **Withdraw** — withdraw funds (validates balance and daily limit)
- **Mini statement** — last 5 transactions with timestamps
- **PIN validation** — 3 attempts before card is blocked
- **Daily withdrawal limit** — $5,000 per day (resets at midnight)

## Demo credentials

| Field    | Value      |
|----------|------------|
| Account  | ACC-1001   |
| Holder   | Shreyas Kadam   |
| PIN      | 1234       |
| Balance  | $2,500.00  |

## How to run

### Command line (from project root)

```bash
javac -d out src/atm/*.java
java -cp out atm.Main
```

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force -Path out
javac -d out src/atm/*.java
java -cp out atm.Main
```

## Project structure

```
src/atm/
  Main.java        — CLI menu and user input
  ATMMachine.java  — ATM operations and PIN logic
  Account.java     — balance, transactions, daily limit
  Transaction.java — transaction record for mini statement
```
