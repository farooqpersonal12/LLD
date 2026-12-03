package state;

import java.math.BigDecimal;

import main.ATM;
import model.Transaction;
import enums.*;

public class ProcessingState implements ATMstate {

    private ATM atm;
    private Transaction transaction;

    public ProcessingState(ATM atm, Transaction transaction) {
        this.atm = atm;
        this.transaction = transaction;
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
        transaction.updateStatus(TransactionStatus.PROCESSING);
        BigDecimal balance = atm.getBankService()
                .checkBalance(atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        atm.getScreen().DisplayBalance(balance);
        atm.getReceiptPrinter().printReceipt(atm.getBankService().getBankAccount(atm.getCardReader().getCard()),
                transaction);
        transaction.updateStatus(TransactionStatus.SUCCESS);
        atm.setState(new AuthenticatedState(atm));
    }

    @Override
    public void withdraw(BigDecimal amount) {
        boolean success = atm.getBankService()
                .withdraw(atm.getBankService().getBankAccount(atm.getCardReader().getCard()), amount);
        transaction.updateStatus(TransactionStatus.PROCESSING);
        if (success) {
            BigDecimal newBalance = atm.getBankService()
                    .checkBalance(atm.getBankService().getBankAccount(atm.getCardReader().getCard()));

            atm.getScreen().DisplaySuccessfullWithdrawMessage(amount, newBalance);
            transaction.updateStatus(TransactionStatus.SUCCESS);
            atm.getReceiptPrinter().printReceipt(atm.getBankService().getBankAccount(atm.getCardReader().getCard()),
                    transaction);
            atm.setState(new AuthenticatedState(atm));
        } else {
            atm.getScreen().DisplayWithdrawFailure();
            transaction.updateStatus(TransactionStatus.FAILED);
            atm.setState(new AuthenticatedState(atm));
        }

    }

    @Override
    public void deposit(BigDecimal amount) {
        transaction.updateStatus(TransactionStatus.PROCESSING);
        boolean success = atm.getBankService()
                .deposit(atm.getBankService().getBankAccount(atm.getCardReader().getCard()), amount);
        if (success) {
            atm.getScreen().DisplayDepositSuccessfull(amount);
            transaction.updateStatus(TransactionStatus.SUCCESS);
            atm.getReceiptPrinter().printReceipt(atm.getBankService().getBankAccount(atm.getCardReader().getCard()),
                    transaction);
            atm.setState(new ProcessingState(atm, transaction));
        } else {
            transaction.updateStatus(TransactionStatus.FAILED);
            atm.getScreen().DisplayDepositeFailure();
            ejectCard();
        }
    }

    @Override
    public void ejectCard() {
        atm.getCardReader().ejectCard();
        atm.setState(new IdleState(atm));
    }

}
