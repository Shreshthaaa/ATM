import java.util.*;

public class ATMMachineContext {
    private ATMState currentState;
    private Card currentCard;
    private Account currentAccount;
    private final ATMInventory atmInventory;
    private final Map<String, Account> accounts = new HashMap<>();
    private TransactionType selectedOperation;
    private boolean pinValidated;

    public ATMMachineContext(ATMInventory inventory) {
        this.atmInventory = inventory;
        this.currentState = ATMStateFactory.getInstance().getIdleState();
    }

    // account management
    public void addAccount(Account acc) {
        accounts.put(acc.getAccountNumber(), acc);
    }

    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    // state actions
    public synchronized boolean insertCard(Card card) {
        if (!(currentState instanceof IdleState)) {
            System.out.println("Cannot insert card unless ATM is idle.");
            return false;
        }
        this.currentCard = card;
        this.currentAccount = getAccount(card.getAccountNumber());
        this.pinValidated = false;
        advanceState();
        return true;
    }

    public synchronized boolean enterPin(int pin) {
        if (currentCard == null) {
            System.out.println("No card inserted.");
            return false;
        }
        if (!(currentState instanceof HasCardState)) {
            System.out.println("Cannot enter PIN in current state: " + currentState.getStateName());
            return false;
        }
        if (currentCard.validatePin(pin)) {
            this.pinValidated = true;
            System.out.println("PIN validated.");
            advanceState();
            return true;
        } else {
            System.out.println("Invalid PIN.");
            return false;
        }
    }

    public synchronized boolean selectOperation(TransactionType type) {
        if (!(currentState instanceof SelectOperationState)) {
            System.out.println("Cannot select operation in current state: " + currentState.getStateName());
            return false;
        }
        this.selectedOperation = type;
        advanceState();
        return true;
    }

    public synchronized boolean performTransaction(double amount) {
        if (!(currentState instanceof TransactionState)) {
            System.out.println("Not ready to perform transaction.");
            return false;
        }
        if (selectedOperation == null) {
            System.out.println("No operation selected.");
            return false;
        }
        boolean result;
        switch (selectedOperation) {
            case CHECK_BALANCE:
                checkBalance();
                result = true;
                break;
            case WITHDRAW_CASH:
                result = performWithdrawal((int) amount);
                break;
            default:
                result = false;
        }
        this.selectedOperation = null;
        advanceState();
        return result;
    }

    public synchronized void returnCard() {
        if (currentCard == null) {
            System.out.println("No card to return.");
            return;
        }
        System.out.println("Returning card: " + currentCard.getCardNumber());
        currentCard = null;
        currentAccount = null;
        pinValidated = false;
        selectedOperation = null;
        currentState = ATMStateFactory.getInstance().getIdleState();
    }

    public synchronized void cancelTransaction() {
        System.out.println("Transaction cancelled.");
        selectedOperation = null;
        pinValidated = false;
        returnCard();
    }

    public synchronized void advanceState() {
        ATMState next = currentState.next(this);
        if (next != null) currentState = next;
        System.out.println("ATM State advanced to: " + currentState.getStateName());
    }

    // helper operations
    private void checkBalance() {
        if (currentAccount == null) {
            System.out.println("Account not found.");
            return;
        }
        System.out.println("Account " + currentAccount.getAccountNumber() +
                " balance: $" + currentAccount.getBalance());
    }

    private boolean performWithdrawal(int amount) {
        if (currentAccount == null) {
            System.out.println("Account not found.");
            return false;
        }
        if (amount <= 0) {
            System.out.println("Invalid amount.");
            return false;
        }
        if (!atmInventory.hasSufficientCash(amount)) {
            System.out.println("ATM does not have sufficient cash.");
            return false;
        }

        if (currentAccount.getBalance() < amount) {
            System.out.println("Insufficient account balance.");
            return false;
        }

        boolean debited = currentAccount.withdraw(amount);
        if (!debited) {
            System.out.println("Failed to debit account.");
            return false;
        }

        Map<CashType, Integer> dispensed = atmInventory.dispenseCash(amount);
        if (dispensed == null) {
            currentAccount.deposit(amount);
            System.out.println("Unable to dispense exact denominations. Transaction rolled back.");
            return false;
        }
        System.out.println("Please collect your cash: " + formatDispensed(dispensed));
        System.out.println("Dispensed total: $" + amount);
        return true;
    }

    private String formatDispensed(Map<CashType, Integer> dispensed) {
        StringBuilder sb = new StringBuilder();
        dispensed.forEach((k, v) -> sb.append(k.name()).append("x").append(v).append(" "));
        return sb.toString().trim();
    }

    public ATMState getCurrentState() { return currentState; }
    public Card getCurrentCard() { return currentCard; }
    public Account getCurrentAccount() { return currentAccount; }
    public ATMInventory getAtmInventory() { return atmInventory; }
    public TransactionType getSelectedOperation() { return selectedOperation; }
    public boolean isPinValidated() { return pinValidated; }

    public void printInventorySnapshot() {
        System.out.println("ATM Inventory snapshot: " + atmInventory.getSnapshot());
        System.out.println("Total cash: $" + atmInventory.getTotalCash());
    }
}
