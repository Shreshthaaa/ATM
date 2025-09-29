public class SelectOperationState implements ATMState {
    @Override
    public String getStateName() {
        return "SelectOperationState";
    }

    @Override
    public ATMState next(ATMMachineContext context) {
        if (context.getSelectedOperation() != null) {
            return ATMStateFactory.getInstance().getTransactionState();
        }
        if (context.getCurrentCard() == null) {
            return ATMStateFactory.getInstance().getIdleState();
        }
        return this;
    }
}
