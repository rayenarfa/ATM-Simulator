# ATM Simulator (Swing + SQLite)

A simple educational ATM simulator desktop application built with:
- **Java Swing** for the GUI (login, registration, dashboard)
- **SQLite** for local persistence (`atm.db`)

## Features

- **Register account** with:
  - username
  - password
  - 4-digit numeric **PIN**
- **Login** using username + password
- **Dashboard** with:
  - **Current balance** displayed from SQLite
  - **Deposit** and **Withdraw**
  - Each deposit/withdraw requires a **4-digit PIN confirmation**
    - If the PIN is wrong, the transaction is rejected
    - If correct, the balance is updated in SQLite and the UI refreshes
- **Change PIN** (simulation)
  - No old PIN is required (per your request)
  - New PIN is persisted to SQLite
- **Transaction logs**
  - Every deposit/withdraw is recorded in a `logs` table with:
    - user id
    - action type
    - amount
    - timestamp

## Database

The app uses a local SQLite file: `atm.db`.

Schema:
- `users(id, username, password, pin, balance)`
- `logs(id, user_id, action, amount, time)`

## Project Layout

- `src/gui`: Swing frames (`LoginFrame`, `RegisterFrame`, `DashboardFrame`)
- `src/service`: business logic (`AuthService`, `AccountService`)
- `src/db`: SQLite connection + schema initialization (`Database`)
- `src/util`: small utilities (`PinUtil`)
- `src/model`: data model (`User`)

## How to Run

### Option A: Run from IntelliJ IDEA

1. Open the project.
2. Ensure your module/run configuration includes these jars on the runtime classpath:
   - `sqlite-jdbc-3.45.1.0.jar`
   - `slf4j-api-2.0.12.jar`
   - `slf4j-simple-2.0.12.jar`
3. Run `Main`.

### Option B: Compile + run from terminal

From the project directory:
```bash
javac -cp .:sqlite-jdbc-3.45.1.0.jar:slf4j-api-2.0.12.jar:slf4j-simple-2.0.12.jar $(find src -name '*.java')
java -cp out/production/atm-simulator:sqlite-jdbc-3.45.1.0.jar:slf4j-api-2.0.12.jar:slf4j-simple-2.0.12.jar Main
```

If your compiled output directory differs, adjust the `-cp` accordingly.

## Notes

- This is intentionally a minimal simulation app (not production-grade security).
- Credentials and PINs are stored as plain text in SQLite for simplicity.

