package model;

import java.time.LocalDate;
import java.time.LocalTime;

import model.bank.BankAccount;

public class ReceiptPrinter {

    private boolean isWorking = true;

    public void printReceipt(BankAccount account, Transaction transaction) {

        if (!isWorking) {
            System.out.println("Receipt printer is unavailable.");
            return;
        }

        System.out.println("************************");
        System.out.println("       STATE BANK OF INDIA");
        System.out.println("************************");

        System.out.println("Date: " + transaction.getDateTime());
        System.out.println("Transaction ID: " + transaction.getTransactionId());

        System.out.println("Account Holder: " + account.getAccountHolderName());
        System.out.println("Account Number: " + maskAccountNumber(account.getAccountNumber()));

        System.out.println("Transaction Type: " + transaction.getTransactionType());
        System.out.println("Amount: " + transaction.getAmount());
        System.out.println("Status: " + transaction.getStatus());
        System.out.println("Balance: " + account.getBalance());

        System.out.println("************************");
        System.out.println("       THANK YOU");
        System.out.println("************************");
    }

    private String maskAccountNumber(String accountNumber) {
        if (accountNumber.length() <= 4) {
            return accountNumber;
        }

        return "XXXX XXXX " + accountNumber.substring(accountNumber.length() - 4);
    }

}
