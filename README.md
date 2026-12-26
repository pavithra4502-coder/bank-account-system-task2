# Bank Account System (Java OOP)

A console bank showing encapsulation, inheritance and custom exceptions.

## Features
- Abstract `Account` with `SavingsAccount` (minimum balance 1000, 4% yearly interest) and `CurrentAccount` (overdraft 10,000)
- `InsufficientFundsException` for disallowed withdrawals
- Transaction history: date, type, amount, balance after
- Menu: open, deposit, withdraw, transfer, statement, add interest
- Private balance, zero/negative amounts rejected, failed transfers change nothing
- JUnit 5 tests

Data is kept in memory and is lost on exit.

## Run
Needs JDK 17 or later.

    mvn compile
    java -cp target/classes bank.Main

## Test
    mvn test

In VS Code: install "Extension Pack for Java", open this folder, run `Main.java`, and run tests from the Testing panel.
