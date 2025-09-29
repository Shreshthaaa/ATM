public class TransactionState implements ATMState {
    @Override
    public String getStateName() {
        return "TransactionState";
    }

    @Override
    public ATMState next(ATMMachineContext context) {
        if (context.getCurrentCard() == null) {
            return ATMStateFactory.getInstance().getIdleState();
        }
        return ATMStateFactory.getInstance().getSelectOperationState();
    }
}
