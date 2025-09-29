public class HasCardState implements ATMState {
    @Override
    public String getStateName() {
        return "HasCardState";
    }

    @Override
    public ATMState next(ATMMachineContext context) {
        if (context.isPinValidated()) {
            return ATMStateFactory.getInstance().getSelectOperationState();
        }
        if (context.getCurrentCard() == null) {
            return ATMStateFactory.getInstance().getIdleState();
        }
        return this;
    }
}
