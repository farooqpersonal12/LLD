package state;

import java.math.BigDecimal;

import enums.TransactionStatus;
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
        BigDecimal balance = atm.getBankService()
                .checkBalance(atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        atm.getScreen().DisplayBalance(balance);
        atm.getReceiptPrinter().printReceipt(atm.getBankService().getBankAccount(atm.getCardReader().getCard()),
                transaction);
        atm.setState(new ProcessingState(atm));
    }

    @Override
    public void withdraw(BigDecimal amount) {

        boolean success = atm.getBankService()
                .withdraw(atm.getBankService().getBankAccount(atm.getCardReader().getCard()), amount);
        Transaction transaction = new Transaction(TransactionType.WITHDRAWAL, amount,
                atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        transaction.updateStatus(TransactionStatus.PROCESSING);
        if (success) {
            BigDecimal newBalance = atm.getBankService()
                    .checkBalance(atm.getBankService().getBankAccount(atm.getCardReader().getCard()));

            atm.getScreen().DisplaySuccessfullWithdrawMessage(amount, newBalance);
            transaction.updateStatus(TransactionStatus.SUCCESS);
            atm.getReceiptPrinter().printReceipt(atm.getBankService().getBankAccount(atm.getCardReader().getCard()),
                    transaction);
            atm.setState(new ProcessingState(atm));
        } else {
            atm.getScreen().DisplayWithdrawFailure();
            transaction.updateStatus(TransactionStatus.FAILED);
            ejectCard();
        }
    }

    @Override
    public void deposit(BigDecimal amount) {
        Transaction transaction = new Transaction(TransactionType.DEPOSIT, amount,
                atm.getBankService().getBankAccount(atm.getCardReader().getCard()));
        transaction.updateStatus(TransactionStatus.PROCESSING);
        boolean success = atm.getBankService()
                .deposit(atm.getBankService().getBankAccount(atm.getCardReader().getCard()), amount);
        if (success) {
            atm.getScreen().DisplayDepositSuccessfull(amount);
            transaction.updateStatus(TransactionStatus.SUCCESS);
            atm.getReceiptPrinter().printReceipt(atm.getBankService().getBankAccount(atm.getCardReader().getCard()),
                    transaction);
            atm.setState(new ProcessingState(atm));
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

    public void transactionSession() {
        atm.getScreen().DisplayTransactionTpres();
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
