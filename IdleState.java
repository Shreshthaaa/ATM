public class IdleState implements ATMState {
    @Override
    public String getStateName() {
        return "IdleState";
    }

    @Override
    public ATMState next(ATMMachineContext context) {
        if (context.getCurrentCard() != null) {
            return ATMStateFactory.getInstance().getHasCardState();
        }
        return this;
    }
}
