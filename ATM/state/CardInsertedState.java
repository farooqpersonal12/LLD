package state;

import java.math.BigDecimal;

import main.ATM;

public class CardInsertedState implements ATMstate {

    private final ATM atm;

    public CardInsertedState(ATM atm) {
        this.atm = atm;
    }

    @Override
    public void insertCard() {
        atm.getScreen().DisplayInvalidOperation();
    }

    @Override
    public void enterPin() {
        String PIN = atm.getKeypad().takeInput();

        if (atm.getBankService().authenticatePin(atm.getCardReader().getCard(), PIN)) {
            atm.getScreen().DisplayPINAuthenticatedMessage();
            atm.setState(new AuthenticatedState(atm));
            atm.getScreen().DisplayTransaction();
        } else {
            atm.getScreen().DisplayIncorrectPINMessage();
            ejectCard();
        }
    }

    @Override
    public void checkBalance() {
        atm.getScreen().DisplayInvalidOperation();
    }

    @Override
    public void withdraw(BigDecimal amount) {
        atm.getScreen().DisplayInvalidOperation();
    }

    @Override
    public void deposit(BigDecimal amount) {
        atm.getScreen().DisplayInvalidOperation();
    }

    @Override
    public void ejectCard() {
        atm.getCardReader().ejectCard();
        atm.setState(new IdleState(atm));
    }

}
