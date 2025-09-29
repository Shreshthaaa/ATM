public class Main {
    public static void main(String[] args) {
        ATMInventory inventory = new ATMInventory();
        inventory.addCash(CashType.BILL_100, 10);
        inventory.addCash(CashType.BILL_50, 10);
        inventory.addCash(CashType.BILL_20, 20);
        inventory.addCash(CashType.BILL_10, 30);
        inventory.addCash(CashType.BILL_5, 20);
        inventory.addCash(CashType.BILL_1, 50);

        ATMMachineContext atm = new ATMMachineContext(inventory);

        Account acc = new Account("ACC123", 2000);
        atm.addAccount(acc);
        Card card = new Card("CARD1001", 1234, "ACC123");

        atm.insertCard(card);
        atm.enterPin(1234);
        atm.selectOperation(TransactionType.WITHDRAW_CASH);
        atm.performTransaction(380);
        atm.printInventorySnapshot();

        atm.selectOperation(TransactionType.CHECK_BALANCE);
        atm.performTransaction(0);

        atm.returnCard();
        atm.printInventorySnapshot();
    }
}
