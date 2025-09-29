# ATM

## Overview
This project implements a fully functional **ATM (Automated Teller Machine) System** in Java using:
- **State Design Pattern** → for handling card insertion, authentication, operation selection, and transaction flow.
- **Singleton Pattern** → ensures only one ATM machine context exists at runtime.
- **Greedy Algorithm** for cash dispensing.

The simulation demonstrates how an ATM transitions between states and interacts with accounts, cards, and its cash inventory.

---

## Key Features
- Card insertion and validation
- PIN authentication
- Balance inquiry
- Cash withdrawal
- Greedy-based cash dispensing
- State-based transaction flow
- Account and card management
- ATM cash inventory management

---

## Architecture

### 1. Core Components
- **ATMMachineContext (Singleton Context)**
  - Manages the current state
  - Orchestrates all ATM operations
  - Maintains accounts, cards, and inventory

- **ATMState (Interface)**
  - Defines the contract for all ATM states
  - States:
    - `IdleState` → Waiting for card
    - `HasCardState` → Card inserted, awaiting PIN
    - `SelectOperationState` → PIN validated, user selects transaction
    - `TransactionState` → Transaction processing

### 2. Supporting Components
- **Account**
  - Represents a bank account
  - Supports withdrawal, deposit, and balance check
- **Card**
  - Represents an ATM card linked to an account
  - Supports PIN validation
- **ATMInventory**
  - Manages cash denominations
  - Uses a greedy algorithm for dispensing
- **Enums**
  - `CashType` → BILL_100, BILL_50, BILL_20, BILL_10, BILL_5, BILL_1
  - `TransactionType` → WITHDRAW_CASH, CHECK_BALANCE

---
## UML Class Diagram

![ClassDiagram](ATMUML.png)

---

## Initial ATM Inventory
- $100 × 10 = $1000  
- $50 × 10 = $500  
- $20 × 20 = $400  
- $10 × 30 = $300  
- $5 × 20 = $100  
- $1 × 50 = $50  
**Total = $2350**

---

## Example Flow
1. Insert card → `IdleState → HasCardState`
2. Enter correct PIN → `HasCardState → SelectOperationState`
3. Choose withdrawal → `SelectOperationState → TransactionState`
4. Dispense cash (optimal denominations)
5. Option to check balance / continue / return card
6. Card returned → `Back to IdleState`

---

## How to Run
1. Compile all `.java` files:
   ```bash
   javac *.java

2. Run the Main class:
   ```bash
   java Main
