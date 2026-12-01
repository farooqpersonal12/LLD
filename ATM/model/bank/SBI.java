package model.bank;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;

import main.ATM;
import model.Card;

public class SBI implements BankService {

    private ATM atm;

    @Override
    public boolean validateCard(Card card) {
        return card.isExpired();
    }

    ArrayList<BankAccount> accounts = new ArrayList<>();

    @Override
    public boolean authenticatePin(Card card, String pin) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'authenticatePin'");
    }

    @Override
    public BigDecimal checkBalance(BankAccount account) {

        for (BankAccount bankAccount : accounts) {
            if (account.getAccountNumber().equals(bankAccount.getAccountNumber())) {
                return bankAccount.getBalance();
            }
        }
        return null;
    }

    @Override
    public boolean withdraw(BankAccount account, BigDecimal amount) {

        if (checkBalance(account).compareTo(amount) >= 1) {
            for (BankAccount bankAccount : accounts) {
                if (bankAccount.getAccountNumber() == account.getAccountNumber()) {
                    boolean despense = atm.getCashDispenser().dispenseCash(amount);
                    boolean isUpdted = updatebalance(bankAccount, amount);
                    return isUpdted && despense;
                }
            }
        }
        return false;
    }

    private boolean updatebalance(BankAccount bankAccount, BigDecimal amount) {
        BigDecimal currentBalance = bankAccount.getBalance();
        BigDecimal newBalance = currentBalance.subtract(amount);
        bankAccount.setBalance(newBalance);
        return true;
    }

    @Override
    public boolean deposit(BankAccount account, BigDecimal amount) {
        
        for (BankAccount bankAccount : accounts) {
            if (bankAccount.getAccountNumber() == account.getAccountNumber()) {
                updatebalance(bankAccount, amount);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean transfer(BankAccount from, BankAccount to, BigDecimal amount) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'transfer'");
    }

    @Override
    public BankAccount getBankAccount(Card card) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getBankAccount'");
    }

}
