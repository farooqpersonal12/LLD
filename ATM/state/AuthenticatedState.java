package state;

import java.math.BigDecimal;

import enums.TransactionType;
import main.ATM;
import model.Transaction;

public class AuthenticatedState implements ATMstate {

    private final ATM atm;

    public AuthenticatedState(ATM atm) {
        this.atm = atm;
    }

    @Override
    public void insertCard() {
        throw new UnsupportedOperationException("Unimplemented method 'insertCard'");
    }

    @Override
    public void enterPin() {
        throw new UnsupportedOperationException("Unimplemented method 'enterPin'");
    }

    @Override
    public void checkBalance() {
        Transaction transaction = new Transaction(TransactionType.BALANCE_INQUIRY, null,
                atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        atm.setState(new ProcessingState(atm, transaction));
        ejectCard();
    }

    @Override
    public void withdraw(BigDecimal amount) {
        Transaction transaction = new Transaction(TransactionType.WITHDRAWAL, amount,
                atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        atm.setState(new ProcessingState(atm, transaction));
        ejectCard();
    }

    @Override
    public void deposit(BigDecimal amount) {
        Transaction transaction = new Transaction(TransactionType.DEPOSIT, amount,
                atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        atm.setState(new ProcessingState(atm, transaction));
        atm.setState(new ProcessingState(atm, transaction));
        ejectCard();
    }

    @Override
    public void ejectCard() {
        atm.getCardReader().ejectCard();
        atm.setState(new IdleState(atm));
    }

    public void transactionSession() {
        atm.getScreen().DisplayTransactionTypes();
        String selectTransactionType = atm.getKeypad().TakeTransactionInput();
        switch (selectTransactionType) {
            case "1":
                checkBalance();
                break;
            case "2":
                atm.getScreen().DisplayEnterAmount();
                BigDecimal amount = atm.getKeypad().takeAmountInput();
                withdraw(amount);
                break;
            case "3":
                atm.getScreen().DisplayEnterAmount();
                BigDecimal amt = atm.getKeypad().takeAmountInput();
                deposit(amt);
                break;

            default:
                atm.getScreen().DisplayInvalidTransactionSelected();
                break;
        }
    }

}
