public class ATMStateFactory {
    private static ATMStateFactory instance;
    private final IdleState idleState = new IdleState();
    private final HasCardState hasCardState = new HasCardState();
    private final SelectOperationState selectOperationState = new SelectOperationState();
    private final TransactionState transactionState = new TransactionState();

    private ATMStateFactory() {}

    public static synchronized ATMStateFactory getInstance() {
        if (instance == null) instance = new ATMStateFactory();
        return instance;
    }

    public ATMState getIdleState() { return idleState; }
    public ATMState getHasCardState() { return hasCardState; }
    public ATMState getSelectOperationState() { return selectOperationState; }
    public ATMState getTransactionState() { return transactionState; }
}
